package com.jandriod.hal.input;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 硬件抽象层HAL - 虚拟输入设备实现
 */
public class VirtualInputHAL implements InputHAL {
    
    private static final Logger logger = LoggerFactory.getLogger(VirtualInputHAL.class);
    
    private InputEventListener listener;
    private volatile boolean running;
    
    @Override
    public void setEventListener(InputEventListener listener) {
        this.listener = listener;
    }
    
    @Override
    public void start() {
        running = true;
        logger.info("Input HAL started");
    }
    
    @Override
    public void stop() {
        running = false;
        logger.info("Input HAL stopped");
    }
    
    /**
     * 模拟触摸事件(供测试使用)
     */
    public void simulateTouch(EventType type, int x, int y) {
        if (listener != null && running) {
            listener.onInputEvent(type, x, y, 0);
        }
    }
    
    /**
     * 模拟按键事件(供测试使用)
     */
    public void simulateKey(EventType type, int keyCode) {
        if (listener != null && running) {
            listener.onInputEvent(type, 0, 0, keyCode);
        }
    }
}
