package com.jandriod.linux.binder;

import java.io.*;
import java.util.*;

/**
 * Linux内核层 - Binder数据包
 * 对应AOSP: frameworks/native/libs/binder/Parcel.cpp
 * 
 * 用于Binder通信的数据序列化/反序列化
 * 实现对象池优化，减少GC压力
 */
public class Parcel {
    
    private ByteArrayOutputStream baos;
    private DataOutputStream dos;
    private ByteArrayInputStream bais;
    private DataInputStream dis;
    
    // 对象池相关
    private static final int MAX_POOL_SIZE = 50;
    private static final Object poolLock = new Object();
    private static Parcel pool;
    private static int poolSize = 0;
    private Parcel next;
    
    private Parcel() {
        baos = new ByteArrayOutputStream();
        dos = new DataOutputStream(baos);
    }
    
    /**
     * 从对象池获取Parcel
     */
    public static Parcel obtain() {
        synchronized (poolLock) {
            if (pool != null) {
                Parcel p = pool;
                pool = p.next;
                p.next = null;
                poolSize--;
                return p;
            }
        }
        return new Parcel();
    }
    
    // ============ 写入方法 ============
    
    public void writeInt(int value) {
        try {
            dos.writeInt(value);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    
    public void writeLong(long value) {
        try {
            dos.writeLong(value);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    
    public void writeString(String value) {
        try {
            if (value == null) {
                dos.writeInt(-1);
            } else {
                byte[] bytes = value.getBytes("UTF-8");
                dos.writeInt(bytes.length);
                dos.write(bytes);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    
    public void writeBoolean(boolean value) {
        try {
            dos.writeBoolean(value);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    
    public void writeStrongBinder(IBinder binder) {
        // 简化实现：写入Binder描述符
        writeString(binder != null ? binder.getInterfaceDescriptor() : null);
    }
    
    // ============ 读取方法 ============
    
    public int readInt() {
        try {
            return dis.readInt();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    
    public long readLong() {
        try {
            return dis.readLong();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    
    public String readString() {
        try {
            int len = dis.readInt();
            if (len < 0) return null;
            byte[] bytes = new byte[len];
            dis.readFully(bytes);
            return new String(bytes, "UTF-8");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    
    public boolean readBoolean() {
        try {
            return dis.readBoolean();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    
    // ============ 内部方法 ============
    
    public byte[] marshall() {
        return baos.toByteArray();
    }
    
    public void unmarshall(byte[] data) {
        bais = new ByteArrayInputStream(data);
        dis = new DataInputStream(bais);
    }
    
    public void recycle() {
        baos.reset();
        if (bais != null) {
            try {
                bais.close();
            } catch (IOException ignored) {}
            bais = null;
            dis = null;
        }
        
        // 回收到对象池
        synchronized (poolLock) {
            if (poolSize < MAX_POOL_SIZE) {
                next = pool;
                pool = this;
                poolSize++;
            }
        }
    }
    
    /**
     * 获取对象池状态
     */
    public static int getPoolSize() {
        synchronized (poolLock) {
            return poolSize;
        }
    }
}