package com.jandriod.runtime.core;

import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Android Runtime层 - 消息队列
 * 对应AOSP: frameworks/base/core/java/android/os/MessageQueue.java
 * 
 * 按时间排序的优先级队列
 */
public class MessageQueue {
    
    private final PriorityBlockingQueue<Message> queue;
    private volatile boolean quitting = false;
    private final List<IdleHandler> idleHandlers = new CopyOnWriteArrayList<>();
    private int messageBarrier = -1; // 消息屏障ID
    
    public MessageQueue() {
        this.queue = new PriorityBlockingQueue<>(11, new Comparator<Message>() {
            @Override
            public int compare(Message m1, Message m2) {
                return Long.compare(m1.when, m2.when);
            }
        });
    }
    
    /**
     * 入队消息
     */
    public boolean enqueueMessage(Message msg) {
        if (quitting) {
            return false;
        }
        return queue.offer(msg);
    }
    
    /**
     * 取出下一条消息(阻塞)
     */
    public Message next() {
        int pendingIdleHandlerCount = -1;
        
        while (!quitting) {
            Message msg = queue.peek();
            
            if (msg == null) {
                // 队列为空，执行IdleHandler
                if (pendingIdleHandlerCount < 0) {
                    pendingIdleHandlerCount = idleHandlers.size();
                }
                
                if (pendingIdleHandlerCount > 0) {
                    for (IdleHandler handler : idleHandlers) {
                        try {
                            boolean keep = handler.queueIdle();
                            if (!keep) {
                                idleHandlers.remove(handler);
                            }
                        } catch (Exception e) {
                            // 忽略IdleHandler异常
                        }
                    }
                    pendingIdleHandlerCount = 0;
                }
                
                // 等待新消息
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                continue;
            }
            
            long now = System.currentTimeMillis();
            if (msg.when <= now) {
                // 如果有消息屏障，跳过同步消息，只处理异步消息
                if (messageBarrier > 0 && !msg.isAsynchronous()) {
                    // 寻找下一个异步消息
                    Message asyncMsg = findNextAsyncMessage();
                    if (asyncMsg != null) {
                        queue.remove(asyncMsg);
                        return asyncMsg;
                    }
                    try {
                        Thread.sleep(10);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    continue;
                }
                
                // 时间到了，取出消息
                return queue.poll();
            } else {
                // 还未到时间，等待
                try {
                    Thread.sleep(Math.min(msg.when - now, 10));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        return null;
    }
    
    /**
     * 查找下一个异步消息
     */
    private Message findNextAsyncMessage() {
        for (Message msg : queue) {
            if (msg.isAsynchronous()) {
                return msg;
            }
        }
        return null;
    }
    
    /**
     * 退出队列
     */
    public void quit() {
        quitting = true;
    }
    
    /**
     * 添加IdleHandler
     */
    public void addIdleHandler(IdleHandler handler) {
        if (handler == null) {
            throw new NullPointerException("handler is null");
        }
        idleHandlers.add(handler);
    }
    
    /**
     * 移除IdleHandler
     */
    public void removeIdleHandler(IdleHandler handler) {
        idleHandlers.remove(handler);
    }
    
    /**
     * 投递消息屏障（用于优先处理异步消息）
     */
    public int postSyncBarrier() {
        messageBarrier = System.identityHashCode(this);
        return messageBarrier;
    }
    
    /**
     * 移除消息屏障
     */
    public void removeSyncBarrier(int token) {
        if (messageBarrier == token) {
            messageBarrier = -1;
        }
    }
    
    /**
     * IdleHandler接口 - 在消息队列空闲时执行
     */
    public interface IdleHandler {
        /**
         * 队列空闲时回调
         * @return true=保持handler，false=执行一次后移除
         */
        boolean queueIdle();
    }
}
