// service/StaffService.java
package com.delivpro.service;

import com.delivpro.dto.request.AddStaffRequest;
import com.delivpro.dto.response.StaffResponse;
import java.util.List;

public interface StaffService {
    StaffResponse addStaff(Long ownerId, AddStaffRequest request);
    void toggleStaffActive(Long ownerId, Long staffId);
    List<StaffResponse> getStaff(Long ownerId, String role);
}