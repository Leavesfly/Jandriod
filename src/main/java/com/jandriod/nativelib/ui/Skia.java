package com.jandriod.nativelib.ui;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Native层 - Skia图形库封装
 * 对应AOSP: external/skia/
 * 
 * 提供2D图形渲染能力
 */
public class Skia {
    
    private static final Logger logger = LoggerFactory.getLogger(Skia.class);
    
    static {
        logger.info("Skia library loaded");
    }
    
    /**
     * 初始化Skia
     */
    public static void init() {
        logger.info("Skia initialized");
    }
}
