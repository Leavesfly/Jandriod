package com.jandriod.runtime.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Android Runtime层 - HandlerThread
 * 对应AOSP: frameworks/base/core/java/android/os/HandlerThread.java
 * 
 * 带Looper的工作线程
 */
public class HandlerThread extends Thread {
    
    private static final Logger logger = LoggerFactory.getLogger(HandlerThread.class);
    
    private Looper looper;
    private final Object lock = new Object();
    
    public HandlerThread(String name) {
        super(name);
    }
    
    @Override
    public void run() {
        Looper.prepare();
        
        synchronized (lock) {
            looper = Looper.myLooper();
            lock.notifyAll();
        }
        
        logger.info("HandlerThread {} started", getName());
        Looper.loop();
        logger.info("HandlerThread {} exited", getName());
    }
    
    /**
     * 获取Looper(阻塞等待)
     */
    public Looper getLooper() {
        if (!isAlive()) {
            return null;
        }
        
        synchronized (lock) {
            while (isAlive() && looper == null) {
                try {
                    lock.wait();
                } catch (InterruptedException ignored) {
                }
            }
        }
        return looper;
    }
    
    /**
     * 退出Looper
     */
    public boolean quit() {
        Looper looper = getLooper();
        if (looper != null) {
            looper.quit();
            return true;
        }
        return false;
    }
}
