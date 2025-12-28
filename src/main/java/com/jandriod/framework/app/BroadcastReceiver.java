package com.jandriod.framework.app;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Framework层 - 广播接收器
 * 对应AOSP: frameworks/base/core/java/android/content/BroadcastReceiver.java
 * 
 * 四大组件之一，接收系统或应用广播
 */
public abstract class BroadcastReceiver {
    
    private static final Logger logger = LoggerFactory.getLogger(BroadcastReceiver.class);
    
    /**
     * 接收广播回调
     */
    public abstract void onReceive(Context context, Intent intent);
}
