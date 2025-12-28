package com.jandriod.system;

import com.jandriod.framework.app.ContextImpl;
import com.jandriod.framework.server.ActivityManagerService;
import com.jandriod.linux.binder.ServiceManager;
import com.jandriod.runtime.core.Looper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 系统启动类 - 模拟Android系统启动流程
 * 对应AOSP启动流程：
 * 1. BootLoader
 * 2. Kernel
 * 3. Init进程
 * 4. Zygote进程
 * 5. SystemServer
 * 6. Launcher
 */
public class SystemServer {
    
    private static final Logger logger = LoggerFactory.getLogger(SystemServer.class);
    
    public static void main(String[] args) {
        logger.info("=== Jandriod System Starting ===");
        
        // 1. 准备主线程Looper
        Looper.prepareMainLooper();
        
        // 2. 启动系统服务
        startSystemServices();
        
        // 3. 进入主循环
        logger.info("=== System Ready ===");
        Looper.loop();
    }
    
    private static void startSystemServices() {
        logger.info("Starting system services...");
        
        // 启动ActivityManagerService
        ActivityManagerService ams = new ActivityManagerService();
        ServiceManager.addService("activity", ams);
        
        logger.info("System services started");
    }
}
