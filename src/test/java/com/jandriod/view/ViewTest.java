package com.jandriod.view;

import com.jandriod.framework.view.View;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * View视图测试
 */
public class ViewTest {
    
    @Test
    public void testViewSize() {
        View view = new View();
        
        view.setWidth(100);
        view.setHeight(200);
        
        assertEquals(100, view.getWidth());
        assertEquals(200, view.getHeight());
    }
    
    @Test
    public void testViewMeasure() {
        View view = new View();
        
        assertDoesNotThrow(() -> {
            view.measure(100, 200);
        });
    }
    
    @Test
    public void testViewLayout() {
        View view = new View();
        
        assertDoesNotThrow(() -> {
            view.layout(0, 0, 100, 100);
        });
    }
    
    @Test
    public void testViewDraw() {
        View view = new View();
        
        assertDoesNotThrow(() -> {
            view.draw();
        });
    }
}
