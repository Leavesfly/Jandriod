package com.jandriod.nativelib.surface;

/**
 * Native层 - Surface画布
 * 对应AOSP: frameworks/native/libs/gui/Surface.cpp
 * 
 * 应用绘制的目标画布，底层是一块共享内存
 */
public class Surface {
    
    private String name;
    private int width;
    private int height;
    private byte[] buffer;
    
    public Surface(String name, int width, int height) {
        this.name = name;
        this.width = width;
        this.height = height;
        this.buffer = new byte[width * height * 4]; // RGBA
    }
    
    public String getName() {
        return name;
    }
    
    public int getWidth() {
        return width;
    }
    
    public int getHeight() {
        return height;
    }
    
    public byte[] getBuffer() {
        return buffer;
    }
    
    /**
     * 锁定画布用于绘制
     */
    public com.jandriod.nativelib.graphics.Canvas lockCanvas() {
        return new com.jandriod.nativelib.graphics.Canvas(this);
    }
    
    /**
     * 解锁画布并提交绘制结果
     */
    public void unlockCanvasAndPost(com.jandriod.nativelib.graphics.Canvas canvas) {
        // 通知SurfaceFlinger刷新
    }
}
