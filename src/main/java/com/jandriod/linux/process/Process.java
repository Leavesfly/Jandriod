package com.jandriod.linux.process;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Linux内核层 - 进程
 * 对应AOSP: kernel/include/linux/sched.h (task_struct)
 * 
 * Android中每个应用运行在独立的Linux进程中
 */
public class Process {
    
    private static final Logger logger = LoggerFactory.getLogger(Process.class);
    
    private static final AtomicInteger pidCounter = new AtomicInteger(1000);
    
    private final int pid;
    private final int uid;
    private final int gid;
    private final String name;
    private ProcessState state;
    private final long createTime;
    
    // 进程优先级
    private int priority;
    private int niceness;
    
    public enum ProcessState {
        RUNNING,    // R
        SLEEPING,   // S
        STOPPED,    // T
        ZOMBIE,     // Z
        DEAD        // X
    }
    
    public Process(String name, int uid, int gid) {
        this.pid = pidCounter.getAndIncrement();
        this.uid = uid;
        this.gid = gid;
        this.name = name;
        this.state = ProcessState.RUNNING;
        this.createTime = System.currentTimeMillis();
        this.priority = 120; // 默认优先级
        this.niceness = 0;
        
        logger.info("Process created: pid={}, name={}, uid={}", pid, name, uid);
    }
    
    /**
     * 设置进程优先级
     */
    public void setPriority(int priority) {
        this.priority = priority;
        logger.debug("Process {} priority set to {}", pid, priority);
    }
    
    /**
     * 设置nice值(-20~19，越小优先级越高)
     */
    public void setNiceness(int niceness) {
        if (niceness < -20 || niceness > 19) {
            throw new IllegalArgumentException("Nice value must be between -20 and 19");
        }
        this.niceness = niceness;
        this.priority = 120 + niceness; // Linux默认优先级计算
    }
    
    /**
     * 杀死进程
     */
    public void kill() {
        this.state = ProcessState.DEAD;
        logger.info("Process {} killed", pid);
    }
    
    /**
     * 模拟fork()系统调用
     */
    public Process fork() {
        Process child = new Process(this.name + "_child", this.uid, this.gid);
        child.priority = this.priority;
        child.niceness = this.niceness;
        logger.info("Process {} forked child {}", this.pid, child.pid);
        return child;
    }
    
    public int getPid() {
        return pid;
    }
    
    public int getUid() {
        return uid;
    }
    
    public int getGid() {
        return gid;
    }
    
    public String getName() {
        return name;
    }
    
    public ProcessState getState() {
        return state;
    }
    
    public void setState(ProcessState state) {
        this.state = state;
    }
    
    public int getPriority() {
        return priority;
    }
    
    public int getNiceness() {
        return niceness;
    }
    
    public long getCreateTime() {
        return createTime;
    }
    
    @Override
    public String toString() {
        return String.format("Process{pid=%d, name='%s', uid=%d, state=%s, priority=%d}",
            pid, name, uid, state, priority);
    }
}
