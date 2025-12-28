package com.jandriod.advanced;

import com.jandriod.framework.app.*;
import com.jandriod.framework.server.ActivityManagerService;
import com.jandriod.linux.binder.*;
import com.jandriod.runtime.core.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 高级特性测试
 */
public class AdvancedFeaturesTest {
    
    // ================ Binder线程池测试 ================
    
    @Test
    public void testBinderThreadPool() throws Exception {
        BinderThreadPool pool = new BinderThreadPool("TestProcess");
        
        AtomicInteger counter = new AtomicInteger(0);
        
        // 提交多个事务
        for (int i = 0; i < 10; i++) {
            pool.submitTransaction(() -> {
                try {
                    counter.incrementAndGet();
                    Thread.sleep(10);
                    return true;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            });
        }
        
        Thread.sleep(200);
        assertEquals(10, counter.get());
        
        BinderThreadPool.PoolStatus status = pool.getStatus();
        assertTrue(status.completedTasks >= 10);
        
        pool.shutdown();
    }
    
    @Test
    public void testBinderThreadPoolTimeout() throws Exception {
        BinderThreadPool pool = new BinderThreadPool("TestProcess");
        
        assertThrows(TimeoutException.class, () -> {
            pool.executeTransaction(() -> {
                try {
                    Thread.sleep(2000); // 模拟长时间任务
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return true;
            }, 100); // 100ms超时
        });
        
        pool.shutdown();
    }
    
    // ================ Handler消息屏障测试 ================
    
    @Test
    public void testMessageBarrier() throws InterruptedException {
        HandlerThread thread = new HandlerThread("TestThread");
        thread.start();
        
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger processedWhat = new AtomicInteger(-1);
        
        Handler handler = new Handler(thread.getLooper()) {
            @Override
            public void handleMessage(Message msg) {
                processedWhat.set(msg.what);
                latch.countDown();
            }
        };
        
        MessageQueue queue = thread.getLooper().getQueue();
        
        // 投递同步消息
        Message syncMsg = Message.obtain();
        syncMsg.what = 100;
        handler.sendMessage(syncMsg);
        
        // 设置消息屏障
        int barrier = queue.postSyncBarrier();
        
        // 投递异步消息（优先处理）
        Message asyncMsg = Message.obtain();
        asyncMsg.what = 200;
        asyncMsg.setAsynchronous(true);
        handler.sendMessageDelayed(asyncMsg, 10);
        
        assertTrue(latch.await(1, TimeUnit.SECONDS));
        assertEquals(200, processedWhat.get()); // 异步消息优先处理
        
        queue.removeSyncBarrier(barrier);
        thread.quit();
    }
    
    // ================ IdleHandler测试 ================
    
    @Test
    public void testIdleHandler() throws InterruptedException {
        HandlerThread thread = new HandlerThread("TestThread");
        thread.start();
        
        MessageQueue queue = thread.getLooper().getQueue();
        
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger idleCount = new AtomicInteger(0);
        
        queue.addIdleHandler(() -> {
            idleCount.incrementAndGet();
            latch.countDown();
            return false; // 执行一次后移除
        });
        
        // 队列空闲时会执行IdleHandler
        assertTrue(latch.await(1, TimeUnit.SECONDS));
        assertTrue(idleCount.get() > 0);
        
        thread.quit();
    }
    
    // ================ Activity启动模式测试 ================
    
    @Test
    public void testActivityLaunchModeSingleTop() {
        ActivityManagerService ams = new ActivityManagerService();
        
        TestActivity activity1 = new TestActivity();
        activity1.setLaunchMode(Activity.LaunchMode.SINGLE_TOP);
        
        // 首次启动
        Intent intent1 = new Intent(null, TestActivity.class);
        ams.startActivity(intent1);
        
        Activity current = ams.getCurrentActivity();
        assertNotNull(current);
        assertEquals(Activity.ActivityState.RESUMED, current.getState());
        
        // 再次启动（栈顶复用）
        Intent intent2 = new Intent(null, TestActivity.class);
        ams.startActivity(intent2);
        
        // 应该是同一个实例
        assertEquals(current, ams.getCurrentActivity());
    }
    
    @Test
    public void testActivityLaunchModeSingleTask() {
        ActivityManagerService ams = new ActivityManagerService();
        
        TestActivity activity = new TestActivity();
        activity.setLaunchMode(Activity.LaunchMode.SINGLE_TASK);
        
        Intent intent = new Intent(null, TestActivity.class);
        ams.startActivity(intent);
        
        Activity first = ams.getCurrentActivity();
        assertNotNull(first);
        
        // 启动其他Activity
        TestActivity2 activity2 = new TestActivity2();
        Intent intent2 = new Intent(null, TestActivity2.class);
        ams.startActivity(intent2);
        
        // 再次启动TestActivity（栈内复用）
        ams.startActivity(intent);
        
        // 应该是同一个实例
        assertEquals(first, ams.getCurrentActivity());
    }
    
    // ================ Parcel对象池测试 ================
    
    @Test
    public void testParcelObjectPool() {
        int initialPoolSize = Parcel.getPoolSize();
        
        // 创建并回收多个Parcel
        for (int i = 0; i < 10; i++) {
            Parcel p = Parcel.obtain();
            p.writeInt(i);
            p.recycle();
        }
        
        int finalPoolSize = Parcel.getPoolSize();
        assertTrue(finalPoolSize > initialPoolSize);
        assertTrue(finalPoolSize <= 50); // 不超过最大池大小
        
        // 从池中获取
        Parcel reused = Parcel.obtain();
        assertNotNull(reused);
        reused.recycle();
    }
    
    // ================ Binder事务超时测试 ================
    
    @Test
    public void testBinderTransactionTimeout() {
        TestBinder binder = new TestBinder();
        binder.setTransactionTimeout(100); // 100ms超时
        
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        
        assertThrows(RemoteException.class, () -> {
            binder.transact(999, data, reply, 0); // 模拟超时
        });
        
        data.recycle();
        reply.recycle();
    }
    
    // ================ ActivityStack管理测试 ================
    
    @Test
    public void testActivityStackManagement() {
        ActivityManagerService ams = new ActivityManagerService();
        
        // 启动多个Activity
        for (int i = 0; i < 3; i++) {
            Intent intent = new Intent(null, TestActivity.class);
            ams.startActivity(intent);
        }
        
        var stacks = ams.getActivityStacks();
        assertFalse(stacks.isEmpty());
        
        ActivityManagerService.ActivityStack stack = stacks.get(0);
        assertEquals(3, stack.size());
    }
    
    // ================ 测试辅助类 ================
    
    private static class TestActivity extends Activity {
        @Override
        public String getPackageName() {
            return "com.test";
        }
        
        @Override
        public Object getSystemService(String name) {
            return null;
        }
        
        @Override
        public void startActivity(Intent intent) {}
        
        @Override
        public void startService(Intent intent) {}
        
        @Override
        public void sendBroadcast(Intent intent) {}
        
        @Override
        public void registerReceiver(BroadcastReceiver receiver, IntentFilter filter) {}
    }
    
    private static class TestActivity2 extends Activity {
        @Override
        public String getPackageName() {
            return "com.test";
        }
        
        @Override
        public Object getSystemService(String name) {
            return null;
        }
        
        @Override
        public void startActivity(Intent intent) {}
        
        @Override
        public void startService(Intent intent) {}
        
        @Override
        public void sendBroadcast(Intent intent) {}
        
        @Override
        public void registerReceiver(BroadcastReceiver receiver, IntentFilter filter) {}
    }
    
    private static class TestBinder extends Binder {
        public TestBinder() {
            super("test.binder");
        }
        
        @Override
        protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) 
                throws RemoteException {
            if (code == 999) {
                // 模拟超时
                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            return true;
        }
    }
}
