# Activity 启动模式详解

## 1. 四种启动模式

### 1.1 STANDARD（标准模式）

**特点**：每次启动都创建新实例

```java
Activity activity = new MyActivity();
activity.setLaunchMode(Activity.LaunchMode.STANDARD);
```

**任务栈变化**：
```
启动前: [A]
启动 A: [A, A]
启动 B: [A, A, B]
启动 A: [A, A, B, A]
```

**应用场景**：
- 邮件详情页（每封邮件独立实例）
- 新闻详情页
- 搜索结果页

### 1.2 SINGLE_TOP（栈顶复用）

**特点**：如果实例在栈顶，则复用，调用 `onNewIntent()`

```java
Activity activity = new MyActivity();
activity.setLaunchMode(Activity.LaunchMode.SINGLE_TOP);
```

**任务栈变化**：
```
启动前: [A, B]
启动 C: [A, B, C]
再启动 C: [A, B, C]  ← 复用，调用 onNewIntent()
启动 A: [A, B, C, A]  ← 不在栈顶，创建新实例
```

**应用场景**：
- 搜索页（避免重复搜索页堆栈）
- 通知点击打开页面
- 浏览器（避免重复标签页）

**示例**：
```java
public class SearchActivity extends Activity {
    
    public SearchActivity() {
        setLaunchMode(LaunchMode.SINGLE_TOP);
    }
    
    @Override
    public void onCreate() {
        super.onCreate();
        handleIntent(getIntent());
    }
    
    @Override
    public void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIntent(intent);
    }
    
    private void handleIntent(Intent intent) {
        String query = intent.getStringExtra("query");
        performSearch(query);
    }
}
```

### 1.3 SINGLE_TASK（栈内复用）

**特点**：栈内存在则复用，清除其上所有 Activity

```java
Activity activity = new MyActivity();
activity.setLaunchMode(Activity.LaunchMode.SINGLE_TASK);
```

**任务栈变化**：
```
启动前: [A, B, C, D]
启动 B: [A, B]  ← B 复用，C、D 出栈
```

**应用场景**：
- 应用主页（MainActivity）
- 登录页
- 购物车

**示例**：
```java
// MainActivity 设为 singleTask
public class MainActivity extends Activity {
    
    public MainActivity() {
        setLaunchMode(LaunchMode.SINGLE_TASK);
    }
    
    @Override
    public void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        // 从详情页返回，刷新列表
        refreshData();
    }
}

// 从详情页跳回主页，中间页面全部清除
Intent intent = new Intent(this, MainActivity.class);
startActivity(intent);
// 栈变化: [Main, List, Detail] → [Main]
```

### 1.4 SINGLE_INSTANCE（单例模式）

**特点**：独占一个任务栈，全局唯一实例

```java
Activity activity = new MyActivity();
activity.setLaunchMode(Activity.LaunchMode.SINGLE_INSTANCE);
```

**任务栈变化**：
```
任务栈1: [A, B]
启动 C(singleInstance): 
  任务栈1: [A, B]
  任务栈2: [C]  ← 独立任务栈

从 C 启动 D:
  任务栈1: [A, B, D]  ← D 进入原任务栈
  任务栈2: [C]
```

**应用场景**：
- 系统来电页面（CallActivity）
- 闹钟响铃页面
- 分享页面（跨应用）

**示例**：
```java
// 来电页面，全局唯一
public class CallActivity extends Activity {
    
    public CallActivity() {
        setLaunchMode(LaunchMode.SINGLE_INSTANCE);
    }
    
    @Override
    public void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        // 来电时，无论在哪个应用，都显示此页面
        String phoneNumber = intent.getStringExtra("number");
        showIncomingCall(phoneNumber);
    }
}
```

## 2. ActivityStack 管理

### 2.1 任务栈操作

```java
ActivityManagerService ams = new ActivityManagerService();

// 启动 Activity
Intent intent = new Intent(context, MyActivity.class);
ams.startActivity(intent);

// 获取当前 Activity
Activity current = ams.getCurrentActivity();

// 获取所有任务栈
List<ActivityStack> stacks = ams.getActivityStacks();

// 获取任务栈信息
ActivityStack stack = stacks.get(0);
System.out.println(stack.getName());        // TaskStack_0
System.out.println(stack.size());           // 3
System.out.println(stack.isSingleInstance()); // false
```

### 2.2 任务栈查找

```java
// 查找指定 Activity
Activity activity = stack.findActivity(MainActivity.class);

// 清除 Activity 上方所有页面
stack.popAbove(activity);
```

## 3. 生命周期对比

### 3.1 Standard 模式
```
启动 Activity A:
  A: onCreate() → onStart() → onResume()

再次启动 A:
  A(旧): onPause()
  A(新): onCreate() → onStart() → onResume()
  A(旧): onStop()
```

### 3.2 SingleTop 模式（栈顶）
```
栈顶已存在 A:
  A: onPause() → onNewIntent() → onResume()
```

### 3.3 SingleTask 模式
```
栈内已存在 B，栈为 [A, B, C]:
  C: onPause()
  B: onNewIntent() → onRestart() → onStart() → onResume()
  C: onStop() → onDestroy()
```

## 4. 完整示例

### 4.1 Standard 购物详情

```java
public class ProductDetailActivity extends Activity {
    // 默认 STANDARD 模式
    
    @Override
    public void onCreate() {
        super.onCreate();
        int productId = getIntent().getIntExtra("product_id", 0);
        loadProduct(productId);
    }
}

// 每次查看商品都创建新实例
Intent intent = new Intent(this, ProductDetailActivity.class);
intent.putExtra("product_id", 123);
startActivity(intent);
```

### 4.2 SingleTop 搜索页

```java
public class SearchActivity extends Activity {
    
    public SearchActivity() {
        setLaunchMode(LaunchMode.SINGLE_TOP);
    }
    
    @Override
    public void onCreate() {
        super.onCreate();
        search(getIntent().getStringExtra("keyword"));
    }
    
    @Override
    public void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        // 新搜索，复用页面
        search(intent.getStringExtra("keyword"));
    }
    
    private void search(String keyword) {
        System.out.println("搜索: " + keyword);
    }
}
```

### 4.3 SingleTask 主页

```java
public class MainActivity extends Activity {
    
    public MainActivity() {
        setLaunchMode(LaunchMode.SINGLE_TASK);
    }
    
    @Override
    public void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        // 返回主页，刷新数据
        if (intent.getBooleanExtra("refresh", false)) {
            refreshHomeData();
        }
    }
}

// 从任意页面返回主页，清空中间页面
Intent intent = new Intent(this, MainActivity.class);
intent.putExtra("refresh", true);
startActivity(intent);
```

### 4.4 SingleInstance 分享页

```java
public class ShareActivity extends Activity {
    
    public ShareActivity() {
        setLaunchMode(LaunchMode.SINGLE_INSTANCE);
    }
    
    @Override
    public void onCreate() {
        super.onCreate();
        String content = getIntent().getStringExtra("content");
        showShareOptions(content);
    }
}

// 从任何应用调起，都是同一个实例
Intent intent = new Intent(this, ShareActivity.class);
intent.putExtra("content", "分享内容");
startActivity(intent);
```

## 5. 任务栈可视化

### 5.1 Standard 模式
```
Time    Stack
────────────────────────
 t0     [Main]
 t1     [Main, Detail]
 t2     [Main, Detail, Detail]  ← 两个Detail实例
 t3     [Main, Detail, Detail, Comment]
```

### 5.2 SingleTop 模式
```
Time    Stack                   Event
─────────────────────────────────────────
 t0     [Main, Search]
 t1     [Main, Search]         ← 再启动Search，复用栈顶
 t2     [Main, Search, Detail]
 t3     [Main, Search, Detail, Search] ← 新Search实例
```

### 5.3 SingleTask 模式
```
Time    Stack                   Event
─────────────────────────────────────────
 t0     [Main, List, Detail]
 t1     [Main]                 ← 启动Main，清空List、Detail
 t2     [Main, Detail]
 t3     [Main]                 ← 再启动Main，清空Detail
```

### 5.4 SingleInstance 模式
```
Time    Task1              Task2            Event
──────────────────────────────────────────────────
 t0     [Main]             []
 t1     [Main, Detail]     []
 t2     [Main, Detail]     [Share]         ← Share独立任务栈
 t3     [Main, Detail]     [Share]         ← 再启动Share，复用
 t4     [Main, Detail, A]  [Share]         ← 从Share启动A
```

## 6. Intent Flags

除了启动模式，还可以用 Intent 标志控制：

```java
Intent intent = new Intent(this, MainActivity.class);

// 清空栈顶到目标Activity之间的所有Activity
intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

// 创建新任务栈
intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

// 单例模式
intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
```

## 7. 最佳实践

### 7.1 选择启动模式

| 场景 | 启动模式 | 原因 |
|------|---------|------|
| 主页 | SingleTask | 全局唯一，返回时清空栈 |
| 详情页 | Standard | 允许多个实例 |
| 搜索页 | SingleTop | 避免重复堆栈 |
| 登录页 | SingleTask | 登录后清空之前页面 |
| 来电页 | SingleInstance | 全局唯一，独立显示 |

### 7.2 避免内存泄漏

```java
@Override
protected void onDestroy() {
    super.onDestroy();
    // 清理引用
    handler.removeCallbacksAndMessages(null);
    // 取消网络请求
    cancelRequests();
}
```

### 7.3 保存状态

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

## 8. 参考资源

- AOSP 源码: `frameworks/base/core/java/android/app/Activity.java`
- ActivityManagerService: `frameworks/base/services/core/java/com/android/server/am/`
