// service/AuthService.java
package com.delivpro.service;

import com.delivpro.dto.request.CompleteProfileRequest;
import com.delivpro.dto.request.FirebaseAuthRequest;
import com.delivpro.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse verifyFirebaseAndLogin(FirebaseAuthRequest request);
    AuthResponse completeProfile(Long userId, CompleteProfileRequest request);
}