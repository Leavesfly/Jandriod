package com.jandriod.framework.app;

import com.jandriod.framework.view.View;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Framework层 - Activity组件
 * 对应AOSP: frameworks/base/core/java/android/app/Activity.java
 * 
 * 四大组件之一，负责UI交互
 * 支持四种启动模式：standard, singleTop, singleTask, singleInstance
 */
public abstract class Activity extends Context {
    
    private static final Logger logger = LoggerFactory.getLogger(Activity.class);
    
    private ActivityState state = ActivityState.INITIAL;
    private Intent intent;
    private View contentView;
    private Application application;
    private LaunchMode launchMode = LaunchMode.STANDARD;
    
    public enum ActivityState {
        INITIAL,
        CREATED,
        STARTED,
        RESUMED,
        PAUSED,
        STOPPED,
        DESTROYED
    }
    
    /**
     * Activity启动模式
     */
    public enum LaunchMode {
        /**
         * 标准模式：每次启动都创建新实例
         */
        STANDARD,
        
        /**
         * 栈顶复用：如果实例在栈顶，则复用，调用onNewIntent
         */
        SINGLE_TOP,
        
        /**
         * 栈内复用：栈内存在实例则复用，将其上面的Activity出栈
         */
        SINGLE_TASK,
        
        /**
         * 单例模式：独占一个任务栈，全局唯一实例
         */
        SINGLE_INSTANCE
    }
    
    /**
     * Activity生命周期回调
     */
    public void onCreate() {
        logger.info("{} onCreate", getClass().getSimpleName());
        state = ActivityState.CREATED;
    }
    
    public void onStart() {
        logger.info("{} onStart", getClass().getSimpleName());
        state = ActivityState.STARTED;
    }
    
    public void onResume() {
        logger.info("{} onResume", getClass().getSimpleName());
        state = ActivityState.RESUMED;
    }
    
    public void onPause() {
        logger.info("{} onPause", getClass().getSimpleName());
        state = ActivityState.PAUSED;
    }
    
    public void onStop() {
        logger.info("{} onStop", getClass().getSimpleName());
        state = ActivityState.STOPPED;
    }
    
    public void onDestroy() {
        logger.info("{} onDestroy", getClass().getSimpleName());
        state = ActivityState.DESTROYED;
    }
    
    /**
     * 设置内容视图
     */
    public void setContentView(View view) {
        this.contentView = view;
    }
    
    public View getContentView() {
        return contentView;
    }
    
    public Intent getIntent() {
        return intent;
    }
    
    public void setIntent(Intent intent) {
        this.intent = intent;
    }
    
    public ActivityState getState() {
        return state;
    }
    
    public void setState(ActivityState state) {
        this.state = state;
    }
    
    public Application getApplication() {
        return application;
    }
    
    public void setApplication(Application application) {
        this.application = application;
    }
    
    @Override
    public String getPackageName() {
        return application != null ? application.getPackageName() : "unknown";
    }
    
    /**
     * 结束Activity
     */
    public void finish() {
        logger.info("{} finish", getClass().getSimpleName());
        // 由AMS负责调用生命周期
    }
    
    /**
     * 设置启动模式
     */
    public void setLaunchMode(LaunchMode mode) {
        this.launchMode = mode;
    }
    
    /**
     * 获取启动模式
     */
    public LaunchMode getLaunchMode() {
        return launchMode;
    }
    
    /**
     * 接收新Intent（用于singleTop/singleTask模式）
     */
    public void onNewIntent(Intent intent) {
        logger.info("{} onNewIntent", getClass().getSimpleName());
        this.intent = intent;
    }
}