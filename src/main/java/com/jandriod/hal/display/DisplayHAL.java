package com.jandriod.hal.display;

/**
 * 硬件抽象层HAL - 显示设备接口
 * 对应AOSP: hardware/libhardware/include/hardware/fb.h
 * 
 * 抽象底层显示硬件，提供统一接口给上层
 */
public interface DisplayHAL {
    
    /**
     * 初始化显示设备
     */
    boolean init(int width, int height);
    
    /**
     * 刷新屏幕缓冲区
     */
    void swapBuffers(byte[] buffer);
    
    /**
     * 获取屏幕宽度
     */
    int getWidth();
    
    /**
     * 获取屏幕高度
     */
    int getHeight();
    
    /**
     * 关闭显示设备
     */
    void close();
}
