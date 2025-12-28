package com.jandriod.nativelib.graphics;

import com.jandriod.nativelib.surface.Surface;

/**
 * Native层 - 画布
 * 对应AOSP: frameworks/base/graphics/java/android/graphics/Canvas.java
 * 
 * 提供2D绘制API
 */
public class Canvas {
    
    private Surface surface;
    
    public Canvas(Surface surface) {
        this.surface = surface;
    }
    
    /**
     * 绘制矩形
     */
    public void drawRect(int left, int top, int right, int bottom, int color) {
        byte[] buffer = surface.getBuffer();
        int width = surface.getWidth();
        
        // 简化实现：填充矩形区域
        for (int y = top; y < bottom && y < surface.getHeight(); y++) {
            for (int x = left; x < right && x < width; x++) {
                int offset = (y * width + x) * 4;
                if (offset + 3 < buffer.length) {
                    buffer[offset] = (byte) ((color >> 16) & 0xFF); // R
                    buffer[offset + 1] = (byte) ((color >> 8) & 0xFF); // G
                    buffer[offset + 2] = (byte) (color & 0xFF); // B
                    buffer[offset + 3] = (byte) ((color >> 24) & 0xFF); // A
                }
            }
        }
    }
    
    /**
     * 绘制文本(简化实现)
     */
    public void drawText(String text, int x, int y, int color) {
        // 简化：实际需要字体渲染
        drawRect(x, y, x + text.length() * 8, y + 12, color);
    }
    
    /**
     * 清空画布
     */
    public void clear(int color) {
        drawRect(0, 0, surface.getWidth(), surface.getHeight(), color);
    }
}
