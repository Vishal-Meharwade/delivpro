// dto/response/AddressResponse.java
package com.delivpro.dto.response;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @Builder
public class AddressResponse {
    private Long id;
    private String label;
    private String addressLine;
    private String landmark;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Boolean isDefault;
}