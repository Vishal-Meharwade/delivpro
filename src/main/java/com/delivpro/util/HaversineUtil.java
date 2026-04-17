// util/HaversineUtil.java
package com.delivpro.util;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class HaversineUtil {

    private static final double EARTH_RADIUS_KM = 6371.0;

    public double calculateDistance(BigDecimal lat1, BigDecimal lon1,
                                    BigDecimal lat2, BigDecimal lon2) {
        double dLat = Math.toRadians(lat2.doubleValue() - lat1.doubleValue());
        double dLon = Math.toRadians(lon2.doubleValue() - lon1.doubleValue());

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1.doubleValue()))
                * Math.cos(Math.toRadians(lat2.doubleValue()))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }

    public boolean isWithinRadius(BigDecimal shopLat, BigDecimal shopLon,
                                  BigDecimal customerLat, BigDecimal customerLon,
                                  BigDecimal radiusKm) {
        double distance = calculateDistance(shopLat, shopLon, customerLat, customerLon);
        return distance <= radiusKm.doubleValue();
    }
}