package com.jandriod.linux.binder;

/**
 * Linux内核层 - Binder死亡通知接口
 * 对应AOSP: frameworks/native/include/binder/IBinder.h
 */
public interface DeathRecipient {
    void binderDied();
}
