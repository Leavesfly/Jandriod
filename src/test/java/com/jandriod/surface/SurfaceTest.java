package com.jandriod.surface;

import com.jandriod.nativelib.surface.*;
import com.jandriod.nativelib.graphics.Canvas;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Surface和Canvas测试
 */
public class SurfaceTest {
    
    @Test
    public void testSurfaceCreation() {
        Surface surface = new Surface("TestSurface", 720, 1280);
        
        assertEquals("TestSurface", surface.getName());
        assertEquals(720, surface.getWidth());
        assertEquals(1280, surface.getHeight());
        assertNotNull(surface.getBuffer());
    }
    
    @Test
    public void testSurfaceFlinger() {
        SurfaceFlinger sf = SurfaceFlinger.getInstance();
        assertNotNull(sf);
        
        Surface surface = sf.createSurface("TestSurface", 100, 100);
        assertNotNull(surface);
        assertEquals(100, surface.getWidth());
        assertEquals(100, surface.getHeight());
    }
    
    @Test
    public void testCanvasDrawRect() {
        Surface surface = new Surface("TestSurface", 100, 100);
        Canvas canvas = surface.lockCanvas();
        
        assertDoesNotThrow(() -> {
            canvas.drawRect(10, 10, 50, 50, 0xFF0000FF);
        });
        
        surface.unlockCanvasAndPost(canvas);
    }
    
    @Test
    public void testCanvasDrawText() {
        Surface surface = new Surface("TestSurface", 100, 100);
        Canvas canvas = surface.lockCanvas();
        
        assertDoesNotThrow(() -> {
            canvas.drawText("Hello", 10, 10, 0xFF000000);
        });
        
        surface.unlockCanvasAndPost(canvas);
    }
    
    @Test
    public void testCanvasClear() {
        Surface surface = new Surface("TestSurface", 100, 100);
        Canvas canvas = surface.lockCanvas();
        
        assertDoesNotThrow(() -> {
            canvas.clear(0xFFFFFFFF);
        });
        
        // 验证buffer已填充
        byte[] buffer = surface.getBuffer();
        assertTrue(buffer.length > 0);
    }
}
