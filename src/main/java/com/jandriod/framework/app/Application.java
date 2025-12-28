package com.jandriod.framework.app;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Framework层 - Application应用
 * 对应AOSP: frameworks/base/core/java/android/app/Application.java
 * 
 * 应用全局上下文
 */
public class Application extends Context {
    
    private static final Logger logger = LoggerFactory.getLogger(Application.class);
    
    private String packageName;
    private ContextImpl contextImpl;
    
    public void onCreate() {
        logger.info("Application onCreate");
    }
    
    @Override
    public String getPackageName() {
        return packageName;
    }
    
    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }
    
    public void setContextImpl(ContextImpl contextImpl) {
        this.contextImpl = contextImpl;
    }
    
    @Override
    public Object getSystemService(String name) {
        return contextImpl != null ? contextImpl.getSystemService(name) : null;
    }
    
    @Override
    public void startActivity(Intent intent) {
        if (contextImpl != null) contextImpl.startActivity(intent);
    }
    
    @Override
    public void startService(Intent intent) {
        if (contextImpl != null) contextImpl.startService(intent);
    }
    
    @Override
    public void sendBroadcast(Intent intent) {
        if (contextImpl != null) contextImpl.sendBroadcast(intent);
    }
    
    @Override
    public void registerReceiver(BroadcastReceiver receiver, IntentFilter filter) {
        if (contextImpl != null) contextImpl.registerReceiver(receiver, filter);
    }
}
