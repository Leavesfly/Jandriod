package com.jandriod.linux.binder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Linux内核层 - Binder代理对象
 * 对应AOSP: frameworks/native/libs/binder/BpBinder.cpp
 * 
 * 客户端持有的远程Binder引用，通过Binder驱动转发请求
 */
public class BinderProxy implements IBinder {
    
    private static final Logger logger = LoggerFactory.getLogger(BinderProxy.class);
    
    private final IBinder remote;
    private final String descriptor;
    
    public BinderProxy(IBinder remote, String descriptor) {
        this.remote = remote;
        this.descriptor = descriptor;
    }
    
    @Override
    public boolean transact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
        logger.debug("BinderProxy transact: code={}, descriptor={}", code, descriptor);
        
        // 模拟跨进程调用(真实场景通过ioctl系统调用进入内核)
        try {
            return remote.transact(code, data, reply, flags);
        } catch (Exception e) {
            throw new RemoteException("Binder transaction failed", e);
        }
    }
    
    @Override
    public String getInterfaceDescriptor() {
        return descriptor;
    }
    
    @Override
    public boolean isBinderAlive() {
        return remote.isBinderAlive();
    }
    
    @Override
    public void linkToDeath(DeathRecipient recipient) {
        remote.linkToDeath(recipient);
    }
    
    @Override
    public boolean unlinkToDeath(DeathRecipient recipient) {
        return remote.unlinkToDeath(recipient);
    }
}
