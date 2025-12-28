package com.jandriod.runtime;

import com.jandriod.runtime.core.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Handler消息机制测试
 */
public class HandlerTest {
    
    private HandlerThread handlerThread;
    private Handler handler;
    
    @BeforeEach
    public void setUp() {
        handlerThread = new HandlerThread("TestThread");
        handlerThread.start();
        handler = new Handler(handlerThread.getLooper());
    }
    
    @AfterEach
    public void tearDown() {
        handlerThread.quit();
    }
    
    @Test
    public void testSendMessage() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger receivedWhat = new AtomicInteger(-1);
        
        Handler testHandler = new Handler(handlerThread.getLooper()) {
            @Override
            public void handleMessage(Message msg) {
                receivedWhat.set(msg.what);
                latch.countDown();
            }
        };
        
        Message msg = Message.obtain();
        msg.what = 100;
        testHandler.sendMessage(msg);
        
        assertTrue(latch.await(1, TimeUnit.SECONDS));
        assertEquals(100, receivedWhat.get());
    }
    
    @Test
    public void testPostRunnable() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger counter = new AtomicInteger(0);
        
        handler.post(() -> {
            counter.incrementAndGet();
            latch.countDown();
        });
        
        assertTrue(latch.await(1, TimeUnit.SECONDS));
        assertEquals(1, counter.get());
    }
    
    @Test
    public void testDelayedMessage() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        long startTime = System.currentTimeMillis();
        AtomicInteger receivedWhat = new AtomicInteger(-1);
        
        Handler testHandler = new Handler(handlerThread.getLooper()) {
            @Override
            public void handleMessage(Message msg) {
                receivedWhat.set(msg.what);
                latch.countDown();
            }
        };
        
        Message msg = Message.obtain();
        msg.what = 200;
        testHandler.sendMessageDelayed(msg, 100);
        
        assertTrue(latch.await(1, TimeUnit.SECONDS));
        long elapsed = System.currentTimeMillis() - startTime;
        assertTrue(elapsed >= 100, "Message should be delayed");
        assertEquals(200, receivedWhat.get());
    }
    
    @Test
    public void testMultipleMessages() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(3);
        AtomicInteger sum = new AtomicInteger(0);
        
        Handler testHandler = new Handler(handlerThread.getLooper()) {
            @Override
            public void handleMessage(Message msg) {
                sum.addAndGet(msg.what);
                latch.countDown();
            }
        };
        
        for (int i = 1; i <= 3; i++) {
            Message msg = Message.obtain();
            msg.what = i;
            testHandler.sendMessage(msg);
        }
        
        assertTrue(latch.await(1, TimeUnit.SECONDS));
        assertEquals(6, sum.get());
    }
    
    @Test
    public void testMessageRecycle() {
        Message msg1 = Message.obtain();
        msg1.what = 100;
        msg1.obj = "test";
        
        msg1.recycle();
        
        Message msg2 = Message.obtain();
        assertEquals(0, msg2.what);
        assertNull(msg2.obj);
    }
}
