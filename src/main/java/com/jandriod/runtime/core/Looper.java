package com.jandriod.runtime.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Android Runtime层 - 消息循环
 * 对应AOSP: frameworks/base/core/java/android/os/Looper.java
 * 
 * 每个线程最多一个Looper，负责循环取消息并分发
 */
public class Looper {
    
    private static final Logger logger = LoggerFactory.getLogger(Looper.class);
    
    private static final ThreadLocal<Looper> threadLocal = new ThreadLocal<>();
    private static Looper mainLooper;
    
    private final MessageQueue queue;
    private final Thread thread;
    private volatile boolean quit = false;
    
    private Looper() {
        this.queue = new MessageQueue();
        this.thread = Thread.currentThread();
    }
    
    /**
     * 为当前线程准备Looper
     */
    public static void prepare() {
        if (threadLocal.get() != null) {
            throw new RuntimeException("Only one Looper may be created per thread");
        }
        threadLocal.set(new Looper());
    }
    
    /**
     * 准备主线程Looper
     */
    public static void prepareMainLooper() {
        prepare();
        synchronized (Looper.class) {
            if (mainLooper != null) {
                throw new IllegalStateException("The main Looper has already been prepared.");
            }
            mainLooper = myLooper();
        }
        logger.info("Main Looper prepared on thread: {}", Thread.currentThread().getName());
    }
    
    /**
     * 获取当前线程的Looper
     */
    public static Looper myLooper() {
        return threadLocal.get();
    }
    
    /**
     * 获取主线程Looper
     */
    public static Looper getMainLooper() {
        return mainLooper;
    }
    
    /**
     * 开始消息循环(阻塞调用)
     */
    public static void loop() {
        Looper me = myLooper();
        if (me == null) {
            throw new RuntimeException("No Looper; Looper.prepare() wasn't called on this thread.");
        }
        
        logger.info("Looper loop started on thread: {}", Thread.currentThread().getName());
        MessageQueue queue = me.queue;
        
        while (!me.quit) {
            Message msg = queue.next(); // 阻塞获取消息
            if (msg == null) {
                break;
            }
            
            try {
                msg.target.dispatchMessage(msg);
            } catch (Exception e) {
                logger.error("Exception dispatching message", e);
            } finally {
                msg.recycle();
            }
        }
        
        logger.info("Looper loop exited");
    }
    
    /**
     * 退出循环
     */
    public void quit() {
        queue.quit();
        quit = true;
    }
    
    public MessageQueue getQueue() {
        return queue;
    }
    
    public Thread getThread() {
        return thread;
    }
}
