// dto/request/AddStaffRequest.java
package com.delivpro.dto.request;

import com.delivpro.enums.UserRole;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class AddStaffRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100)
    @Pattern(regexp = "^[a-zA-Z ]+$", message = "Name must contain only letters and spaces")
    private String name;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^[6-9][0-9]{9}$", message = "Enter a valid 10 digit Indian mobile number")
    private String phone;

    @NotNull(message = "Role is required")
    private UserRole role;
}