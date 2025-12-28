# Handler 消息机制详解

## 1. 架构概览

Handler-Looper-MessageQueue 是 Android 异步消息处理的核心机制。

```
Thread                  Looper                MessageQueue              Handler
  │                       │                       │                       │
  │   Looper.prepare()    │                       │                       │
  ├──────────────────────>│                       │                       │
  │                       │   new MessageQueue    │                       │
  │                       ├──────────────────────>│                       │
  │                       │                       │                       │
  │   new Handler()       │                       │                       │
  ├───────────────────────┼───────────────────────┼──────────────────────>│
  │                       │                       │                       │
  │                       │                       │   sendMessage()       │
  │                       │                       │<──────────────────────┤
  │                       │                       │                       │
  │   Looper.loop()       │                       │                       │
  ├──────────────────────>│                       │                       │
  │                       │   next()              │                       │
  │                       ├──────────────────────>│                       │
  │                       │<──────────────────────┤                       │
  │                       │                       │                       │
  │                       │   dispatchMessage()   │                       │
  │                       ├───────────────────────┼──────────────────────>│
  │                       │                       │   handleMessage()     │
  │                       │                       │                       │
```

## 2. 核心组件

### 2.1 Looper - 消息循环器

```java
// 主线程 Looper（系统自动创建）
Looper mainLooper = Looper.getMainLooper();

// 子线程 Looper（需手动创建）
class MyThread extends Thread {
    @Override
    public void run() {
        Looper.prepare();           // 创建 Looper
        
        Handler handler = new Handler(); // 创建 Handler
        
        Looper.loop();              // 开始循环（阻塞）
    }
}
```

### 2.2 MessageQueue - 消息队列

优先级队列，按 `when` 时间排序：
```java
public class MessageQueue {
    // 入队
    public boolean enqueueMessage(Message msg) {
        // 按时间排序插入
    }
    
    // 出队（阻塞）
    public Message next() {
        while (true) {
            Message msg = queue.peek();
            if (msg.when <= now) {
                return queue.poll();
            }
            // 等待到时间
            Thread.sleep(msg.when - now);
        }
    }
}
```

### 2.3 Handler - 消息处理器

```java
Handler handler = new Handler(looper) {
    @Override
    public void handleMessage(Message msg) {
        switch (msg.what) {
            case 1:
                System.out.println("处理消息1: " + msg.obj);
                break;
            case 2:
                System.out.println("处理消息2: " + msg.arg1);
                break;
        }
    }
};
```

### 2.4 Message - 消息对象

```java
Message msg = Message.obtain();
msg.what = 1;              // 消息类型
msg.arg1 = 100;            // 参数1
msg.arg2 = 200;            // 参数2
msg.obj = "data";          // 对象数据
msg.callback = runnable;   // Runnable 回调

handler.sendMessage(msg);
```

## 3. 使用方式

### 3.1 发送消息

```java
// 方式1: 发送空消息
handler.sendEmptyMessage(what);

// 方式2: 发送消息对象
Message msg = Message.obtain();
msg.what = 1;
msg.obj = data;
handler.sendMessage(msg);

// 方式3: 延迟发送
handler.sendMessageDelayed(msg, 1000); // 1秒后发送

// 方式4: 指定时间发送
handler.sendMessageAtTime(msg, System.currentTimeMillis() + 5000);
```

### 3.2 投递 Runnable

```java
// 立即执行
handler.post(new Runnable() {
    @Override
    public void run() {
        System.out.println("执行任务");
    }
});

// Lambda 写法
handler.post(() -> {
    System.out.println("执行任务");
});

// 延迟执行
handler.postDelayed(() -> {
    System.out.println("延迟1秒执行");
}, 1000);
```

### 3.3 HandlerThread - 便捷的工作线程

```java
HandlerThread thread = new HandlerThread("WorkThread");
thread.start();

Handler handler = new Handler(thread.getLooper()) {
    @Override
    public void handleMessage(Message msg) {
        // 在工作线程处理
    }
};

// 发送消息
handler.sendMessage(msg);

// 结束时退出
thread.quit();
```

## 4. 高级特性

### 4.1 消息屏障（Message Barrier）

优先处理异步消息，延迟同步消息：

```java
MessageQueue queue = looper.getQueue();

// 投递屏障
int barrier = queue.postSyncBarrier();

// 发送异步消息（优先处理）
Message asyncMsg = Message.obtain();
asyncMsg.what = 1;
asyncMsg.setAsynchronous(true);  // 标记为异步
handler.sendMessage(asyncMsg);

// 发送同步消息（会被屏障阻塞）
Message syncMsg = Message.obtain();
syncMsg.what = 2;
handler.sendMessage(syncMsg);

// 移除屏障
queue.removeSyncBarrier(barrier);
```

**应用场景**：View 绘制时，UI 刷新消息设为异步，优先处理。

### 4.2 IdleHandler - 空闲任务

在消息队列空闲时执行：

```java
MessageQueue queue = looper.getQueue();

queue.addIdleHandler(new MessageQueue.IdleHandler() {
    @Override
    public boolean queueIdle() {
        System.out.println("队列空闲，执行清理任务");
        
        // return true: 保持 handler，下次空闲继续执行
        // return false: 执行一次后移除
        return false;
    }
});
```

**应用场景**：
- Activity 启动完成后的初始化
- 内存回收
- 预加载数据

### 4.3 消息移除

```java
// 移除指定 what 的消息
handler.removeMessages(what);

// 移除指定 Runnable
handler.removeCallbacks(runnable);

// 移除所有消息
handler.removeCallbacksAndMessages(null);
```

## 5. 完整示例

### 5.1 子线程更新 UI

```java
public class MainActivity extends Activity {
    private Handler mainHandler;
    
    @Override
    public void onCreate() {
        // 主线程 Handler
        mainHandler = new Handler(Looper.getMainLooper()) {
            @Override
            public void handleMessage(Message msg) {
                // 更新 UI
                textView.setText(msg.obj.toString());
            }
        };
        
        // 启动工作线程
        new Thread(() -> {
            // 网络请求等耗时操作
            String data = fetchData();
            
            // 发送到主线程更新 UI
            Message msg = Message.obtain();
            msg.obj = data;
            mainHandler.sendMessage(msg);
        }).start();
    }
}
```

### 5.2 定时任务

```java
Handler handler = new Handler();

Runnable task = new Runnable() {
    @Override
    public void run() {
        System.out.println("执行定时任务: " + System.currentTimeMillis());
        
        // 再次调度，实现循环
        handler.postDelayed(this, 1000);
    }
};

// 启动定时任务
handler.post(task);

// 停止定时任务
handler.removeCallbacks(task);
```

### 5.3 消息优先级

```java
// 设置消息屏障
int barrier = queue.postSyncBarrier();

// 高优先级消息（异步）
Message highPriority = Message.obtain();
highPriority.what = 1;
highPriority.setAsynchronous(true);
handler.sendMessage(highPriority);

// 普通消息（被屏障阻塞）
Message normal = Message.obtain();
normal.what = 2;
handler.sendMessage(normal);

// 处理完高优先级后，移除屏障
handler.post(() -> {
    queue.removeSyncBarrier(barrier);
});
```

## 6. 内存优化

### 6.1 Message 对象池

```java
// 好的做法 - 从对象池获取
Message msg = Message.obtain();
msg.what = 1;
handler.sendMessage(msg); // 自动回收

// 避免 - 直接 new
Message msg = new Message(); // 增加 GC 压力
```

### 6.2 避免内存泄漏

```java
// 错误：匿名内部类持有外部 Activity 引用
public class MainActivity extends Activity {
    private Handler handler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            // 持有 MainActivity 引用
        }
    };
}

// 正确：使用静态内部类 + 弱引用
public class MainActivity extends Activity {
    private static class MyHandler extends Handler {
        private WeakReference<MainActivity> activityRef;
        
        MyHandler(MainActivity activity) {
            activityRef = new WeakReference<>(activity);
        }
        
        @Override
        public void handleMessage(Message msg) {
            MainActivity activity = activityRef.get();
            if (activity != null) {
                // 处理消息
            }
        }
    }
    
    private MyHandler handler = new MyHandler(this);
    
    @Override
    protected void onDestroy() {
        // 清理消息
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
```

## 7. 线程切换原理

```java
// 工作线程
HandlerThread workThread = new HandlerThread("work");
workThread.start();
Handler workHandler = new Handler(workThread.getLooper());

// 主线程
Handler mainHandler = new Handler(Looper.getMainLooper());

// 流程：主线程 → 工作线程 → 主线程
mainHandler.post(() -> {
    System.out.println("主线程开始");
    
    // 切换到工作线程
    workHandler.post(() -> {
        System.out.println("工作线程执行");
        String result = doWork();
        
        // 切回主线程
        mainHandler.post(() -> {
            System.out.println("主线程更新UI: " + result);
        });
    });
});
```

## 8. 性能监控

```java
// 监控消息处理时间
Handler handler = new Handler() {
    @Override
    public void dispatchMessage(Message msg) {
        long start = System.currentTimeMillis();
        
        super.dispatchMessage(msg);
        
        long duration = System.currentTimeMillis() - start;
        if (duration > 16) { // 超过一帧时间
            System.out.println("消息处理过慢: " + duration + "ms");
        }
    }
};
```

## 9. 常见问题

### Q1: Handler 为什么要与 Looper 关联？
每个线程最多一个 Looper，Handler 通过 Looper 获取 MessageQueue，确保消息在正确的线程处理。

### Q2: 为什么主线程不用 Looper.prepare()？
系统启动时在 ActivityThread.main() 中已调用 `Looper.prepareMainLooper()`。

### Q3: Message 如何保证线程安全？
每个线程独立的 MessageQueue，消息入队时加锁。

### Q4: 为什么 Looper.loop() 不会 ANR？
loop() 本身是阻塞的，但会调用 `queue.next()` 等待消息。没有消息时线程休眠，有消息时立即唤醒处理，不占用 CPU。

## 10. 参考资源

- AOSP 源码: `frameworks/base/core/java/android/os/`
  - Handler.java
  - Looper.java
  - MessageQueue.java
  - Message.java
