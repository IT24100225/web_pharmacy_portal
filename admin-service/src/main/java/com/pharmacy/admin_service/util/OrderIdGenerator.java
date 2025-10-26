package com.pharmacy.admin_service.util;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class OrderIdGenerator {
    
    private static final SecureRandom random = new SecureRandom();
    private static final String ORDER_PREFIX = "ORD";
    private static final String TRACKING_PREFIX = "TRK";
    
    /**
     * Generate a unique order ID with format: ORD-YYYYMMDD-HHMMSS-XXX
     * Where XXX is a 3-digit random number
     */
    public static String generateOrderId() {
        LocalDateTime now = LocalDateTime.now();
        String timestamp = now.format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        int randomNum = random.nextInt(1000); // 0-999
        return String.format("%s-%s-%03d", ORDER_PREFIX, timestamp, randomNum);
    }
    
    /**
     * Generate a 10-digit tracking number
     */
    public static String generateTrackingNumber() {
        // Generate a 10-digit number
        long trackingNumber = 1000000000L + random.nextLong() % 9000000000L;
        return String.valueOf(trackingNumber);
    }
    
    /**
     * Generate a tracking number with prefix: TRK-XXXXXXXXXX
     */
    public static String generateTrackingNumberWithPrefix() {
        return TRACKING_PREFIX + "-" + generateTrackingNumber();
    }
}
