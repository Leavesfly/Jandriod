package com.jandriod.framework.app;

import com.jandriod.linux.binder.IBinder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Framework层 - Service组件
 * 对应AOSP: frameworks/base/core/java/android/app/Service.java
 * 
 * 四大组件之一，后台服务
 */
public abstract class Service extends Context {
    
    private static final Logger logger = LoggerFactory.getLogger(Service.class);
    
    private Application application;
    
    /**
     * Service生命周期回调
     */
    public void onCreate() {
        logger.info("{} onCreate", getClass().getSimpleName());
    }
    
    public int onStartCommand(Intent intent, int flags, int startId) {
        logger.info("{} onStartCommand", getClass().getSimpleName());
        return START_STICKY;
    }
    
    public IBinder onBind(Intent intent) {
        logger.info("{} onBind", getClass().getSimpleName());
        return null;
    }
    
    public void onDestroy() {
        logger.info("{} onDestroy", getClass().getSimpleName());
    }
    
    public static final int START_STICKY = 1;
    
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
}
