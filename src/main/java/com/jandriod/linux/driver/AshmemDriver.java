package com.jandriod.linux.driver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Linux内核层 - Ashmem匿名共享内存驱动
 * 对应AOSP: kernel/drivers/staging/android/ashmem.c
 * 
 * Android特有的共享内存机制，可被LMK回收
 */
public class AshmemDriver implements Driver {
    
    private static final Logger logger = LoggerFactory.getLogger(AshmemDriver.class);
    
    private static final String DRIVER_NAME = "ashmem";
    private static final String VERSION = "1.0";
    
    private static final AtomicInteger handleCounter = new AtomicInteger(1);
    private final ConcurrentHashMap<Integer, AshmemRegion> regions = new ConcurrentHashMap<>();
    
    private boolean initialized = false;
    
    @Override
    public boolean init() {
        if (!initialized) {
            logger.info("Ashmem driver initialized");
            initialized = true;
        }
        return true;
    }
    
    @Override
    public void cleanup() {
        regions.clear();
        initialized = false;
        logger.info("Ashmem driver cleaned up");
    }
    
    @Override
    public boolean open() {
        return initialized;
    }
    
    @Override
    public void close() {
        // Ashmem区域在close时不会立即释放
    }
    
    @Override
    public int ioctl(int cmd, long arg) {
        // 简化实现
        return 0;
    }
    
    /**
     * 创建共享内存区域
     */
    public int create(String name, long size) {
        int handle = handleCounter.getAndIncrement();
        AshmemRegion region = new AshmemRegion(handle, name, size);
        regions.put(handle, region);
        
        logger.info("Ashmem region created: handle={}, name={}, size={}KB",
            handle, name, size / 1024);
        
        return handle;
    }
    
    /**
     * 释放共享内存区域
     */
    public boolean release(int handle) {
        AshmemRegion region = regions.remove(handle);
        if (region != null) {
            logger.info("Ashmem region released: handle={}", handle);
            return true;
        }
        return false;
    }
    
    /**
     * 获取共享内存区域
     */
    public AshmemRegion getRegion(int handle) {
        return regions.get(handle);
    }
    
    @Override
    public String getName() {
        return DRIVER_NAME;
    }
    
    @Override
    public String getVersion() {
        return VERSION;
    }
    
    /**
     * Ashmem共享内存区域
     */
    public static class AshmemRegion {
        private final int handle;
        private final String name;
        private final long size;
        private final long createTime;
        private boolean pinned;
        
        public AshmemRegion(int handle, String name, long size) {
            this.handle = handle;
            this.name = name;
            this.size = size;
            this.createTime = System.currentTimeMillis();
            this.pinned = true; // 默认锁定
        }
        
        public int getHandle() {
            return handle;
        }
        
        public String getName() {
            return name;
        }
        
        public long getSize() {
            return size;
        }
        
        public boolean isPinned() {
            return pinned;
        }
        
        public void pin() {
            this.pinned = true;
        }
        
        public void unpin() {
            this.pinned = false;
        }
        
        @Override
        public String toString() {
            return String.format("AshmemRegion{handle=%d, name='%s', size=%dKB, pinned=%s}",
                handle, name, size / 1024, pinned);
        }
    }
}
