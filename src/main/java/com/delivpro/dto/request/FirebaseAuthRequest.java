// dto/request/FirebaseAuthRequest.java
package com.delivpro.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class FirebaseAuthRequest {

    @NotBlank(message = "Firebase token is required")
    private String firebaseToken;
}