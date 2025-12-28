package com.jandriod.framework.server;

import com.jandriod.framework.app.*;
import com.jandriod.linux.binder.Binder;
import com.jandriod.linux.binder.RemoteException;
import com.jandriod.linux.binder.Parcel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * Framework层 - ActivityManagerService
 * 对应AOSP: frameworks/base/services/core/java/com/android/server/am/ActivityManagerService.java
 * 
 * 管理四大组件生命周期
 */
public class ActivityManagerService extends Binder {
    
    private static final Logger logger = LoggerFactory.getLogger(ActivityManagerService.class);
    
    private static final String DESCRIPTOR = "android.app.IActivityManager";
    
    // 任务栈管理
    private final List<ActivityStack> activityStacks = new ArrayList<>();
    private ActivityStack currentStack;
    
    private final Map<String, Service> runningServices = new HashMap<>();
    private final List<ReceiverRecord> registeredReceivers = new CopyOnWriteArrayList<>();
    
    public ActivityManagerService() {
        super(DESCRIPTOR);
        // 创建默认任务栈
        currentStack = new ActivityStack("TaskStack_0");
        activityStacks.add(currentStack);
        logger.info("ActivityManagerService created");
    }
    
    /**
     * 启动Activity
     */
    public void startActivity(Intent intent) {
        Class<?> targetClass = intent.getTargetClass();
        if (targetClass == null) {
            logger.error("Intent target class is null");
            return;
        }
        
        try {
            Activity activity = (Activity) targetClass.getDeclaredConstructor().newInstance();
            activity.setIntent(intent);
            
            // 根据启动模式处理
            Activity.LaunchMode launchMode = activity.getLaunchMode();
            
            switch (launchMode) {
                case STANDARD:
                    startStandardActivity(activity);
                    break;
                case SINGLE_TOP:
                    startSingleTopActivity(activity);
                    break;
                case SINGLE_TASK:
                    startSingleTaskActivity(activity);
                    break;
                case SINGLE_INSTANCE:
                    startSingleInstanceActivity(activity);
                    break;
            }
            
            logger.info("Activity started: {} with mode: {}", 
                targetClass.getSimpleName(), launchMode);
        } catch (Exception e) {
            logger.error("Failed to start activity", e);
        }
    }
    
    /**
     * 标准模式启动
     */
    private void startStandardActivity(Activity activity) {
        activity.onCreate();
        activity.onStart();
        activity.onResume();
        currentStack.push(activity);
    }
    
    /**
     * 栈顶复用模式启动
     */
    private void startSingleTopActivity(Activity activity) {
        Activity top = currentStack.peek();
        if (top != null && top.getClass().equals(activity.getClass())) {
            // 复用栈顶Activity
            top.onNewIntent(activity.getIntent());
        } else {
            startStandardActivity(activity);
        }
    }
    
    /**
     * 栈内复用模式启动
     */
    private void startSingleTaskActivity(Activity activity) {
        Activity existing = currentStack.findActivity(activity.getClass());
        if (existing != null) {
            // 复用已存在的Activity，清除其上的所有Activity
            currentStack.popAbove(existing);
            existing.onNewIntent(activity.getIntent());
            existing.onResume();
        } else {
            startStandardActivity(activity);
        }
    }
    
    /**
     * 单例模式启动
     */
    private void startSingleInstanceActivity(Activity activity) {
        // 查找是否已存在独立任务栈
        ActivityStack instanceStack = findStackForSingleInstance(activity.getClass());
        if (instanceStack != null) {
            Activity existing = instanceStack.peek();
            existing.onNewIntent(activity.getIntent());
        } else {
            // 创建新的任务栈
            ActivityStack newStack = new ActivityStack("TaskStack_" + activityStacks.size());
            newStack.setSingleInstance(true);
            activityStacks.add(newStack);
            
            activity.onCreate();
            activity.onStart();
            activity.onResume();
            newStack.push(activity);
            currentStack = newStack;
        }
    }
    
    /**
     * 启动Service
     */
    public void startService(Intent intent) {
        Class<?> targetClass = intent.getTargetClass();
        if (targetClass == null) {
            logger.error("Intent target class is null");
            return;
        }
        
        try {
            String serviceName = targetClass.getName();
            Service service = runningServices.get(serviceName);
            
            if (service == null) {
                service = (Service) targetClass.getDeclaredConstructor().newInstance();
                service.onCreate();
                runningServices.put(serviceName, service);
                logger.info("Service created: {}", targetClass.getSimpleName());
            }
            
            service.onStartCommand(intent, 0, 0);
            logger.info("Service started: {}", targetClass.getSimpleName());
        } catch (Exception e) {
            logger.error("Failed to start service", e);
        }
    }
    
    /**
     * 发送广播
     */
    public void sendBroadcast(Intent intent) {
        logger.info("Broadcasting: {}", intent.getAction());
        
        for (ReceiverRecord record : registeredReceivers) {
            if (record.filter.match(intent)) {
                try {
                    record.receiver.onReceive(record.context, intent);
                } catch (Exception e) {
                    logger.error("Error delivering broadcast", e);
                }
            }
        }
    }
    
    /**
     * 注册广播接收器
     */
    public void registerReceiver(BroadcastReceiver receiver, IntentFilter filter) {
        registeredReceivers.add(new ReceiverRecord(null, receiver, filter));
        logger.info("Receiver registered for actions: {}", filter.getActions());
    }
    
    /**
     * 获取当前Activity
     */
    public Activity getCurrentActivity() {
        return currentStack.peek();
    }
    
    /**
     * 查找单例模式的任务栈
     */
    private ActivityStack findStackForSingleInstance(Class<?> activityClass) {
        for (ActivityStack stack : activityStacks) {
            if (stack.isSingleInstance() && !stack.isEmpty()) {
                Activity top = stack.peek();
                if (top.getClass().equals(activityClass)) {
                    return stack;
                }
            }
        }
        return null;
    }
    
    /**
     * 获取所有任务栈
     */
    public List<ActivityStack> getActivityStacks() {
        return new ArrayList<>(activityStacks);
    }
    
    @Override
    protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
        // 简化实现：处理Binder调用
        return super.onTransact(code, data, reply, flags);
    }
    
    /**
     * 广播接收器记录
     */
    private static class ReceiverRecord {
        Context context;
        BroadcastReceiver receiver;
        IntentFilter filter;
        
        ReceiverRecord(Context context, BroadcastReceiver receiver, IntentFilter filter) {
            this.context = context;
            this.receiver = receiver;
            this.filter = filter;
        }
    }
    
    /**
     * Activity任务栈
     */
    public static class ActivityStack {
        private final String name;
        private final Stack<Activity> activities = new Stack<>();
        private boolean singleInstance = false;
        
        public ActivityStack(String name) {
            this.name = name;
        }
        
        public void push(Activity activity) {
            activities.push(activity);
        }
        
        public Activity pop() {
            return activities.isEmpty() ? null : activities.pop();
        }
        
        public Activity peek() {
            return activities.isEmpty() ? null : activities.peek();
        }
        
        public boolean isEmpty() {
            return activities.isEmpty();
        }
        
        public int size() {
            return activities.size();
        }
        
        public String getName() {
            return name;
        }
        
        public boolean isSingleInstance() {
            return singleInstance;
        }
        
        public void setSingleInstance(boolean singleInstance) {
            this.singleInstance = singleInstance;
        }
        
        /**
         * 查找指定类型的Activity
         */
        public Activity findActivity(Class<?> activityClass) {
            for (Activity activity : activities) {
                if (activity.getClass().equals(activityClass)) {
                    return activity;
                }
            }
            return null;
        }
        
        /**
         * 清除指定Activity上面的所有Activity
         */
        public void popAbove(Activity target) {
            List<Activity> toRemove = new ArrayList<>();
            boolean found = false;
            
            for (int i = activities.size() - 1; i >= 0; i--) {
                Activity activity = activities.get(i);
                if (activity == target) {
                    found = true;
                    break;
                }
                toRemove.add(activity);
            }
            
            if (found) {
                for (Activity activity : toRemove) {
                    activities.remove(activity);
                    activity.onPause();
                    activity.onStop();
                    activity.onDestroy();
                }
            }
        }
        
        @Override
        public String toString() {
            return String.format("ActivityStack{name='%s', size=%d, singleInstance=%s}",
                name, activities.size(), singleInstance);
        }
    }
}