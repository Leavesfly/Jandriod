package com.jandriod.linux.binder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Linux内核层 - Binder服务管理器
 * 对应AOSP: frameworks/native/cmds/servicemanager/
 * 
 * Android系统的"DNS"，管理所有系统服务的Binder引用
 * 句柄值固定为0，是第一个启动的Binder服务
 */
public class ServiceManager {
    
    private static final Logger logger = LoggerFactory.getLogger(ServiceManager.class);
    
    // 服务注册表
    private static final ConcurrentHashMap<String, IBinder> services = new ConcurrentHashMap<>();
    
    /**
     * 注册服务
     */
    public static void addService(String name, IBinder service) {
        logger.info("addService: name={}, descriptor={}", name, service.getInterfaceDescriptor());
        services.put(name, service);
    }
    
    /**
     * 获取服务
     */
    public static IBinder getService(String name) {
        IBinder service = services.get(name);
        logger.debug("getService: name={}, found={}", name, service != null);
        return service;
    }
    
    /**
     * 检查服务是否存在
     */
    public static boolean checkService(String name) {
        return services.containsKey(name);
    }
    
    /**
     * 列出所有服务
     */
    public static String[] listServices() {
        return services.keySet().toArray(new String[0]);
    }
}
