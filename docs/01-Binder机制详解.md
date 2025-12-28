# Binder IPC 机制详解

## 1. Binder 架构概览

Binder 是 Android 系统最核心的 IPC（进程间通信）机制，基于 Linux 内核实现。

```
Client Process          Binder Driver           Server Process
    │                        │                        │
    ├─ BinderProxy ─────────┤                        │
    │   (客户端代理)         │                        │
    │                        │                        │
    │   transact()           │                        │
    ├───────────────────────>│                        │
    │                        │   onTransact()         │
    │                        ├───────────────────────>│
    │                        │                  Binder │
    │                        │              (服务端实体)│
    │                        │<───────────────────────┤
    │<───────────────────────┤                        │
    │                        │                        │
```

## 2. 核心组件

### 2.1 IBinder 接口
所有 Binder 对象的基础接口：
```java
public interface IBinder {
    // 执行跨进程调用
    boolean transact(int code, Parcel data, Parcel reply, int flags);
    
    // 获取接口描述符
    String getInterfaceDescriptor();
    
    // 检查 Binder 是否存活
    boolean isBinderAlive();
    
    // 注册死亡通知
    void linkToDeath(DeathRecipient recipient);
}
```

### 2.2 Binder（服务端）
```java
public class MyService extends Binder {
    public MyService() {
        super("com.example.IMyService");
    }
    
    @Override
    protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) {
        switch (code) {
            case TRANSACTION_getData:
                String result = getData();
                reply.writeString(result);
                return true;
        }
        return super.onTransact(code, data, reply, flags);
    }
}
```

### 2.3 BinderProxy（客户端）
```java
BinderProxy proxy = new BinderProxy(remoteBinder, "com.example.IMyService");

Parcel data = Parcel.obtain();
Parcel reply = Parcel.obtain();

data.writeInt(123);
proxy.transact(TRANSACTION_getData, data, reply, 0);

String result = reply.readString();

data.recycle();
reply.recycle();
```

### 2.4 ServiceManager
Android 系统的"DNS"，管理所有系统服务：
```java
// 注册服务
ServiceManager.addService("my_service", myBinder);

// 获取服务
IBinder binder = ServiceManager.getService("my_service");

// 检查服务是否存在
boolean exists = ServiceManager.checkService("my_service");

// 列出所有服务
String[] services = ServiceManager.listServices();
```

## 3. Parcel 数据序列化

### 3.1 写入数据
```java
Parcel parcel = Parcel.obtain();

parcel.writeInt(42);
parcel.writeLong(123456L);
parcel.writeString("hello");
parcel.writeBoolean(true);
parcel.writeStrongBinder(binder);

byte[] data = parcel.marshall();
```

### 3.2 读取数据
```java
Parcel parcel = Parcel.obtain();
parcel.unmarshall(data);

int intValue = parcel.readInt();
long longValue = parcel.readLong();
String strValue = parcel.readString();
boolean boolValue = parcel.readBoolean();
```

### 3.3 对象池优化
```java
// 从对象池获取
Parcel parcel = Parcel.obtain();

// 使用
parcel.writeInt(123);

// 回收到对象池
parcel.recycle();

// 查看对象池状态
int poolSize = Parcel.getPoolSize();
```

## 4. Binder 线程池

### 4.1 创建线程池
```java
BinderThreadPool pool = new BinderThreadPool("MyProcess");

// 提交事务
Future<Boolean> future = pool.submitTransaction(() -> {
    // 处理事务
    return true;
});

// 同步执行（带超时）
boolean result = pool.executeTransaction(() -> {
    // 处理事务
    return true;
}, 5000); // 5秒超时
```

### 4.2 线程池状态
```java
BinderThreadPool.PoolStatus status = pool.getStatus();

System.out.println("活跃线程: " + status.activeThreads);
System.out.println("总线程数: " + status.totalThreads);
System.out.println("队列任务: " + status.queuedTasks);
System.out.println("已完成: " + status.completedTasks);
```

### 4.3 线程池配置
- 最小线程数: 1
- 最大线程数: 15
- 线程空闲超时: 30秒
- 队列: 无界队列（LinkedBlockingQueue）

## 5. 事务超时检测

```java
Binder binder = new MyBinder();

// 设置超时时间（默认5000ms）
binder.setTransactionTimeout(3000); // 3秒

// 获取超时时间
long timeout = binder.getTransactionTimeout();
```

事务执行超过设定时间会抛出 `RemoteException`。

## 6. 死亡通知

```java
DeathRecipient recipient = new DeathRecipient() {
    @Override
    public void binderDied() {
        System.out.println("Binder 已死亡！");
        // 清理资源、重连等操作
    }
};

// 注册死亡通知
binder.linkToDeath(recipient);

// 取消死亡通知
binder.unlinkToDeath(recipient);
```

## 7. 完整示例

### 7.1 定义服务接口
```java
public interface ICalculator {
    int add(int a, int b);
    int subtract(int a, int b);
}
```

### 7.2 实现服务端
```java
public class CalculatorService extends Binder implements ICalculator {
    private static final int TRANSACTION_add = 1;
    private static final int TRANSACTION_subtract = 2;
    
    public CalculatorService() {
        super("com.example.ICalculator");
    }
    
    @Override
    protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) {
        switch (code) {
            case TRANSACTION_add:
                int a1 = data.readInt();
                int b1 = data.readInt();
                int result1 = add(a1, b1);
                reply.writeInt(result1);
                return true;
                
            case TRANSACTION_subtract:
                int a2 = data.readInt();
                int b2 = data.readInt();
                int result2 = subtract(a2, b2);
                reply.writeInt(result2);
                return true;
        }
        return super.onTransact(code, data, reply, flags);
    }
    
    @Override
    public int add(int a, int b) {
        return a + b;
    }
    
    @Override
    public int subtract(int a, int b) {
        return a - b;
    }
}
```

### 7.3 注册服务
```java
CalculatorService calculator = new CalculatorService();
ServiceManager.addService("calculator", calculator);
```

### 7.4 客户端调用
```java
IBinder binder = ServiceManager.getService("calculator");
BinderProxy proxy = new BinderProxy(binder, "com.example.ICalculator");

// 调用 add
Parcel data = Parcel.obtain();
Parcel reply = Parcel.obtain();

data.writeInt(10);
data.writeInt(20);
proxy.transact(1, data, reply, 0);

int result = reply.readInt(); // 30

data.recycle();
reply.recycle();
```

## 8. 性能优化

### 8.1 使用对象池
```java
// 好的做法
Parcel parcel = Parcel.obtain();
try {
    parcel.writeInt(123);
    // 使用 parcel
} finally {
    parcel.recycle(); // 回收
}

// 避免
Parcel parcel = new Parcel(); // 直接 new 会增加 GC 压力
```

### 8.2 异步调用
```java
// 使用线程池异步处理
BinderThreadPool pool = new BinderThreadPool("MyProcess");

pool.submitTransaction(() -> {
    // 异步执行，不阻塞主线程
    return binder.transact(code, data, reply, 0);
});
```

### 8.3 批量操作
```java
// 批量写入，减少跨进程调用次数
Parcel data = Parcel.obtain();
data.writeInt(count);
for (Item item : items) {
    data.writeString(item.name);
    data.writeInt(item.value);
}
proxy.transact(TRANSACTION_batch, data, reply, 0);
```

## 9. 常见问题

### Q1: Binder 和传统 IPC 的区别？
- **性能**: 只需一次拷贝（共享内存需0次，管道/消息队列需2次）
- **安全**: 自动添加 UID/PID，内核验证
- **便捷**: 面向对象的调用方式，类似本地方法调用

### Q2: Binder 传输大小限制？
- 普通 Binder 调用：1MB
- ContentProvider：2MB
- 超过限制使用 Ashmem 共享内存

### Q3: 何时使用同步/异步 Binder？
- 同步（flags=0）：需要返回值，等待结果
- 异步（flags=1）：单向调用，不等待返回

## 10. 参考资源

- AOSP 源码: `kernel/drivers/android/binder.c`
- Binder 库: `frameworks/native/libs/binder/`
- ServiceManager: `frameworks/native/cmds/servicemanager/`
