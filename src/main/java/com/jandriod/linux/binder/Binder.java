package com.jandriod.linux.binder;

import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeoutException;

/**
 * Linux内核层 - Binder本地对象
 * 对应AOSP: frameworks/native/libs/binder/Binder.cpp
 * 
 * 服务端Binder实体，处理客户端请求
 * 支持事务超时检测
 */
public class Binder implements IBinder {
    
    private static final long DEFAULT_TRANSACTION_TIMEOUT = 5000; // 5秒默认超时
    
    private String descriptor;
    private CopyOnWriteArrayList<DeathRecipient> recipients = new CopyOnWriteArrayList<>();
    private long transactionTimeout = DEFAULT_TRANSACTION_TIMEOUT;
    
    public Binder(String descriptor) {
        this.descriptor = descriptor;
    }
    
    @Override
    public boolean transact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
        // 本地Binder直接调用onTransact
        long startTime = System.currentTimeMillis();
        
        try {
            boolean result = onTransact(code, data, reply, flags);
            
            long duration = System.currentTimeMillis() - startTime;
            if (duration > transactionTimeout) {
                throw new RemoteException("Transaction timeout: " + duration + "ms");
            }
            
            return result;
        } catch (Exception e) {
            throw new RemoteException("Transaction failed", e);
        }
    }
    
    /**
     * 子类重写此方法处理请求
     */
    protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
        return false;
    }
    
    @Override
    public String getInterfaceDescriptor() {
        return descriptor;
    }
    
    @Override
    public boolean isBinderAlive() {
        return true; // 本地Binder始终存活
    }
    
    @Override
    public void linkToDeath(DeathRecipient recipient) {
        recipients.add(recipient);
    }
    
    @Override
    public boolean unlinkToDeath(DeathRecipient recipient) {
        return recipients.remove(recipient);
    }
    
    /**
     * 模拟Binder死亡
     */
    public void notifyDeath() {
        for (DeathRecipient recipient : recipients) {
            recipient.binderDied();
        }
    }
    
    /**
     * 设置事务超时时间
     */
    public void setTransactionTimeout(long timeoutMs) {
        this.transactionTimeout = timeoutMs;
    }
    
    /**
     * 获取事务超时时间
     */
    public long getTransactionTimeout() {
        return transactionTimeout;
    }
}