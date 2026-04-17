// dto/response/AuthResponse.java
package com.delivpro.dto.response;

import com.delivpro.enums.UserRole;
import lombok.*;

@Getter @Setter @Builder
public class AuthResponse {
    private Long userId;
    private String name;
    private String phone;
    private UserRole role;
    private String token;
    private boolean profileComplete;
    private boolean onboardingComplete;
}