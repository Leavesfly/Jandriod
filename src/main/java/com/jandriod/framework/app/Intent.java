package com.jandriod.framework.app;

import java.util.HashMap;
import java.util.Map;

/**
 * Framework层 - Intent意图
 * 对应AOSP: frameworks/base/core/java/android/content/Intent.java
 * 
 * 组件间通信的载体
 */
public class Intent {
    
    private String action;
    private Class<?> targetClass;
    private Map<String, Object> extras = new HashMap<>();
    
    public Intent() {
    }
    
    public Intent(String action) {
        this.action = action;
    }
    
    public Intent(Context context, Class<?> cls) {
        this.targetClass = cls;
    }
    
    public String getAction() {
        return action;
    }
    
    public Intent setAction(String action) {
        this.action = action;
        return this;
    }
    
    public Class<?> getTargetClass() {
        return targetClass;
    }
    
    public Intent putExtra(String key, Object value) {
        extras.put(key, value);
        return this;
    }
    
    public Object getExtra(String key) {
        return extras.get(key);
    }
    
    public String getStringExtra(String key) {
        Object value = extras.get(key);
        return value != null ? value.toString() : null;
    }
    
    public int getIntExtra(String key, int defaultValue) {
        Object value = extras.get(key);
        return value instanceof Integer ? (Integer) value : defaultValue;
    }
}
