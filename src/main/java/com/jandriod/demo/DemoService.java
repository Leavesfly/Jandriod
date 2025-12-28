package com.jandriod.demo;

import com.jandriod.framework.app.*;

/**
 * Application层 - 示例Service
 */
public class DemoService extends Service {
    
    @Override
    public void onCreate() {
        super.onCreate();
    }
    
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return super.onStartCommand(intent, flags, startId);
    }
    
    @Override
    public Object getSystemService(String name) {
        return null;
    }
    
    @Override
    public void startActivity(Intent intent) {
    }
    
    @Override
    public void startService(Intent intent) {
    }
    
    @Override
    public void sendBroadcast(Intent intent) {
    }
    
    @Override
    public void registerReceiver(BroadcastReceiver receiver, IntentFilter filter) {
    }
}
