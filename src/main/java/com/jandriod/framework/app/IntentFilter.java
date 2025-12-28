package com.jandriod.framework.app;

import java.util.ArrayList;
import java.util.List;

/**
 * Framework层 - Intent过滤器
 * 对应AOSP: frameworks/base/core/java/android/content/IntentFilter.java
 */
public class IntentFilter {
    
    private List<String> actions = new ArrayList<>();
    
    public IntentFilter() {
    }
    
    public IntentFilter(String action) {
        addAction(action);
    }
    
    public void addAction(String action) {
        actions.add(action);
    }
    
    public boolean match(Intent intent) {
        return intent.getAction() != null && actions.contains(intent.getAction());
    }
    
    public List<String> getActions() {
        return new ArrayList<>(actions);
    }
}
