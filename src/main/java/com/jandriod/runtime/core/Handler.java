package com.jandriod.runtime.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.*;

/**
 * Android Runtime层 - Handler消息机制
 * 对应AOSP: frameworks/base/core/java/android/os/Handler.java
 * 
 * 用于线程间通信，是Android异步编程的基础
 */
public class Handler {
    
    private static final Logger logger = LoggerFactory.getLogger(Handler.class);
    
    private final Looper looper;
    private final MessageQueue queue;
    
    public Handler() {
        this(Looper.myLooper());
    }
    
    public Handler(Looper looper) {
        if (looper == null) {
            throw new RuntimeException("Can't create handler inside thread that has not called Looper.prepare()");
        }
        this.looper = looper;
        this.queue = looper.getQueue();
    }
    
    /**
     * 发送消息
     */
    public final boolean sendMessage(Message msg) {
        return sendMessageDelayed(msg, 0);
    }
    
    /**
     * 延迟发送消息
     */
    public final boolean sendMessageDelayed(Message msg, long delayMillis) {
        msg.target = this;
        msg.when = System.currentTimeMillis() + delayMillis;
        return queue.enqueueMessage(msg);
    }
    
    /**
     * 发送空消息
     */
    public final boolean sendEmptyMessage(int what) {
        Message msg = Message.obtain();
        msg.what = what;
        return sendMessage(msg);
    }
    
    /**
     * 投递Runnable
     */
    public final boolean post(Runnable r) {
        Message msg = Message.obtain();
        msg.callback = r;
        return sendMessage(msg);
    }
    
    /**
     * 延迟投递Runnable
     */
    public final boolean postDelayed(Runnable r, long delayMillis) {
        Message msg = Message.obtain();
        msg.callback = r;
        return sendMessageDelayed(msg, delayMillis);
    }
    
    /**
     * 处理消息(子类重写)
     */
    public void handleMessage(Message msg) {
        // 子类实现
    }
    
    /**
     * 分发消息
     */
    public void dispatchMessage(Message msg) {
        if (msg.callback != null) {
            msg.callback.run();
        } else {
            handleMessage(msg);
        }
    }
}
