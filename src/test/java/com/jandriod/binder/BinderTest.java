package com.jandriod.binder;

import com.jandriod.linux.binder.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Binder IPC机制测试
 */
public class BinderTest {
    
    @Test
    public void testBinderTransact() throws RemoteException {
        TestBinder binder = new TestBinder();
        
        Parcel data = new Parcel();
        data.writeInt(42);
        data.writeString("test");
        
        Parcel reply = new Parcel();
        
        boolean result = binder.transact(1, data, reply, 0);
        
        assertTrue(result);
        assertEquals(1, binder.getLastCode());
    }
    
    @Test
    public void testBinderProxy() throws RemoteException {
        TestBinder remoteBinder = new TestBinder();
        BinderProxy proxy = new BinderProxy(remoteBinder, "test.interface");
        
        Parcel data = new Parcel();
        data.writeInt(100);
        
        Parcel reply = new Parcel();
        
        boolean result = proxy.transact(2, data, reply, 0);
        
        assertTrue(result);
        assertEquals(2, remoteBinder.getLastCode());
    }
    
    @Test
    public void testServiceManager() {
        TestBinder testService = new TestBinder();
        
        ServiceManager.addService("test_service", testService);
        
        IBinder retrieved = ServiceManager.getService("test_service");
        assertNotNull(retrieved);
        assertEquals(testService, retrieved);
        
        assertTrue(ServiceManager.checkService("test_service"));
        assertFalse(ServiceManager.checkService("non_existent"));
    }
    
    @Test
    public void testParcelWriteRead() {
        Parcel parcel = new Parcel();
        
        parcel.writeInt(123);
        parcel.writeLong(456L);
        parcel.writeString("hello");
        parcel.writeBoolean(true);
        
        byte[] data = parcel.marshall();
        
        Parcel readParcel = new Parcel();
        readParcel.unmarshall(data);
        
        assertEquals(123, readParcel.readInt());
        assertEquals(456L, readParcel.readLong());
        assertEquals("hello", readParcel.readString());
        assertTrue(readParcel.readBoolean());
    }
    
    @Test
    public void testBinderDeathRecipient() {
        TestBinder binder = new TestBinder();
        boolean[] died = {false};
        
        DeathRecipient recipient = () -> died[0] = true;
        
        binder.linkToDeath(recipient);
        binder.notifyDeath();
        
        assertTrue(died[0]);
    }
    
    @Test
    public void testBinderAlive() {
        TestBinder binder = new TestBinder();
        assertTrue(binder.isBinderAlive());
    }
    
    // 测试用Binder实现
    private static class TestBinder extends Binder {
        private int lastCode = -1;
        
        public TestBinder() {
            super("test.descriptor");
        }
        
        @Override
        protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) {
            lastCode = code;
            return true;
        }
        
        public int getLastCode() {
            return lastCode;
        }
    }
}
