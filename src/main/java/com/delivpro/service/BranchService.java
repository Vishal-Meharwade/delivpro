// service/BranchService.java
package com.delivpro.service;

import com.delivpro.dto.request.BranchSetupRequest;
import com.delivpro.dto.request.BranchUpdateRequest;
import com.delivpro.dto.response.BranchResponse;

public interface BranchService {
    BranchResponse setupBranch(Long ownerId, BranchSetupRequest request);
    BranchResponse updateBranch(Long ownerId, BranchUpdateRequest request);
    BranchResponse getBranch(Long ownerId);
}