package com.jandriod.demo;

import com.jandriod.framework.app.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Application层 - 示例广播接收器
 */
public class DemoBroadcastReceiver extends BroadcastReceiver {
    
    private static final Logger logger = LoggerFactory.getLogger(DemoBroadcastReceiver.class);
    
    @Override
    public void onReceive(Context context, Intent intent) {
        logger.info("Broadcast received: {}", intent.getAction());
    }
}
