package com.jandriod;

import com.jandriod.demo.*;
import com.jandriod.framework.app.*;
import com.jandriod.framework.server.ActivityManagerService;
import com.jandriod.linux.binder.ServiceManager;
import com.jandriod.runtime.core.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Jandriod系统测试主类
 */
public class JandriodDemo {
    
    private static final Logger logger = LoggerFactory.getLogger(JandriodDemo.class);
    
    public static void main(String[] args) {
        logger.info("========================================");
        logger.info("  Jandriod - Java Android Simulator");
        logger.info("  按Android架构分层实现教学系统");
        logger.info("========================================\n");
        
        // 启动系统
        startSystem();
        
        // 测试Handler消息机制
        testHandlerMechanism();
        
        // 测试四大组件
        testFourComponents();
        
        // 测试广播机制
        testBroadcast();
        
        logger.info("\n========================================");
        logger.info("  所有测试完成！");
        logger.info("========================================");
        
        System.exit(0);
    }
    
    /**
     * 启动系统
     */
    private static void startSystem() {
        logger.info("\n[1] 启动Android系统...");
        
        // 准备主线程Looper
        Looper.prepareMainLooper();
        logger.info("  ✓ 主线程Looper已准备");
        
        // 启动系统服务
        ActivityManagerService ams = new ActivityManagerService();
        ServiceManager.addService("activity", ams);
        logger.info("  ✓ ActivityManagerService已启动");
        
        logger.info("  ✓ 系统启动完成\n");
    }
    
    /**
     * 测试Handler消息机制
     */
    private static void testHandlerMechanism() {
        logger.info("[2] 测试Handler消息机制...");
        
        // 创建HandlerThread
        HandlerThread thread = new HandlerThread("WorkerThread");
        thread.start();
        
        Handler handler = new Handler(thread.getLooper()) {
            @Override
            public void handleMessage(Message msg) {
                logger.info("  ✓ 收到消息: what={}, obj={}", msg.what, msg.obj);
            }
        };
        
        // 发送消息
        Message msg = Message.obtain();
        msg.what = 100;
        msg.obj = "Hello from Handler!";
        handler.sendMessage(msg);
        
        // 投递Runnable
        handler.post(() -> {
            logger.info("  ✓ Runnable执行完成");
        });
        
        // 等待消息处理
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        thread.quit();
        logger.info("  ✓ Handler测试完成\n");
    }
    
    /**
     * 测试四大组件
     */
    private static void testFourComponents() {
        logger.info("[3] 测试四大组件...");
        
        ActivityManagerService ams = (ActivityManagerService) ServiceManager.getService("activity");
        
        // 测试Activity
        logger.info("  [Activity测试]");
        Intent activityIntent = new Intent(null, MainActivity.class);
        activityIntent.putExtra("data", "test data");
        ams.startActivity(activityIntent);
        
        Activity currentActivity = ams.getCurrentActivity();
        if (currentActivity != null) {
            logger.info("  ✓ Activity启动成功: {}", currentActivity.getClass().getSimpleName());
        }
        
        // 测试Service
        logger.info("\n  [Service测试]");
        Intent serviceIntent = new Intent(null, DemoService.class);
        ams.startService(serviceIntent);
        logger.info("  ✓ Service启动成功");
        
        logger.info("  ✓ 四大组件测试完成\n");
    }
    
    /**
     * 测试广播机制
     */
    private static void testBroadcast() {
        logger.info("[4] 测试广播机制...");
        
        ActivityManagerService ams = (ActivityManagerService) ServiceManager.getService("activity");
        
        // 注册广播接收器
        DemoBroadcastReceiver receiver = new DemoBroadcastReceiver();
        IntentFilter filter = new IntentFilter("com.jandriod.ACTION_TEST");
        ams.registerReceiver(receiver, filter);
        logger.info("  ✓ 广播接收器已注册");
        
        // 发送广播
        Intent broadcast = new Intent("com.jandriod.ACTION_TEST");
        broadcast.putExtra("message", "Hello Broadcast!");
        ams.sendBroadcast(broadcast);
        logger.info("  ✓ 广播已发送");
        
        logger.info("  ✓ 广播测试完成\n");
    }
}
