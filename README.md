# Jandriod

<div align="center">

**用 Java 纯粹实现的 Android 系统核心架构**

一个完整模拟 AOSP（Android Open Source Project）核心机制的教学项目

从 Linux 内核到 Framework 层的五层架构 · 42+ 核心组件 · 7 份详细文档

[![Java](https://img.shields.io/badge/Java-8+-orange.svg)](https://www.oracle.com/java/)
[![Maven](https://img.shields.io/badge/Maven-3.6+-blue.svg)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

[快速开始](#快速开始) · [核心特性](#核心特性) · [架构设计](#架构设计) · [学习路径](#学习路径) · [文档](#文档)

</div>

---

## 📖 项目简介

Jandriod 是一个完全用 Java 实现的 Android 系统核心架构模拟项目，旨在帮助开发者深入理解 Android 底层原理。项目严格按照 AOSP 源码结构设计，涵盖：

- 🔧 **Linux 内核层**：Binder IPC、进程管理、内存管理、驱动框架
- 🔌 **HAL 抽象层**：Display HAL、Input HAL 硬件抽象
- 📚 **Native 库层**：SurfaceFlinger、Skia、Canvas 图形系统
- 🎯 **Framework 层**：四大组件、ActivityManagerService、View 系统
- ⚡ **Runtime 层**：Handler-Looper-MessageQueue 消息机制

### 为什么选择 Jandriod？

| 特点 | 说明 |
|------|------|
| 📘 **完整性** | 涵盖 Android 五层架构，42+ 核心组件 |
| 🎓 **教学性** | 每个模块都有详细注释和对应 AOSP 源码位置 |
| 🔬 **可运行** | 所有组件都可独立运行和测试 |
| 📊 **高级特性** | Binder 线程池、消息屏障、Activity 启动模式等 |
| 📚 **文档齐全** | 7 份深度学习文档 + 完整代码注释 |
| ✅ **测试覆盖** | 7 个测试套件，覆盖核心功能 |

## 🏗️ 五层架构

```
┌────────────────────────────────────────────────────────────────┐
│                     应用层 (Applications)                       │
│              Demo App · MainActivity · Service                  │
└────────────────────────────────────────────────────────────────┘
                              ↓
┌────────────────────────────────────────────────────────────────┐
│                 Framework 层 (Java Framework)                   │
│  Activity · Service · BroadcastReceiver · Intent                │
│  ActivityManagerService · Handler · Looper · View               │
└────────────────────────────────────────────────────────────────┘
                              ↓
┌────────────────────────────────────────────────────────────────┐
│                  Native 层 (C++ Libraries)                      │
│     SurfaceFlinger · Skia · Canvas · OpenGL (模拟)              │
└────────────────────────────────────────────────────────────────┘
                              ↓
┌────────────────────────────────────────────────────────────────┐
│                HAL 层 (Hardware Abstraction Layer)              │
│          Display HAL · Input HAL · 硬件抽象接口                 │
└────────────────────────────────────────────────────────────────┘
                              ↓
┌────────────────────────────────────────────────────────────────┐
│                    Linux 内核层 (Kernel)                        │
│    Binder Driver · Process · Memory · Ashmem · Driver           │
└────────────────────────────────────────────────────────────────┘
```

## ✨ 核心特性

### 🔗 1. Binder IPC 机制

**完整的跨进程通信实现**

```java
// 服务端注册
ServiceManager.addService("my_service", myBinder);

// 客户端调用
IBinder service = ServiceManager.getService("my_service");
service.transact(code, data, reply, 0);
```

- ✅ **线程池支持**：最大 15 线程并发处理
- ✅ **事务超时检测**：默认 5 秒超时保护
- ✅ **对象池优化**：Parcel 自动复用，减少 GC
- ✅ **死亡通知**：DeathRecipient 机制
- ✅ **ServiceManager**：全局服务注册中心

**对应 AOSP**：`kernel/drivers/android/binder.c` · `frameworks/native/libs/binder/`

### ⚡ 2. Handler 消息机制

**完整的异步消息处理框架**

```java
Handler handler = new Handler(looper) {
    @Override
    public void handleMessage(Message msg) {
        // 处理消息
    }
};
handler.sendMessage(msg);
```

- ✅ **消息屏障**：优先处理异步消息
- ✅ **IdleHandler**：队列空闲时执行任务
- ✅ **延迟调度**：精确的延迟消息机制
- ✅ **线程切换**：跨线程消息传递
- ✅ **对象池**：Message 自动回收复用

**对应 AOSP**：`frameworks/base/core/java/android/os/Handler.java`

### 🎯 3. Activity 生命周期管理

**四种启动模式完整实现**

```java
activity.setLaunchMode(Activity.LaunchMode.SINGLE_TASK);
ams.startActivity(intent);
```

- ✅ **STANDARD**：每次创建新实例
- ✅ **SINGLE_TOP**：栈顶复用 + onNewIntent()
- ✅ **SINGLE_TASK**：栈内复用 + 清除上层
- ✅ **SINGLE_INSTANCE**：独占任务栈
- ✅ **任务栈管理**：ActivityStack 完整实现
- ✅ **完整生命周期**：onCreate → onStart → onResume → onPause → onStop → onDestroy

**对应 AOSP**：`frameworks/base/core/java/android/app/Activity.java`

### 🧠 4. 进程与内存管理

**Linux 进程模型与内存管理**

```java
Process process = new Process("app_process", uid, gid);
process.setNiceness(-10); // 提高优先级

MemoryManager.getInstance().allocate(pid, size);
```

- ✅ **进程创建**：fork() 模拟
- ✅ **优先级调度**：priority + niceness
- ✅ **OOM 检测**：内存不足检测
- ✅ **LMK 机制**：低内存杀手
- ✅ **Ashmem 驱动**：共享内存支持

**对应 AOSP**：`kernel/include/linux/sched.h` · `kernel/mm/`

### 🎨 5. 图形系统

**Surface 渲染与合成**

```java
Canvas canvas = surface.lockCanvas();
canvas.drawRect(0, 0, 100, 100);
surface.unlockCanvasAndPost(canvas);

SurfaceFlinger.getInstance().composite();
```

- ✅ **Surface**：离屏渲染缓冲
- ✅ **SurfaceFlinger**：图形合成器
- ✅ **Canvas**：绘图 API
- ✅ **Skia**：2D 渲染引擎
- ✅ **HAL 抽象**：Display/Input HAL

**对应 AOSP**：`frameworks/native/services/surfaceflinger/`

## 🚀 快速开始

### 环境要求

```bash
# 检查 Java 版本
java -version  # 需要 Java 8+

# 检查 Maven 版本
mvn -version   # 需要 Maven 3.6+
```

### 克隆项目

```bash
git clone https://github.com/your-repo/Jandriod.git
cd Jandriod
```

### 编译项目

```bash
# 清理并编译
mvn clean compile

# 查看编译结果
ls -l target/classes/com/jandriod/
```

### 运行主程序

```bash
# 运行完整演示
mvn clean compile exec:java -Dexec.mainClass="com.jandriod.JandriodDemo"
```

**预期输出**：
```
[1] 系统启动...
  ✓ SystemServer 已启动
  ✓ ActivityManagerService 已启动
  ✓ 系统启动完成

[2] 测试 Handler 消息机制...
  ✓ 收到消息: what=100, obj=Hello from Handler!
  ✓ Runnable 执行完成
  ✓ Handler 测试完成

[3] 测试四大组件...
  ✓ MainActivity onCreate
  ✓ MainActivity onStart
  ✓ MainActivity onResume
  ...
```

### 运行测试

```bash
# 运行所有测试
mvn test

# 运行特定测试套件
mvn test -Dtest=BinderTest              # Binder IPC 测试
mvn test -Dtest=HandlerTest             # Handler 消息机制测试
mvn test -Dtest=ActivityTest            # Activity 生命周期测试
mvn test -Dtest=LinuxKernelTest         # Linux 内核层测试
mvn test -Dtest=AdvancedFeaturesTest    # 高级特性测试
mvn test -Dtest=SurfaceTest             # Surface 渲染测试
mvn test -Dtest=ViewTest                # View 系统测试
```

### IDE 导入

**IntelliJ IDEA**：
```
File → Open → 选择 Jandriod 目录 → 作为 Maven 项目打开
```

**Eclipse**：
```
File → Import → Maven → Existing Maven Projects → 选择 Jandriod 目录
```

**VSCode**：
```
安装 Java Extension Pack → 打开 Jandriod 目录
```

## 📁 项目结构

```
Jandriod/
├── docs/                                    # 📚 学习文档（7份）
│   ├── 01-Binder机制详解.md                # Binder IPC 深度解析
│   ├── 02-Handler消息机制.md               # Handler-Looper-MessageQueue
│   ├── 03-Activity启动模式.md              # 四种启动模式详解
│   ├── 04-进程与内存管理.md                # Process/Memory/Ashmem
│   ├── 05-Android架构分层.md               # 五层架构完整解析
│   ├── 06-实战案例.md                      # 6个完整实战案例
│   └── 07-常见问题FAQ.md                   # 25个常见问题解答
│
├── src/main/java/com/jandriod/
│   │
│   ├── 📱 demo/                            # 示例应用
│   │   ├── DemoApplication.java           # 应用入口
│   │   ├── MainActivity.java              # 主界面
│   │   ├── DemoService.java               # 后台服务
│   │   └── DemoBroadcastReceiver.java     # 广播接收器
│   │
│   ├── 🎯 framework/                       # Framework 层（3个子包，14个文件）
│   │   ├── app/                           # 应用组件
│   │   │   ├── Activity.java             # Activity 基类（生命周期+启动模式）
│   │   │   ├── Service.java              # Service 基类
│   │   │   ├── BroadcastReceiver.java    # 广播接收器
│   │   │   ├── Application.java          # 应用全局对象
│   │   │   ├── Intent.java               # 组件跳转
│   │   │   ├── IntentFilter.java         # Intent 过滤器
│   │   │   ├── Context.java              # 上下文抽象
│   │   │   └── ContextImpl.java          # 上下文实现
│   │   ├── server/                        # 系统服务
│   │   │   └── ActivityManagerService.java  # AMS（组件生命周期管理+任务栈）
│   │   └── view/                          # 视图系统
│   │       └── View.java                 # View 基类
│   │
│   ├── 🔌 hal/                            # HAL 硬件抽象层（2个子包，4个文件）
│   │   ├── display/                       # 显示硬件抽象
│   │   │   ├── DisplayHAL.java           # Display 接口
│   │   │   └── VirtualDisplayHAL.java    # 虚拟显示实现
│   │   └── input/                         # 输入硬件抽象
│   │       ├── InputHAL.java             # Input 接口
│   │       └── VirtualInputHAL.java      # 虚拟输入实现
│   │
│   ├── 🐧 linux/                          # Linux 内核层（4个子包，13个文件）
│   │   ├── binder/                        # Binder IPC 机制
│   │   │   ├── IBinder.java              # Binder 接口
│   │   │   ├── Binder.java               # 服务端 Binder
│   │   │   ├── BinderProxy.java          # 客户端代理
│   │   │   ├── BinderThreadPool.java     # 线程池（最大15线程）
│   │   │   ├── Parcel.java               # 数据序列化（对象池）
│   │   │   ├── ServiceManager.java       # 服务注册中心
│   │   │   ├── DeathRecipient.java       # 死亡通知
│   │   │   └── RemoteException.java      # 远程调用异常
│   │   ├── process/                       # 进程管理
│   │   │   ├── Process.java              # 进程抽象（fork/priority/nice）
│   │   │   └── ProcessManager.java       # 进程管理器
│   │   ├── memory/                        # 内存管理
│   │   │   └── MemoryManager.java        # 内存管理器（OOM/LMK）
│   │   └── driver/                        # 驱动框架
│   │       ├── Driver.java               # 驱动接口
│   │       └── AshmemDriver.java         # 共享内存驱动
│   │
│   ├── 📚 nativelib/                      # Native 库层（3个子包，4个文件）
│   │   ├── graphics/                      # 图形库
│   │   │   └── Canvas.java               # 绘图 API
│   │   ├── surface/                       # Surface 系统
│   │   │   ├── Surface.java              # 绘图表面
│   │   │   └── SurfaceFlinger.java       # 图形合成器
│   │   └── ui/                            # UI 渲染
│   │       └── Skia.java                 # 2D 渲染引擎
│   │
│   ├── ⚡ runtime/                        # Runtime 层（1个子包，5个文件）
│   │   └── core/                          # 核心运行时
│   │       ├── Handler.java              # 消息处理器
│   │       ├── Looper.java               # 消息循环
│   │       ├── MessageQueue.java         # 消息队列（IdleHandler+消息屏障）
│   │       ├── Message.java              # 消息对象（对象池）
│   │       └── HandlerThread.java        # 工作线程
│   │
│   ├── 🔧 system/                         # 系统服务
│   │   └── SystemServer.java             # 系统服务器
│   │
│   └── JandriodDemo.java                  # 🎬 主程序入口
│
├── src/test/java/com/jandriod/            # 🧪 测试套件（7个测试类）
│   ├── advanced/AdvancedFeaturesTest.java # 高级特性综合测试
│   ├── binder/BinderTest.java            # Binder IPC 测试
│   ├── framework/ActivityTest.java        # Activity 生命周期测试
│   ├── linux/LinuxKernelTest.java        # Linux 内核层测试
│   ├── runtime/HandlerTest.java          # Handler 消息机制测试
│   ├── surface/SurfaceTest.java          # Surface 渲染测试
│   └── view/ViewTest.java                # View 系统测试
│
├── pom.xml                                 # Maven 配置
├── README.md                               # 项目说明（本文件）
└── .gitignore                              # Git 忽略配置

总计：42 个核心 Java 文件 + 7 份文档 + 7 个测试套件
```

### 代码统计

| 层级 | 文件数 | 核心类 | 代码行数（估算） |
|------|-------|--------|------------------|
| Linux 内核层 | 13 | Binder/Process/Memory/Driver | ~1500 行 |
| HAL 抽象层 | 4 | Display/Input HAL | ~300 行 |
| Native 库层 | 4 | Surface/Canvas/Skia | ~400 行 |
| Framework 层 | 14 | Activity/Service/AMS/View | ~1200 行 |
| Runtime 层 | 5 | Handler/Looper/MessageQueue | ~600 行 |
| 示例层 | 5 | Demo App | ~300 行 |
| **总计** | **42** | **21+ 核心组件** | **~4300 行** |

## 💡 核心技术要点

### Binder IPC
```java
// 服务端
class MyBinder extends Binder {
    @Override
    protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) {
        // 处理客户端请求
        return true;
    }
}

// 注册服务
ServiceManager.addService("my_service", myBinder);

// 客户端获取服务
IBinder service = ServiceManager.getService("my_service");
```

### Handler 消息机制
```java
HandlerThread thread = new HandlerThread("WorkThread");
thread.start();

Handler handler = new Handler(thread.getLooper()) {
    @Override
    public void handleMessage(Message msg) {
        // 处理消息
    }
};

// 发送消息
Message msg = Message.obtain();
msg.what = 1;
handler.sendMessage(msg);

// 延迟执行
handler.postDelayed(() -> {
    // 任务
}, 1000);
```

### Activity 启动模式
```java
Activity activity = new MyActivity();
activity.setLaunchMode(Activity.LaunchMode.SINGLE_TOP);

Intent intent = new Intent(context, MyActivity.class);
ams.startActivity(intent);
```

### 进程管理
```java
Process process = new Process("app_process", 10001, 10001);
process.setNiceness(-10); // 提高优先级

ProcessManager pm = ProcessManager.getInstance();
pm.registerProcess(process);
```

### 内存管理
```java
MemoryManager mm = MemoryManager.getInstance();
boolean allocated = mm.allocate(pid, 100 * 1024 * 1024); // 分配100MB
mm.free(pid, 100 * 1024 * 1024);

MemoryInfo info = mm.getMemoryInfo();
```

## 📚 学习路径

### 🎯 推荐学习顺序

```
第一阶段：Linux 内核基础（1-2周）
├── Binder IPC 机制
│   ├── 理解 Binder 原理
│   ├── ServiceManager 服务注册
│   ├── Parcel 数据序列化
│   └── 线程池与超时检测
├── 进程管理
│   ├── Process fork
│   ├── 优先级调度（nice/priority）
│   └── ProcessManager
└── 内存管理
    ├── MemoryManager
    ├── OOM/LMK 机制
    └── Ashmem 共享内存

第二阶段：Runtime 消息机制（1周）
├── Handler 基础
│   ├── sendMessage/post
│   └── handleMessage
├── Looper 循环
│   ├── prepare/loop
│   └── MessageQueue
├── 高级特性
│   ├── 消息屏障
│   ├── IdleHandler
│   └── HandlerThread
└── 线程切换原理

第三阶段：Framework 层（2-3周）
├── Activity 生命周期
│   ├── onCreate → onStart → onResume
│   ├── onPause → onStop → onDestroy
│   └── onNewIntent
├── 启动模式
│   ├── standard
│   ├── singleTop
│   ├── singleTask
│   └── singleInstance
├── Service 与 BroadcastReceiver
│   ├── Service 生命周期
│   ├── 广播注册与发送
│   └── IntentFilter
└── ActivityManagerService
    ├── 组件启动流程
    ├── 任务栈管理
    └── ActivityStack

第四阶段：图形系统（1-2周）
├── Surface 渲染
│   ├── lockCanvas/unlockCanvasAndPost
│   └── 双缓冲机制
├── SurfaceFlinger 合成
│   ├── composite
│   └── 图层管理
├── Canvas 绘图
│   └── drawRect/drawCircle
└── HAL 抽象
    ├── DisplayHAL
    └── InputHAL

第五阶段：综合实战（1-2周）
├── 案例1：音乐播放器
├── 案例2：应用间通信
├── 案例3：定时任务调度
├── 案例4：内存缓存管理
├── 案例5：图片加载框架
└── 案例6：消息总线
```

### 📖 配套文档

| 文档 | 内容 | 难度 |
|------|------|------|
| [01-Binder机制详解](docs/01-Binder机制详解.md) | Binder IPC、Parcel、线程池、超时检测 | ⭐⭐⭐⭐ |
| [02-Handler消息机制](docs/02-Handler消息机制.md) | Handler/Looper/MessageQueue、消息屏障、IdleHandler | ⭐⭐⭐ |
| [03-Activity启动模式](docs/03-Activity启动模式.md) | 四种启动模式、任务栈管理、生命周期 | ⭐⭐⭐ |
| [04-进程与内存管理](docs/04-进程与内存管理.md) | Process、OOM/LMK、Ashmem 共享内存 | ⭐⭐⭐⭐ |
| [05-Android架构分层](docs/05-Android架构分层.md) | 五层架构、数据流动、设计模式 | ⭐⭐⭐⭐⭐ |
| [06-实战案例](docs/06-实战案例.md) | 6个完整实战案例 | ⭐⭐⭐⭐ |
| [07-常见问题FAQ](docs/07-常见问题FAQ.md) | 25个常见问题解答 | ⭐⭐⭐ |

### 🔬 动手实践

**建议顺序**：

1. **运行主程序**：先运行 `JandriodDemo` 查看整体效果
2. **阅读源码**：从 `linux/binder/` 开始，逐层向上阅读
3. **运行测试**：每学完一个模块，运行对应测试验证理解
4. **修改代码**：尝试修改代码，观察行为变化
5. **实现案例**：参考 `docs/06-实战案例.md` 自己实现

## 📦 依赖项

```xml
<!-- pom.xml -->
<dependencies>
    <!-- 单元测试 -->
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>5.9.0</version>
        <scope>test</scope>
    </dependency>
    
    <!-- 日志框架 -->
    <dependency>
        <groupId>org.slf4j</groupId>
        <artifactId>slf4j-api</artifactId>
        <version>2.0.9</version>
    </dependency>
    <dependency>
        <groupId>ch.qos.logback</groupId>
        <artifactId>logback-classic</artifactId>
        <version>1.4.11</version>
    </dependency>
</dependencies>
```

**环境要求**：
- Java 8 或更高版本
- Maven 3.6 或更高版本
- 任意 Java IDE（IntelliJ IDEA / Eclipse / VSCode）

## 🎓 学习建议

### 对比学习法

本项目与真实 AOSP 源码的对应关系：

| Jandriod | AOSP 源码位置 | 说明 |
|----------|--------------|------|
| `linux/binder/` | `kernel/drivers/android/binder.c` | Binder 驱动 |
| `linux/binder/` | `frameworks/native/libs/binder/` | Binder 库 |
| `framework/app/` | `frameworks/base/core/java/android/app/` | 应用组件 |
| `framework/server/` | `frameworks/base/services/core/java/.../am/` | 系统服务 |
| `runtime/core/` | `frameworks/base/core/java/android/os/` | 消息机制 |
| `nativelib/surface/` | `frameworks/native/services/surfaceflinger/` | 图形合成 |
| `hal/` | `hardware/libhardware/include/hardware/` | HAL 层 |

### 调试技巧

```bash
# 1. 查看日志输出
mvn clean compile exec:java -Dexec.mainClass="com.jandriod.JandriodDemo" 2>&1 | tee run.log

# 2. 单步调试（IDE 中设置断点）
- Binder.transact()
- Handler.dispatchMessage()
- Activity.onCreate()

# 3. 内存分析
- MemoryManager.getMemoryInfo()
- Parcel.getPoolSize()
- Message 对象池状态
```

### 扩展练习

完成基础学习后，可以尝试：

1. **扩展 Binder**：实现 AIDL 自动生成代理
2. **优化 Handler**：实现优先级队列
3. **完善 Activity**：添加 Fragment 支持
4. **增强 Surface**：实现硬件加速
5. **实现 ContentProvider**：完成四大组件

## 🤝 贡献指南

欢迎贡献代码、文档或提出问题！

```bash
# Fork 项目
git clone https://github.com/your-username/Jandriod.git

# 创建特性分支
git checkout -b feature/your-feature

# 提交更改
git commit -am 'Add some feature'

# 推送到分支
git push origin feature/your-feature

# 创建 Pull Request
```

### 贡献方向

- 🐛 **Bug 修复**：发现并修复问题
- 📝 **文档完善**：改进文档和注释
- ✨ **新特性**：添加新的 Android 组件
- 🧪 **测试用例**：增加测试覆盖率
- 🎨 **代码优化**：性能优化和重构

## 📖 相关资源

### 官方文档

- [AOSP 源码在线浏览](https://cs.android.com/)
- [Android Developer 官方文档](https://developer.android.com/)
- [Linux Kernel 文档](https://www.kernel.org/doc/)

### 推荐书籍

- 《深入理解 Android 内核设计思想》 - 林学森
- 《Android 系统源代码情景分析》 - 罗升阳
- 《深入理解 Android 卷 I/II/III》 - 邓凡平
- 《Android Binder 设计与实现》

### 优秀博客

- [Gityuan's Blog](http://gityuan.com/) - Android 系统分析
- [老罗的 Android 之旅](https://blog.csdn.net/luoshengyang) - AOSP 源码分析
- [Android Performance Patterns](https://www.youtube.com/playlist?list=PLWz5rJ2EKKc9CBxr3BVjPTPoDPLdPIFCE)

## ❓ 常见问题

### Q: 这个项目和真实 Android 系统的区别？

**A**: 本项目是教学简化版：
- ✅ **保留**核心架构和原理
- ✅ **实现**关键功能和机制
- ⚠️ **简化**了部分底层细节（如 Native 层用 Java 模拟）
- ⚠️ **省略**了部分非核心功能（如权限系统、PMS 等）

### Q: 学完这个项目能达到什么水平？

**A**: 可以深入理解：
- Android 五层架构设计
- Binder IPC 原理和实现
- Handler 消息机制
- Activity 生命周期和启动模式
- 进程管理和内存管理
- 图形渲染基本流程

### Q: 如何将这个项目用于面试准备？

**A**: 重点关注：
1. **Binder 原理**：一次拷贝、mmap、ServiceManager
2. **Handler 机制**：Looper.loop() 为什么不 ANR
3. **Activity 启动模式**：四种模式的区别和应用场景
4. **内存管理**：OOM、LMK 机制
5. **性能优化**：对象池、异步处理、批量操作

### Q: 代码运行遇到问题怎么办？

**A**: 排查步骤：
1. 检查 Java 版本：`java -version`
2. 检查 Maven 版本：`mvn -version`
3. 清理重新编译：`mvn clean compile`
4. 查看错误日志：仔细阅读错误堆栈
5. 提交 Issue：附上错误信息和运行环境

## 📊 项目统计

```
编程语言：   Java 100%
代码行数：   ~4,300 行
核心文件：   42 个
测试文件：   7 个
文档数量：   7 份
总字符数：   ~150,000 字（含文档）
开发周期：   2 周
```

## 📄 许可证

MIT License

Copyright (c) 2025 Jandriod Project

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.

---

<div align="center">

**⭐ 如果这个项目对你有帮助，请给个 Star ⭐**

[报告问题](https://github.com/your-repo/Jandriod/issues) · [功能建议](https://github.com/your-repo/Jandriod/issues) · [贡献代码](https://github.com/your-repo/Jandriod/pulls)

Made with ❤️ for Android Learning

</div>
