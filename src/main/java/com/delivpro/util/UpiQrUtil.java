// util/UpiQrUtil.java
package com.delivpro.util;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class UpiQrUtil {

    public String generateUpiDeepLink(String upiId, String upiName,
                                      BigDecimal amount, String orderNumber) {
        String encodedName = URLEncoder.encode(upiName, StandardCharsets.UTF_8);
        String encodedNote = URLEncoder.encode("Payment for order " + orderNumber, StandardCharsets.UTF_8);

        return String.format(
                "upi://pay?pa=%s&pn=%s&am=%.2f&cu=INR&tn=%s",
                upiId, encodedName, amount, encodedNote
        );
    }
}