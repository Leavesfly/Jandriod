package com.jandriod.runtime.core;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Android Runtime层 - 消息对象
 * 对应AOSP: frameworks/base/core/java/android/os/Message.java
 */
public class Message {
    
    public int what;
    public int arg1;
    public int arg2;
    public Object obj;
    public Runnable callback;
    
    long when;
    Handler target;
    private boolean async = false; // 是否为异步消息
    
    private static final Object poolSync = new Object();
    private static Message pool;
    private static final int MAX_POOL_SIZE = 50;
    private static final AtomicInteger poolSize = new AtomicInteger(0);
    
    Message next;
    
    /**
     * 从对象池获取Message
     */
    public static Message obtain() {
        synchronized (poolSync) {
            if (pool != null) {
                Message m = pool;
                pool = m.next;
                m.next = null;
                poolSize.decrementAndGet();
                return m;
            }
        }
        return new Message();
    }
    
    /**
     * 回收Message到对象池
     */
    public void recycle() {
        what = 0;
        arg1 = 0;
        arg2 = 0;
        obj = null;
        callback = null;
        target = null;
        when = 0;
        async = false;
        
        synchronized (poolSync) {
            if (poolSize.get() < MAX_POOL_SIZE) {
                next = pool;
                pool = this;
                poolSize.incrementAndGet();
            }
        }
    }
    
    /**
     * 设置异步消息标记
     */
    public void setAsynchronous(boolean async) {
        this.async = async;
    }
    
    /**
     * 是否为异步消息
     */
    public boolean isAsynchronous() {
        return async;
    }
}