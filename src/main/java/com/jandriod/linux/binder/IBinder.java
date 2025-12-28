package com.jandriod.linux.binder;

/**
 * Linux内核层 - Binder驱动接口
 * 对应AOSP: kernel/drivers/staging/android/binder.c
 * 
 * Binder是Android最核心的IPC机制，基于内存映射实现高效跨进程通信
 */
public interface IBinder {
    
    /**
     * 执行跨进程调用
     * @param code 方法标识码
     * @param data 请求数据
     * @param reply 返回数据
     * @param flags 调用标志(0=同步, 1=异步)
     * @return 是否成功
     */
    boolean transact(int code, Parcel data, Parcel reply, int flags) throws RemoteException;
    
    /**
     * 获取Binder描述符(唯一标识)
     */
    String getInterfaceDescriptor();
    
    /**
     * 检查Binder是否存活
     */
    boolean isBinderAlive();
    
    /**
     * 注册死亡通知
     */
    void linkToDeath(DeathRecipient recipient);
    
    /**
     * 取消死亡通知
     */
    boolean unlinkToDeath(DeathRecipient recipient);
}
