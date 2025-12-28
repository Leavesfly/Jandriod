package com.jandriod.demo;

import com.jandriod.framework.app.Application;

/**
 * Application层 - 示例Application
 */
public class DemoApplication extends Application {
    
    @Override
    public void onCreate() {
        super.onCreate();
        setPackageName("com.jandriod.demo");
    }
}
