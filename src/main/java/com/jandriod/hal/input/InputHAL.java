package com.jandriod.hal.input;

/**
 * 硬件抽象层HAL - 输入设备接口
 * 对应AOSP: hardware/libhardware/include/hardware/input.h
 */
public interface InputHAL {
    
    /**
     * 输入事件类型
     */
    enum EventType {
        KEY_DOWN,
        KEY_UP,
        TOUCH_DOWN,
        TOUCH_MOVE,
        TOUCH_UP
    }
    
    /**
     * 注册输入事件监听器
     */
    void setEventListener(InputEventListener listener);
    
    /**
     * 开始接收输入事件
     */
    void start();
    
    /**
     * 停止接收输入事件
     */
    void stop();
    
    /**
     * 输入事件监听器
     */
    interface InputEventListener {
        void onInputEvent(EventType type, int x, int y, int keyCode);
    }
}
