package com.jandriod.linux.driver;

/**
 * Linux内核层 - 驱动接口
 * 对应AOSP: kernel/include/linux/device.h
 * 
 * 所有Linux驱动的基础接口
 */
public interface Driver {
    
    /**
     * 驱动初始化
     */
    boolean init();
    
    /**
     * 驱动清理
     */
    void cleanup();
    
    /**
     * 打开设备
     */
    boolean open();
    
    /**
     * 关闭设备
     */
    void close();
    
    /**
     * ioctl系统调用
     */
    int ioctl(int cmd, long arg);
    
    /**
     * 获取驱动名称
     */
    String getName();
    
    /**
     * 获取驱动版本
     */
    String getVersion();
}
