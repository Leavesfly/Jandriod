package com.jandriod.linux;

import com.jandriod.linux.process.Process;
import com.jandriod.linux.process.ProcessManager;
import com.jandriod.linux.memory.MemoryManager;
import com.jandriod.linux.driver.AshmemDriver;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Linux内核层组件测试
 */
public class LinuxKernelTest {
    
    // ================ 进程管理测试 ================
    
    @Test
    public void testProcessCreation() {
        Process process = new Process("test_app", 10001, 10001);
        
        assertNotNull(process);
        assertTrue(process.getPid() >= 1000);
        assertEquals("test_app", process.getName());
        assertEquals(10001, process.getUid());
        assertEquals(Process.ProcessState.RUNNING, process.getState());
    }
    
    @Test
    public void testProcessPriority() {
        Process process = new Process("test_app", 10001, 10001);
        
        assertEquals(120, process.getPriority());
        assertEquals(0, process.getNiceness());
        
        process.setNiceness(-10);
        assertEquals(110, process.getPriority());
        
        process.setNiceness(10);
        assertEquals(130, process.getPriority());
    }
    
    @Test
    public void testProcessFork() {
        Process parent = new Process("parent", 10001, 10001);
        Process child = parent.fork();
        
        assertNotNull(child);
        assertNotEquals(parent.getPid(), child.getPid());
        assertEquals(parent.getUid(), child.getUid());
        assertEquals(parent.getPriority(), child.getPriority());
    }
    
    @Test
    public void testProcessManager() {
        ProcessManager pm = ProcessManager.getInstance();
        
        Process p1 = new Process("app1", 10001, 10001);
        Process p2 = new Process("app2", 10002, 10002);
        
        pm.registerProcess(p1);
        pm.registerProcess(p2);
        
        assertEquals(p1, pm.getProcess(p1.getPid()));
        assertTrue(pm.getProcessCount() >= 2);
        
        pm.killProcess(p1.getPid());
        assertNull(pm.getProcess(p1.getPid()));
    }
    
    // ================ 内存管理测试 ================
    
    @Test
    public void testMemoryAllocation() {
        MemoryManager mm = MemoryManager.getInstance();
        
        long initialUsed = mm.getUsedMemory();
        long allocSize = 100 * 1024 * 1024; // 100MB
        
        boolean result = mm.allocate(1234, allocSize);
        assertTrue(result);
        
        assertEquals(initialUsed + allocSize, mm.getUsedMemory());
        
        mm.free(1234, allocSize);
        assertEquals(initialUsed, mm.getUsedMemory());
    }
    
    @Test
    public void testMemoryInfo() {
        MemoryManager mm = MemoryManager.getInstance();
        
        MemoryManager.MemoryInfo info = mm.getMemoryInfo();
        
        assertNotNull(info);
        assertTrue(info.totalMemory > 0);
        assertTrue(info.availableMemory > 0);
        assertTrue(info.availableMemory <= info.totalMemory);
    }
    
    @Test
    public void testMemoryUsage() {
        MemoryManager mm = MemoryManager.getInstance();
        
        double usage = mm.getMemoryUsage();
        assertTrue(usage >= 0 && usage <= 100);
    }
    
    // ================ Ashmem驱动测试 ================
    
    @Test
    public void testAshmemDriverInit() {
        AshmemDriver driver = new AshmemDriver();
        
        assertTrue(driver.init());
        assertEquals("ashmem", driver.getName());
        assertEquals("1.0", driver.getVersion());
        
        driver.cleanup();
    }
    
    @Test
    public void testAshmemRegionCreation() {
        AshmemDriver driver = new AshmemDriver();
        driver.init();
        
        int handle = driver.create("test_region", 1024 * 1024); // 1MB
        assertTrue(handle > 0);
        
        AshmemDriver.AshmemRegion region = driver.getRegion(handle);
        assertNotNull(region);
        assertEquals("test_region", region.getName());
        assertEquals(1024 * 1024, region.getSize());
        assertTrue(region.isPinned());
        
        driver.cleanup();
    }
    
    @Test
    public void testAshmemRegionPinUnpin() {
        AshmemDriver driver = new AshmemDriver();
        driver.init();
        
        int handle = driver.create("test_region", 1024 * 1024);
        AshmemDriver.AshmemRegion region = driver.getRegion(handle);
        
        assertTrue(region.isPinned());
        
        region.unpin();
        assertFalse(region.isPinned());
        
        region.pin();
        assertTrue(region.isPinned());
        
        driver.cleanup();
    }
    
    @Test
    public void testAshmemRegionRelease() {
        AshmemDriver driver = new AshmemDriver();
        driver.init();
        
        int handle = driver.create("test_region", 1024 * 1024);
        assertNotNull(driver.getRegion(handle));
        
        boolean released = driver.release(handle);
        assertTrue(released);
        assertNull(driver.getRegion(handle));
        
        driver.cleanup();
    }
}
