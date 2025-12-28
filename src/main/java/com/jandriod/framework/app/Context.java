package com.jandriod.framework.app;

/**
 * Framework层 - 应用上下文
 * 对应AOSP: frameworks/base/core/java/android/content/Context.java
 * 
 * Android核心API，提供应用环境信息和系统服务访问
 */
public abstract class Context {
    
    /**
     * 获取系统服务
     */
    public abstract Object getSystemService(String name);
    
    /**
     * 启动Activity
     */
    public abstract void startActivity(Intent intent);
    
    /**
     * 启动Service
     */
    public abstract void startService(Intent intent);
    
    /**
     * 发送广播
     */
    public abstract void sendBroadcast(Intent intent);
    
    /**
     * 注册广播接收器
     */
    public abstract void registerReceiver(BroadcastReceiver receiver, IntentFilter filter);
    
    /**
     * 获取包名
     */
    public abstract String getPackageName();
}
