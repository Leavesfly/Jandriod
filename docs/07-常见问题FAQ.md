# Jandriod 常见问题 FAQ

## 一、Binder 相关

### Q1: Binder 为什么只需要一次拷贝？

**答**：传统 IPC（如管道、消息队列）需要两次拷贝：
```
发送方用户空间 → 内核缓冲区 → 接收方用户空间
```

Binder 使用 mmap 内存映射：
```
发送方用户空间 → 内核共享区域（接收方直接映射）
```

**代码示例**：
```java
// Client 发送
Parcel data = Parcel.obtain();
data.writeInt(123);
proxy.transact(code, data, reply, 0);  // 一次拷贝到内核

// Server 接收
@Override
protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) {
    int value = data.readInt();  // 直接读取内核映射区域
    return true;
}
```

### Q2: ServiceManager 的 Binder 句柄为什么是 0？

**答**：ServiceManager 是系统第一个 Binder 服务，内核硬编码句柄为 0，所有进程都可以直接通过句柄 0 访问。

```java
// 其他服务需要通过 ServiceManager 注册
ServiceManager.addService("my_service", myBinder);

// 客户端通过 ServiceManager 获取
IBinder service = ServiceManager.getService("my_service");
```

### Q3: Binder 传输大小限制是多少？

**答**：
- 普通 Binder: **1MB**
- 特殊场景可扩展到 **2MB**

超过限制应使用 Ashmem 共享内存：

```java
// 传输大数据
AshmemDriver driver = new AshmemDriver();
driver.init();

// 创建共享内存
int handle = driver.create("large_data", 10 * 1024 * 1024); // 10MB

// 通过 Binder 传递 handle（只是一个 int）
Parcel data = Parcel.obtain();
data.writeInt(handle);
proxy.transact(code, data, reply, 0);

// 接收方使用 handle 访问共享内存
int receivedHandle = data.readInt();
AshmemRegion region = driver.getRegion(receivedHandle);
```

### Q4: oneway 和普通 Binder 调用的区别？

**答**：

| 特性 | 普通调用 (flags=0) | oneway (flags=1) |
|------|-------------------|------------------|
| 阻塞 | 等待返回 | 不等待 |
| 返回值 | 支持 | 不支持 |
| 适用场景 | 需要结果 | 通知类操作 |

```java
// 普通调用 - 等待返回
proxy.transact(code, data, reply, 0);
int result = reply.readInt();

// oneway - 不等待
proxy.transact(code, data, null, 1);  // reply 传 null
```

## 二、Handler 相关

### Q5: Handler 为什么能实现线程切换？

**答**：每个线程有独立的 Looper 和 MessageQueue：

```java
// 线程 A
Looper.prepare();
Handler handlerA = new Handler();
Looper.loop();

// 线程 B
Handler handlerB = new Handler(threadALooper);
handlerB.post(() -> {
    // 这段代码在线程 A 执行
});
```

原理：
1. `sendMessage()` 将消息加入目标线程的 MessageQueue
2. 目标线程的 Looper 从 MessageQueue 取出消息
3. 在目标线程执行 `handleMessage()`

### Q6: 为什么主线程 Looper.loop() 不会 ANR？

**答**：
1. `loop()` 是阻塞的，但会调用 `queue.next()` 等待消息
2. 没有消息时，线程进入休眠（不占用 CPU）
3. 有消息时，立即唤醒处理
4. ANR 是因为主线程消息处理超时，不是因为 `loop()` 本身

```java
public static void loop() {
    while (true) {
        Message msg = queue.next();  // 阻塞等待，无消息时休眠
        if (msg == null) return;
        
        msg.target.dispatchMessage(msg);  // 处理消息
    }
}
```

### Q7: Message 对象池大小是多少？

**答**：默认 **50** 个。

```java
public class Message {
    private static final int MAX_POOL_SIZE = 50;
    
    public static Message obtain() {
        synchronized (poolLock) {
            if (pool != null) {
                Message m = pool;
                pool = m.next;
                return m;  // 复用
            }
        }
        return new Message();  // 池空时新建
    }
}
```

**建议**：
```java
// 好的做法
Message msg = Message.obtain();
handler.sendMessage(msg);  // 自动回收

// 避免
Message msg = new Message();  // 不走对象池
```

### Q8: IdleHandler 什么时候执行？

**答**：MessageQueue 空闲时执行。

```java
queue.addIdleHandler(() -> {
    System.out.println("队列空闲，执行清理");
    return false;  // false: 执行一次后移除
});
```

**应用场景**：
- Activity 启动完成后的初始化
- 预加载数据
- 内存回收

## 三、Activity 相关

### Q9: singleTask 和 singleInstance 的区别？

**答**：

| 特性 | singleTask | singleInstance |
|------|-----------|----------------|
| 任务栈 | 可与其他 Activity 共享 | 独占任务栈 |
| 启动其他 Activity | 进入同一任务栈 | 进入原任务栈 |
| 应用场景 | 主页 | 来电页面 |

```java
// singleTask
启动前: TaskStack1[A, B, C]
启动 B: TaskStack1[A, B]  // C 被清除

// singleInstance
启动前: TaskStack1[A, B]
启动 C: TaskStack1[A, B]
       TaskStack2[C]      // C 独占任务栈
启动 D: TaskStack1[A, B, D]  // D 进入原栈
       TaskStack2[C]
```

### Q10: Activity 启动流程？

**答**：
```
1. startActivity()
   ↓
2. ActivityManagerService.startActivity()
   ↓
3. 检查进程是否存在
   ↓
4. Process.fork() (如需创建进程)
   ↓
5. 分配内存
   ↓
6. 创建 Activity 实例
   ↓
7. Activity 生命周期
   onCreate() → onStart() → onResume()
```

### Q11: onSaveInstanceState() 什么时候调用？

**答**：Activity 可能被系统回收前调用（保存状态）：

- 按 Home 键
- 启动其他 Activity
- 屏幕旋转
- 内存不足被 LMK 杀死前

```java
@Override
public void onSaveInstanceState(Bundle outState) {
    super.onSaveInstanceState(outState);
    outState.putString("data", currentData);
}

@Override
public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    if (savedInstanceState != null) {
        currentData = savedInstanceState.getString("data");
    }
}
```

## 四、进程与内存相关

### Q12: Android 如何决定杀死哪个进程？

**答**：根据 `oom_adj` 值（越大越容易被杀）：

| 进程类型 | oom_adj | 说明 |
|---------|---------|------|
| 前台进程 | 0 | 正在交互 |
| 可见进程 | 100 | 可见但非前台 |
| 服务进程 | 300 | 后台服务 |
| 后台进程 | 400 | 后台 Activity |
| 空进程 | 900 | 缓存进程 |

```java
// 提高进程优先级
process.setPriority(0);  // 前台

// 降低优先级
process.setPriority(400);  // 后台
```

### Q13: 如何避免 OOM？

**答**：
1. **使用对象池**
```java
Parcel parcel = Parcel.obtain();
parcel.recycle();
```

2. **图片压缩**
```java
// 加载前检查内存
MemoryManager mm = MemoryManager.getInstance();
if (mm.getAvailableMemory() < imageSize) {
    compressImage();
}
```

3. **及时释放**
```java
@Override
public void onDestroy() {
    handler.removeCallbacksAndMessages(null);
    cache.clear();
    super.onDestroy();
}
```

4. **使用 Ashmem**
```java
// 大数据用共享内存
AshmemDriver driver = new AshmemDriver();
int handle = driver.create("cache", 50 * 1024 * 1024);
```

### Q14: Ashmem 和普通共享内存的区别？

**答**：

| 特性 | 普通共享内存 | Ashmem |
|------|------------|--------|
| 可被 LMK 回收 | 否 | 是（unpin后） |
| 内存占用 | 一直占用 | 动态回收 |
| 适用场景 | 持久数据 | 缓存数据 |

```java
AshmemRegion region = driver.getRegion(handle);

// 使用前 pin（防止回收）
region.pin();
// 读写数据

// 使用后 unpin（允许回收）
region.unpin();
```

## 五、性能优化相关

### Q15: 如何减少 Binder 调用次数？

**答**：批量处理

```java
// 不好 - 100 次跨进程调用
for (int i = 0; i < 100; i++) {
    service.transact(code, data, reply, 0);
}

// 好 - 1 次跨进程调用
Parcel data = Parcel.obtain();
data.writeInt(100);  // 写入数量
for (int i = 0; i < 100; i++) {
    data.writeInt(i);
}
service.transact(BATCH_CODE, data, reply, 0);
```

### Q16: 如何优化 Handler 性能？

**答**：

1. **移除无用消息**
```java
handler.removeMessages(what);
handler.removeCallbacksAndMessages(null);  // 移除所有
```

2. **使用 IdleHandler**
```java
// 非紧急任务延迟到空闲时执行
queue.addIdleHandler(() -> {
    preloadData();
    return false;
});
```

3. **避免频繁发送**
```java
// 不好
for (int i = 0; i < 1000; i++) {
    handler.sendMessage(msg);
}

// 好
Message msg = Message.obtain();
msg.arg1 = 1000;  // 批量处理
handler.sendMessage(msg);
```

### Q17: 内存缓存大小如何设置？

**答**：根据应用类型：

```java
// 轻量应用
MemoryCache cache = new MemoryCache(10 * 1024 * 1024);  // 10MB

// 图片应用
int maxMemory = (int) Runtime.getRuntime().maxMemory();
int cacheSize = maxMemory / 8;  // 1/8 可用内存
MemoryCache cache = new MemoryCache(cacheSize);
```

## 六、调试相关

### Q18: 如何追踪 Binder 调用？

**答**：

```java
public class DebugBinder extends Binder {
    @Override
    public boolean transact(int code, Parcel data, Parcel reply, int flags) {
        long start = System.currentTimeMillis();
        
        boolean result = super.transact(code, data, reply, flags);
        
        long duration = System.currentTimeMillis() - start;
        System.out.println("Binder 调用耗时: " + duration + "ms, code=" + code);
        
        return result;
    }
}
```

### Q19: 如何检测内存泄漏？

**答**：

```java
public class LeakDetector {
    private static Map<Object, String> tracked = new WeakHashMap<>();
    
    public static void track(Object obj, String tag) {
        tracked.put(obj, tag);
    }
    
    public static void dump() {
        System.gc();
        Thread.sleep(100);
        
        for (Map.Entry<Object, String> entry : tracked.entrySet()) {
            System.out.println("可能泄漏: " + entry.getValue());
        }
    }
}

// 使用
LeakDetector.track(activity, "MainActivity");
```

### Q20: 如何监控 Handler 性能？

**答**：

```java
Handler handler = new Handler() {
    @Override
    public void dispatchMessage(Message msg) {
        long start = System.currentTimeMillis();
        
        super.dispatchMessage(msg);
        
        long duration = System.currentTimeMillis() - start;
        if (duration > 16) {  // 超过一帧时间
            System.out.println("消息处理过慢: " + duration + "ms, what=" + msg.what);
        }
    }
};
```

## 七、最佳实践

### Q21: 如何组织代码结构？

**答**：

```
app/
├── activity/       # Activity 相关
├── service/        # Service 相关
├── receiver/       # BroadcastReceiver 相关
├── binder/         # Binder 服务
├── handler/        # Handler 处理
├── cache/          # 缓存管理
└── util/           # 工具类
```

### Q22: 如何管理生命周期？

**答**：

```java
public class BaseActivity extends Activity {
    
    protected Handler handler;
    
    @Override
    public void onCreate() {
        super.onCreate();
        handler = new Handler();
    }
    
    @Override
    protected void onDestroy() {
        // 清理资源
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
        }
        super.onDestroy();
    }
}
```

### Q23: 如何处理异常？

**答**：

```java
try {
    proxy.transact(code, data, reply, 0);
} catch (RemoteException e) {
    // Binder 调用失败
    Log.e("Binder", "Remote call failed", e);
    
    // 重试或降级处理
    retryOrFallback();
}
```

## 八、学习建议

### Q24: 学习顺序？

**答**：
1. Linux 层（Binder/Process/Memory）
2. Runtime 层（Handler/Looper）
3. Framework 层（Activity/Service）
4. 综合实践（完整应用）

### Q25: 如何深入学习？

**答**：
1. 阅读 AOSP 源码
2. 调试运行本项目
3. 实现自己的案例
4. 阅读相关书籍：
   - 《深入理解 Android 内核设计思想》
   - 《Android 系统源代码情景分析》
