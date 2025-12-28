package com.jandriod.framework.app;

import com.jandriod.framework.server.ActivityManagerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Framework层 - Context实现类
 * 对应AOSP: frameworks/base/core/java/android/app/ContextImpl.java
 */
public class ContextImpl extends Context {
    
    private static final Logger logger = LoggerFactory.getLogger(ContextImpl.class);
    
    public static final String ACTIVITY_SERVICE = "activity";
    
    private String packageName;
    private Map<String, Object> systemServices = new HashMap<>();
    
    public ContextImpl(String packageName) {
        this.packageName = packageName;
    }
    
    public void setSystemService(String name, Object service) {
        systemServices.put(name, service);
    }
    
    @Override
    public Object getSystemService(String name) {
        return systemServices.get(name);
    }
    
    @Override
    public String getPackageName() {
        return packageName;
    }
    
    @Override
    public void startActivity(Intent intent) {
        ActivityManagerService ams = (ActivityManagerService) getSystemService(ACTIVITY_SERVICE);
        if (ams != null) {
            ams.startActivity(intent);
        }
    }
    
    @Override
    public void startService(Intent intent) {
        ActivityManagerService ams = (ActivityManagerService) getSystemService(ACTIVITY_SERVICE);
        if (ams != null) {
            ams.startService(intent);
        }
    }
    
    @Override
    public void sendBroadcast(Intent intent) {
        ActivityManagerService ams = (ActivityManagerService) getSystemService(ACTIVITY_SERVICE);
        if (ams != null) {
            ams.sendBroadcast(intent);
        }
    }
    
    @Override
    public void registerReceiver(BroadcastReceiver receiver, IntentFilter filter) {
        ActivityManagerService ams = (ActivityManagerService) getSystemService(ACTIVITY_SERVICE);
        if (ams != null) {
            ams.registerReceiver(receiver, filter);
        }
    }
}
