package com.jandriod.linux.memory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Linux内核层 - 内存管理
 * 对应AOSP: kernel/mm/
 * 
 * 模拟Linux内存管理机制
 */
public class MemoryManager {
    
    private static final Logger logger = LoggerFactory.getLogger(MemoryManager.class);
    
    private static final MemoryManager instance = new MemoryManager();
    
    // 内存统计
    private final AtomicLong totalMemory = new AtomicLong(4L * 1024 * 1024 * 1024); // 4GB
    private final AtomicLong usedMemory = new AtomicLong(0);
    private final AtomicLong cachedMemory = new AtomicLong(0);
    
    // OOM配置
    private static final long OOM_THRESHOLD = 100 * 1024 * 1024; // 100MB
    
    private MemoryManager() {}
    
    public static MemoryManager getInstance() {
        return instance;
    }
    
    /**
     * 分配内存
     */
    public boolean allocate(int pid, long size) {
        long available = getAvailableMemory();
        
        if (size > available) {
            logger.warn("OOM: Process {} tried to allocate {}KB but only {}KB available",
                pid, size / 1024, available / 1024);
            
            if (available < OOM_THRESHOLD) {
                triggerLowMemoryKiller(pid);
            }
            return false;
        }
        
        usedMemory.addAndGet(size);
        logger.debug("Memory allocated: {}KB to process {}", size / 1024, pid);
        return true;
    }
    
    /**
     * 释放内存
     */
    public void free(int pid, long size) {
        usedMemory.addAndGet(-size);
        logger.debug("Memory freed: {}KB from process {}", size / 1024, pid);
    }
    
    /**
     * 触发低内存杀手(LMK)
     */
    private void triggerLowMemoryKiller(int requestingPid) {
        logger.warn("Low Memory Killer triggered! Requesting process: {}", requestingPid);
        // 实际场景会根据oom_adj值杀死低优先级进程
    }
    
    /**
     * 获取可用内存
     */
    public long getAvailableMemory() {
        return totalMemory.get() - usedMemory.get();
    }
    
    /**
     * 获取已用内存
     */
    public long getUsedMemory() {
        return usedMemory.get();
    }
    
    /**
     * 获取总内存
     */
    public long getTotalMemory() {
        return totalMemory.get();
    }
    
    /**
     * 获取缓存内存
     */
    public long getCachedMemory() {
        return cachedMemory.get();
    }
    
    /**
     * 获取内存使用率
     */
    public double getMemoryUsage() {
        return (double) usedMemory.get() / totalMemory.get() * 100;
    }
    
    /**
     * 内存信息
     */
    public MemoryInfo getMemoryInfo() {
        return new MemoryInfo(
            totalMemory.get(),
            usedMemory.get(),
            getAvailableMemory(),
            cachedMemory.get()
        );
    }
    
    public static class MemoryInfo {
        public final long totalMemory;
        public final long usedMemory;
        public final long availableMemory;
        public final long cachedMemory;
        
        public MemoryInfo(long totalMemory, long usedMemory, long availableMemory, long cachedMemory) {
            this.totalMemory = totalMemory;
            this.usedMemory = usedMemory;
            this.availableMemory = availableMemory;
            this.cachedMemory = cachedMemory;
        }
        
        @Override
        public String toString() {
            return String.format("MemoryInfo{total=%dMB, used=%dMB, available=%dMB, cached=%dMB}",
                totalMemory / 1024 / 1024,
                usedMemory / 1024 / 1024,
                availableMemory / 1024 / 1024,
                cachedMemory / 1024 / 1024);
        }
    }
}
