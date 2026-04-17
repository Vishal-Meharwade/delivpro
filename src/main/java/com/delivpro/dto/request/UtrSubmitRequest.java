// dto/request/UtrSubmitRequest.java
package com.delivpro.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class UtrSubmitRequest {

    @NotBlank(message = "UTR number is required")
    @Pattern(regexp = "^[0-9]{12}$", message = "UTR number must be exactly 12 digits")
    private String utrNumber;

    private String screenshotUrl;
}