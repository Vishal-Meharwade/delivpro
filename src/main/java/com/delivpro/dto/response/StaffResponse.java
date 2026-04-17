// dto/response/StaffResponse.java
package com.delivpro.dto.response;

import com.delivpro.enums.UserRole;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @Builder
public class StaffResponse {
    private Long userId;
    private Long staffId;
    private String name;
    private String phone;
    private UserRole role;
    private Boolean isActive;
    private LocalDateTime joinedAt;
}