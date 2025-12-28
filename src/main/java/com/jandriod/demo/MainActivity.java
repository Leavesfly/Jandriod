package com.jandriod.demo;

import com.jandriod.framework.app.*;
import com.jandriod.framework.view.View;

/**
 * Application层 - 示例Activity
 */
public class MainActivity extends Activity {
    
    @Override
    public void onCreate() {
        super.onCreate();
        
        // 创建简单视图
        View view = new View();
        view.setWidth(720);
        view.setHeight(1280);
        setContentView(view);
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
