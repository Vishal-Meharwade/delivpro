// service/impl/AuthServiceImpl.java
package com.delivpro.service.impl;

import com.delivpro.dto.request.CompleteProfileRequest;
import com.delivpro.dto.request.FirebaseAuthRequest;
import com.delivpro.dto.response.AuthResponse;
import com.delivpro.enums.UserRole;
import com.delivpro.exception.BusinessException;
import com.delivpro.model.User;
import com.delivpro.repository.BranchRepository;
import com.delivpro.repository.UserRepository;
import com.delivpro.service.AuthService;
import com.delivpro.util.JwtUtil;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public AuthResponse verifyFirebaseAndLogin(FirebaseAuthRequest request) {
        try {
            FirebaseToken firebaseToken = FirebaseAuth.getInstance()
                    .verifyIdToken(request.getFirebaseToken());

            String firebaseUid = firebaseToken.getUid();
            String phone = firebaseToken.getClaims()
                    .getOrDefault("phone_number", "").toString()
                    .replace("+91", "");

            User user = userRepository.findByFirebaseUid(firebaseUid)
                    .orElseGet(() -> userRepository.findByPhone(phone)
                            .orElseGet(() -> createNewCustomer(firebaseUid, phone)));

            if (!user.getFirebaseUid().equals(firebaseUid)) {
                user.setFirebaseUid(firebaseUid);
                userRepository.save(user);
            }

            boolean profileComplete = user.getName() != null && !user.getName().isBlank();
            boolean onboardingComplete = false;

            if (user.getRole() == UserRole.OWNER) {
                onboardingComplete = branchRepository
                        .findByOwnerIdAndIsOpenTrue(user.getId())
                        .map(b -> b.getOnboardingComplete())
                        .orElse(false);
            }

            String token = jwtUtil.generateToken(
                    user.getId(), user.getPhone(), user.getRole().name());

            return AuthResponse.builder()
                    .userId(user.getId())
                    .name(user.getName())
                    .phone(user.getPhone())
                    .role(user.getRole())
                    .token(token)
                    .profileComplete(profileComplete)
                    .onboardingComplete(onboardingComplete)
                    .build();

        } catch (Exception e) {
            throw new BusinessException("Invalid or expired Firebase token");
        }
    }

    @Override
    @Transactional
    public AuthResponse completeProfile(Long userId, CompleteProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("User not found"));

        user.setName(request.getName());
        userRepository.save(user);

        String token = jwtUtil.generateToken(
                user.getId(), user.getPhone(), user.getRole().name());

        return AuthResponse.builder()
                .userId(user.getId())
                .name(user.getName())
                .phone(user.getPhone())
                .role(user.getRole())
                .token(token)
                .profileComplete(true)
                .onboardingComplete(false)
                .build();
    }

    private User createNewCustomer(String firebaseUid, String phone) {
        User user = User.builder()
                .firebaseUid(firebaseUid)
                .phone(phone)
                .role(UserRole.CUSTOMER)
                .isActive(true)
                .build();
        return userRepository.save(user);
    }
}