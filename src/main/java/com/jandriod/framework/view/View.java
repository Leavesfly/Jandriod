package com.jandriod.framework.view;

/**
 * Framework层 - View视图基类
 * 对应AOSP: frameworks/base/core/java/android/view/View.java
 */
public class View {
    
    protected int width;
    protected int height;
    
    public View() {
    }
    
    public int getWidth() {
        return width;
    }
    
    public int getHeight() {
        return height;
    }
    
    public void setWidth(int width) {
        this.width = width;
    }
    
    public void setHeight(int height) {
        this.height = height;
    }
    
    /**
     * 测量视图尺寸
     */
    public void measure(int widthMeasureSpec, int heightMeasureSpec) {
        // 简化实现
    }
    
    /**
     * 布局视图位置
     */
    public void layout(int left, int top, int right, int bottom) {
        // 简化实现
    }
    
    /**
     * 绘制视图
     */
    public void draw() {
        // 简化实现
    }
}
