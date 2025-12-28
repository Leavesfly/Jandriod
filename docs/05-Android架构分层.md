# Android 架构分层详解

## 1. 五层架构概览

```
┌─────────────────────────────────────────┐
│         应用层 (Applications)            │
│    (Demo App, MainActivity, etc.)       │
└─────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────┐
│      Framework 层 (Java Framework)      │
│  Activity, Service, BroadcastReceiver   │
│     ActivityManagerService, Handler     │
└─────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────┐
│      Native 层 (C++ Libraries)          │
│  SurfaceFlinger, Skia, Canvas, OpenGL   │
└─────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────┐
│        HAL 层 (Hardware Abstraction)    │
│      Display HAL, Input HAL, etc.       │
└─────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────┐
│        Linux 内核层 (Kernel)             │
│  Binder, Process, Memory, Driver         │
└─────────────────────────────────────────┘
```

## 2. 各层详解

### 2.1 Linux 内核层

**位置**: `src/main/java/com/jandriod/linux/`

**核心组件**:

#### Binder IPC
```java
// 进程间通信核心
com.jandriod.linux.binder/
├── IBinder.java          // Binder 接口
├── Binder.java           // 服务端
├── BinderProxy.java      // 客户端代理
├── ServiceManager.java   // 服务注册中心
├── Parcel.java          // 数据序列化
└── BinderThreadPool.java // 线程池
```

#### 进程管理
```java
com.jandriod.linux.process/
├── Process.java          // 进程抽象
└── ProcessManager.java   // 进程管理器
```

#### 内存管理
```java
com.jandriod.linux.memory/
└── MemoryManager.java    // OOM/LMK
```

#### 驱动框架
```java
com.jandriod.linux.driver/
├── Driver.java           // 驱动接口
└── AshmemDriver.java     // 共享内存驱动
```

**对应 AOSP**:
- `kernel/drivers/android/binder.c`
- `kernel/include/linux/sched.h`
- `kernel/mm/`

### 2.2 HAL 硬件抽象层

**位置**: `src/main/java/com/jandriod/hal/`

**核心组件**:

```java
com.jandriod.hal/
├── display/
│   ├── DisplayHAL.java        // 显示接口
│   └── VirtualDisplayHAL.java // 虚拟显示实现
└── input/
    ├── InputHAL.java          // 输入接口
    └── VirtualInputHAL.java   // 虚拟输入实现
```

**作用**:
- 屏蔽硬件差异
- 统一上层接口
- 便于硬件切换

**对应 AOSP**:
- `hardware/libhardware/include/hardware/`

### 2.3 Native 库层

**位置**: `src/main/java/com/jandriod/nativelib/`

**核心组件**:

```java
com.jandriod.nativelib/
├── surface/
│   ├── Surface.java          // 绘图表面
│   └── SurfaceFlinger.java   // 图形合成器
├── graphics/
│   └── Canvas.java           // 画布
└── ui/
    └── Skia.java             // 2D 渲染引擎
```

**渲染流程**:
```
App 绘制
    ↓
Canvas.draw()
    ↓
Surface (离屏缓冲)
    ↓
SurfaceFlinger 合成
    ↓
显示到屏幕
```

**对应 AOSP**:
- `frameworks/native/libs/ui/`
- `frameworks/native/services/surfaceflinger/`
- `external/skia/`

### 2.4 Framework 层

**位置**: `src/main/java/com/jandriod/framework/`

**核心组件**:

#### 应用组件
```java
com.jandriod.framework.app/
├── Activity.java           // 界面组件
├── Service.java            // 后台服务
├── BroadcastReceiver.java  // 广播接收器
├── Intent.java             // 组件跳转
├── Context.java            // 应用上下文
└── Application.java        // 应用对象
```

#### 系统服务
```java
com.jandriod.framework.server/
└── ActivityManagerService.java  // 四大组件管理
```

#### 视图系统
```java
com.jandriod.framework.view/
└── View.java               // 视图基类
```

**对应 AOSP**:
- `frameworks/base/core/java/android/app/`
- `frameworks/base/services/`

### 2.5 Runtime 层

**位置**: `src/main/java/com/jandriod/runtime/`

**核心组件**:

```java
com.jandriod.runtime.core/
├── Handler.java            // 消息处理器
├── Looper.java            // 消息循环
├── MessageQueue.java      // 消息队列
├── Message.java           // 消息对象
└── HandlerThread.java     // 工作线程
```

**消息机制**:
```
Thread 1              Thread 2
   ↓                     ↓
Looper.prepare()     Looper.prepare()
   ↓                     ↓
new Handler()        new Handler()
   ↓                     ↓
sendMessage() ──────→ handleMessage()
   ↓                     ↓
Looper.loop()        Looper.loop()
```

**对应 AOSP**:
- `frameworks/base/core/java/android/os/`

## 3. 数据流动示例

### 3.1 Activity 启动流程

```
应用层: MainActivity
         ↓ startActivity()
Framework 层: ActivityManagerService
         ↓ startActivity()
         ↓ 创建进程（如需要）
Linux 层: Process.fork()
         ↓ 分配内存
         ↓ MemoryManager.allocate()
         ↓ Binder 通信
         ↓ ServiceManager.getService()
Framework 层: Activity 生命周期
         ↓ onCreate() → onStart() → onResume()
应用层: Activity 显示
```

### 3.2 UI 绘制流程

```
应用层: View.draw()
         ↓
Framework 层: View 绘制树遍历
         ↓
Native 层: Canvas.drawRect()
         ↓
Native 层: Skia 渲染
         ↓
Native 层: Surface 缓冲
         ↓
Native 层: SurfaceFlinger 合成
         ↓
HAL 层: DisplayHAL.present()
         ↓
Linux 层: 显示驱动
         ↓
屏幕显示
```

### 3.3 Binder IPC 流程

```
Client 进程
         ↓
Framework 层: BinderProxy
         ↓ transact()
Linux 层: Binder 驱动
         ↓ ioctl()
         ↓ 线程池调度
         ↓ BinderThreadPool
Linux 层: Binder 驱动
         ↓ onTransact()
Framework 层: Binder 实体
         ↓
Server 进程
```

## 4. 完整示例：发送广播

### 4.1 代码示例

```java
// 1. 应用层 - 发送广播
Intent intent = new Intent("com.example.ACTION_TEST");
intent.putExtra("data", "hello");
sendBroadcast(intent);

// 2. Framework 层 - Context 实现
public void sendBroadcast(Intent intent) {
    ActivityManagerService ams = getSystemService("activity");
    ams.sendBroadcast(intent);
}

// 3. Framework 层 - AMS 处理
public void sendBroadcast(Intent intent) {
    for (ReceiverRecord record : registeredReceivers) {
        if (record.filter.match(intent)) {
            // 通过 Binder 调用接收者进程
            record.receiver.onReceive(context, intent);
        }
    }
}

// 4. 应用层 - 接收广播
public class MyReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String data = intent.getStringExtra("data");
        System.out.println("收到广播: " + data);
    }
}
```

### 4.2 调用链路

```
应用进程 A (发送方)
    ↓ sendBroadcast()
Framework: Context
    ↓ getSystemService()
Framework: ActivityManagerService (System Server 进程)
    ↓ Binder IPC
Linux: Binder 驱动
    ↓ transact()
Framework: ActivityManagerService.sendBroadcast()
    ↓ 遍历接收器
    ↓ Binder IPC
Linux: Binder 驱动
    ↓ onTransact()
Framework: BroadcastReceiver
    ↓ onReceive()
应用进程 B (接收方)
```

## 5. 系统启动流程

```
1. Linux 内核启动
   ├── 初始化 Binder 驱动
   ├── 加载进程管理
   └── 初始化内存管理

2. 启动 SystemServer
   ├── 创建 System Server 进程
   ├── 启动系统服务
   │   ├── ActivityManagerService
   │   └── WindowManagerService
   └── 注册到 ServiceManager

3. 启动 Launcher
   ├── AMS 启动 Launcher Activity
   ├── 显示桌面
   └── 等待用户操作

4. 用户点击应用图标
   ├── Launcher 发送启动 Intent
   ├── AMS 创建应用进程
   ├── 分配内存
   ├── 加载 Application
   ├── 启动 MainActivity
   └── 显示应用界面
```

## 6. 关键设计模式

### 6.1 Binder - 代理模式

```java
// 客户端持有代理
BinderProxy proxy = new BinderProxy(remoteBinder);

// 调用看起来是本地方法
proxy.transact(code, data, reply, 0);

// 实际通过 Binder 驱动转发到服务端
binder.onTransact(code, data, reply, 0);
```

### 6.2 Handler - 观察者模式

```java
// 注册观察者
Handler handler = new Handler() {
    @Override
    public void handleMessage(Message msg) {
        // 处理消息
    }
};

// 发送通知
handler.sendMessage(msg);
```

### 6.3 Activity - 模板方法模式

```java
// 定义生命周期模板
public abstract class Activity {
    void performCreate() {
        onCreate();  // 子类实现
    }
    
    void performStart() {
        onStart();   // 子类实现
    }
}

// 子类实现具体逻辑
public class MainActivity extends Activity {
    @Override
    public void onCreate() {
        // 具体实现
    }
}
```

### 6.4 ServiceManager - 单例模式

```java
public class ServiceManager {
    private static final Map<String, IBinder> services = new ConcurrentHashMap<>();
    
    public static void addService(String name, IBinder service) {
        services.put(name, service);
    }
    
    public static IBinder getService(String name) {
        return services.get(name);
    }
}
```

## 7. 性能优化要点

### 7.1 减少跨层调用

```java
// 不好 - 多次跨进程
for (int i = 0; i < 100; i++) {
    IBinder service = ServiceManager.getService("service");
    service.transact(code, data, reply, 0);
}

// 好 - 批量处理
IBinder service = ServiceManager.getService("service");
Parcel data = Parcel.obtain();
for (int i = 0; i < 100; i++) {
    data.writeInt(i);
}
service.transact(BATCH_CODE, data, reply, 0);
```

### 7.2 使用对象池

```java
// 各层都应用对象池
Parcel parcel = Parcel.obtain();      // Linux 层
Message msg = Message.obtain();        // Runtime 层
Intent intent = Intent.obtain();       // Framework 层（如果有）
```

### 7.3 异步处理

```java
// 使用 Handler 异步处理
Handler handler = new Handler(Looper.getMainLooper());
handler.post(() -> {
    // UI 更新
});

// 使用 Binder 线程池
BinderThreadPool pool = new BinderThreadPool("MyProcess");
pool.submitTransaction(() -> {
    // 后台处理
    return true;
});
```

## 8. 调试技巧

### 8.1 打印调用栈

```java
public void debugMethod() {
    Thread.dumpStack();  // 打印当前线程调用栈
}
```

### 8.2 监控内存

```java
MemoryManager.MemoryInfo info = MemoryManager.getInstance().getMemoryInfo();
System.out.println("内存使用: " + info.usedMemory / 1024 / 1024 + "MB");
```

### 8.3 追踪消息

```java
Handler handler = new Handler() {
    @Override
    public void dispatchMessage(Message msg) {
        long start = System.currentTimeMillis();
        super.dispatchMessage(msg);
        long duration = System.currentTimeMillis() - start;
        System.out.println("消息处理耗时: " + duration + "ms");
    }
};
```

## 9. 学习路径建议

### 阶段 1: 基础层（1-2周）
1. Linux 进程与内存管理
2. Binder IPC 机制
3. Ashmem 共享内存

### 阶段 2: Runtime 层（1周）
1. Handler-Looper-MessageQueue
2. 线程间通信
3. 消息屏障与 IdleHandler

### 阶段 3: Framework 层（2-3周）
1. Activity 生命周期
2. Service 与 BroadcastReceiver
3. ActivityManagerService

### 阶段 4: Native 与 HAL 层（1-2周）
1. Surface 与 SurfaceFlinger
2. Canvas 与 Skia
3. HAL 抽象

### 阶段 5: 综合实践（1-2周）
1. 完整应用开发
2. 性能优化
3. 问题排查

## 10. 参考资源

- **AOSP 源码**: https://cs.android.com/
- **内核文档**: `kernel/Documentation/`
- **Framework 文档**: `frameworks/base/docs/`
- **本项目**: `src/` 目录各模块源码
