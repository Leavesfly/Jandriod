package com.jandriod.linux.process;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.ArrayList;

/**
 * Linux内核层 - 进程管理器
 * 对应AOSP: kernel/kernel/sched.c
 * 
 * 管理系统中所有进程
 */
public class ProcessManager {
    
    private static final Logger logger = LoggerFactory.getLogger(ProcessManager.class);
    
    private static final ProcessManager instance = new ProcessManager();
    private final ConcurrentHashMap<Integer, Process> processes = new ConcurrentHashMap<>();
    
    private ProcessManager() {}
    
    public static ProcessManager getInstance() {
        return instance;
    }
    
    /**
     * 注册进程
     */
    public void registerProcess(Process process) {
        processes.put(process.getPid(), process);
        logger.info("Process registered: {}", process);
    }
    
    /**
     * 获取进程
     */
    public Process getProcess(int pid) {
        return processes.get(pid);
    }
    
    /**
     * 杀死进程
     */
    public boolean killProcess(int pid) {
        Process process = processes.get(pid);
        if (process != null) {
            process.kill();
            processes.remove(pid);
            logger.info("Process {} killed and removed", pid);
            return true;
        }
        return false;
    }
    
    /**
     * 获取所有进程
     */
    public List<Process> getAllProcesses() {
        return new ArrayList<>(processes.values());
    }
    
    /**
     * 根据UID获取进程列表
     */
    public List<Process> getProcessesByUid(int uid) {
        List<Process> result = new ArrayList<>();
        for (Process process : processes.values()) {
            if (process.getUid() == uid) {
                result.add(process);
            }
        }
        return result;
    }
    
    /**
     * 获取进程数量
     */
    public int getProcessCount() {
        return processes.size();
    }
}
