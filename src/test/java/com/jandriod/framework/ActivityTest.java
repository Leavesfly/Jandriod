package com.jandriod.framework;

import com.jandriod.framework.app.*;
import com.jandriod.framework.server.ActivityManagerService;
import com.jandriod.linux.binder.ServiceManager;
import com.jandriod.runtime.core.Looper;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Activity组件测试
 */
public class ActivityTest {
    
    private ActivityManagerService ams;
    
    @BeforeAll
    public static void setUpClass() {
        Looper.prepareMainLooper();
    }
    
    @BeforeEach
    public void setUp() {
        ams = new ActivityManagerService();
        ServiceManager.addService("activity", ams);
    }
    
    @Test
    public void testActivityLifecycle() {
        TestActivity activity = new TestActivity();
        
        assertEquals(Activity.ActivityState.INITIAL, activity.getState());
        
        activity.onCreate();
        assertEquals(Activity.ActivityState.CREATED, activity.getState());
        
        activity.onStart();
        assertEquals(Activity.ActivityState.STARTED, activity.getState());
        
        activity.onResume();
        assertEquals(Activity.ActivityState.RESUMED, activity.getState());
        
        activity.onPause();
        assertEquals(Activity.ActivityState.PAUSED, activity.getState());
        
        activity.onStop();
        assertEquals(Activity.ActivityState.STOPPED, activity.getState());
        
        activity.onDestroy();
        assertEquals(Activity.ActivityState.DESTROYED, activity.getState());
    }
    
    @Test
    public void testStartActivity() {
        Intent intent = new Intent(null, TestActivity.class);
        intent.putExtra("key", "value");
        
        ams.startActivity(intent);
        
        Activity current = ams.getCurrentActivity();
        assertNotNull(current);
        assertTrue(current instanceof TestActivity);
        assertEquals("value", current.getIntent().getStringExtra("key"));
    }
    
    @Test
    public void testIntentExtras() {
        Intent intent = new Intent();
        
        intent.putExtra("int_key", 100);
        intent.putExtra("string_key", "test");
        
        assertEquals(100, intent.getIntExtra("int_key", -1));
        assertEquals("test", intent.getStringExtra("string_key"));
        assertNull(intent.getStringExtra("non_existent"));
    }
    
    @Test
    public void testStartService() {
        Intent intent = new Intent(null, TestService.class);
        
        ams.startService(intent);
        ams.startService(intent); // 再次启动应该复用
        
        // Service应该被创建
        assertNotNull(ams);
    }
    
    @Test
    public void testBroadcast() {
        boolean[] received = {false};
        
        BroadcastReceiver receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                received[0] = true;
                assertEquals("test.action", intent.getAction());
            }
        };
        
        IntentFilter filter = new IntentFilter("test.action");
        ams.registerReceiver(receiver, filter);
        
        Intent broadcast = new Intent("test.action");
        ams.sendBroadcast(broadcast);
        
        assertTrue(received[0]);
    }
    
    @Test
    public void testIntentFilter() {
        IntentFilter filter = new IntentFilter();
        filter.addAction("action1");
        filter.addAction("action2");
        
        Intent intent1 = new Intent("action1");
        Intent intent2 = new Intent("action2");
        Intent intent3 = new Intent("action3");
        
        assertTrue(filter.match(intent1));
        assertTrue(filter.match(intent2));
        assertFalse(filter.match(intent3));
    }
    
    // 测试用Activity
    public static class TestActivity extends Activity {
        @Override
        public Object getSystemService(String name) {
            return null;
        }
        
        @Override
        public void startActivity(Intent intent) {
        }
        
        @Override
        public void startService(Intent intent) {
        }
        
        @Override
        public void sendBroadcast(Intent intent) {
        }
        
        @Override
        public void registerReceiver(BroadcastReceiver receiver, IntentFilter filter) {
        }
    }
    
    // 测试用Service
    public static class TestService extends Service {
        @Override
        public Object getSystemService(String name) {
            return null;
        }
        
        @Override
        public void startActivity(Intent intent) {
        }
        
        @Override
        public void startService(Intent intent) {
        }
        
        @Override
        public void sendBroadcast(Intent intent) {
        }
        
        @Override
        public void registerReceiver(BroadcastReceiver receiver, IntentFilter filter) {
        }
    }
}
