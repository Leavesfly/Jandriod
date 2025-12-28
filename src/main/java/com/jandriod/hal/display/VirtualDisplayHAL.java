package com.jandriod.hal.display;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 硬件抽象层HAL - 虚拟显示设备实现
 */
public class VirtualDisplayHAL implements DisplayHAL {
    
    private static final Logger logger = LoggerFactory.getLogger(VirtualDisplayHAL.class);
    
    private int width;
    private int height;
    private byte[] frameBuffer;
    
    @Override
    public boolean init(int width, int height) {
        this.width = width;
        this.height = height;
        this.frameBuffer = new byte[width * height * 4]; // RGBA
        logger.info("Display initialized: {}x{}", width, height);
        return true;
    }
    
    @Override
    public void swapBuffers(byte[] buffer) {
        System.arraycopy(buffer, 0, frameBuffer, 0, Math.min(buffer.length, frameBuffer.length));
        logger.debug("Frame buffer swapped");
    }
    
    @Override
    public int getWidth() {
        return width;
    }
    
    @Override
    public int getHeight() {
        return height;
    }
    
    @Override
    public void close() {
        logger.info("Display closed");
    }
}
