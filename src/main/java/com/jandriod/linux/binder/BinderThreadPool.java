package com.jandriod.linux.binder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Linux内核层 - Binder线程池
 * 对应AOSP: kernel/drivers/android/binder.c (binder_thread_read/write)
 * 
 * Binder驱动维护的线程池，用于并发处理跨进程调用
 * 默认最大15个线程，最小1个线程
 */
public class BinderThreadPool {
    
    private static final Logger logger = LoggerFactory.getLogger(BinderThreadPool.class);
    
    // Binder线程池配置
    private static final int MAX_THREADS = 15;
    private static final int MIN_THREADS = 1;
    private static final int THREAD_IDLE_TIMEOUT = 30; // 秒
    
    private static final AtomicInteger threadIdCounter = new AtomicInteger(1);
    
    private final ExecutorService executor;
    private final String processName;
    
    public BinderThreadPool(String processName) {
        this.processName = processName;
        this.executor = new ThreadPoolExecutor(
            MIN_THREADS,
            MAX_THREADS,
            THREAD_IDLE_TIMEOUT,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(),
            new BinderThreadFactory(processName),
            new ThreadPoolExecutor.CallerRunsPolicy()
        );
        
        logger.info("BinderThreadPool initialized for process: {}", processName);
    }
    
    /**
     * 提交Binder事务到线程池
     */
    public Future<Boolean> submitTransaction(BinderTransaction transaction) {
        return executor.submit(() -> {
            try {
                logger.debug("Processing transaction on thread: {}", Thread.currentThread().getName());
                return transaction.execute();
            } catch (Exception e) {
                logger.error("Transaction execution failed", e);
                return false;
            }
        });
    }
    
    /**
     * 执行Binder事务（同步）
     */
    public boolean executeTransaction(BinderTransaction transaction, long timeoutMs) 
            throws RemoteException, TimeoutException {
        Future<Boolean> future = submitTransaction(transaction);
        
        try {
            return future.get(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RemoteException("Transaction interrupted", e);
        } catch (ExecutionException e) {
            throw new RemoteException("Transaction execution error", e.getCause());
        } catch (TimeoutException e) {
            future.cancel(true);
            throw new TimeoutException("Transaction timeout after " + timeoutMs + "ms");
        }
    }
    
    /**
     * 获取线程池状态
     */
    public PoolStatus getStatus() {
        if (executor instanceof ThreadPoolExecutor) {
            ThreadPoolExecutor tpe = (ThreadPoolExecutor) executor;
            return new PoolStatus(
                tpe.getActiveCount(),
                tpe.getPoolSize(),
                tpe.getQueue().size(),
                tpe.getCompletedTaskCount()
            );
        }
        return new PoolStatus(0, 0, 0, 0);
    }
    
    /**
     * 关闭线程池
     */
    public void shutdown() {
        logger.info("Shutting down BinderThreadPool for process: {}", processName);
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * Binder线程工厂
     */
    private static class BinderThreadFactory implements ThreadFactory {
        private final String processName;
        
        BinderThreadFactory(String processName) {
            this.processName = processName;
        }
        
        @Override
        public Thread newThread(Runnable r) {
            Thread thread = new Thread(r);
            thread.setName("Binder:" + processName + "_" + threadIdCounter.getAndIncrement());
            thread.setDaemon(false);
            return thread;
        }
    }
    
    /**
     * Binder事务接口
     */
    public interface BinderTransaction {
        boolean execute() throws RemoteException;
    }
    
    /**
     * 线程池状态
     */
    public static class PoolStatus {
        public final int activeThreads;
        public final int totalThreads;
        public final int queuedTasks;
        public final long completedTasks;
        
        public PoolStatus(int activeThreads, int totalThreads, int queuedTasks, long completedTasks) {
            this.activeThreads = activeThreads;
            this.totalThreads = totalThreads;
            this.queuedTasks = queuedTasks;
            this.completedTasks = completedTasks;
        }
        
        @Override
        public String toString() {
            return String.format("PoolStatus{active=%d, total=%d, queued=%d, completed=%d}",
                activeThreads, totalThreads, queuedTasks, completedTasks);
        }
    }
}
