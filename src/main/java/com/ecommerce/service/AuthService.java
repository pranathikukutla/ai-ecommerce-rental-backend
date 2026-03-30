package com.ecommerce.service;

import com.ecommerce.dto.AuthDto;
import com.ecommerce.model.User;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final LoyaltyService loyaltyService;

    public AuthDto.AuthResponse register(AuthDto.RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new RuntimeException("Email already registered.");
        }

        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail().toLowerCase());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setReferralCode(generateReferralCode());

        // Handle referral
        if (req.getReferralCode() != null && !req.getReferralCode().isBlank()) {
            userRepository.findByReferralCode(req.getReferralCode().toUpperCase()).ifPresent(referrer -> {
                user.setReferredBy(referrer.getId());
                referrer.setReferralCount(referrer.getReferralCount() + 1);
                userRepository.save(referrer);
            });
        }

        User saved = userRepository.save(user);

        // Award referral points if applicable
        if (saved.getReferredBy() != null) {
            loyaltyService.awardReferralPoints(saved.getReferredBy(), saved.getId());
        }

        String token = jwtUtil.generateToken(saved.getId());
        return buildAuthResponse(token, saved);
    }

    public AuthDto.AuthResponse login(AuthDto.LoginRequest req) {
        User user = userRepository.findByEmail(req.getEmail().toLowerCase())
                .orElseThrow(() -> new RuntimeException("Invalid email or password."));

        if (!user.isActive()) throw new RuntimeException("Account deactivated. Contact support.");
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password.");
        }

        user.checkPremiumStatus();
        user.setLastLogin(java.time.LocalDateTime.now());
        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getId());
        return buildAuthResponse(token, user);
    }

    public User getMe(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found."));
    }

    public User updateProfile(String userId, AuthDto.UpdateProfileRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found."));
        if (req.getName() != null) user.setName(req.getName());
        if (req.getPhone() != null) user.setPhone(req.getPhone());
        if (req.getAvatar() != null) user.setAvatar(req.getAvatar());
        return userRepository.save(user);
    }

    public void changePassword(String userId, AuthDto.ChangePasswordRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found."));
        if (!passwordEncoder.matches(req.getCurrentPassword(), user.getPassword())) {
            throw new RuntimeException("Current password is incorrect.");
        }
        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(user);
    }

    public Map<String, String> verifyReferral(String code) {
        User referrer = userRepository.findByReferralCode(code.toUpperCase())
                .orElseThrow(() -> new RuntimeException("Invalid referral code."));
        return Map.of("referrerName", referrer.getName(), "code", referrer.getReferralCode());
    }

    private AuthDto.AuthResponse buildAuthResponse(String token, User user) {
        AuthDto.AuthResponse.UserInfo info = new AuthDto.AuthResponse.UserInfo();
        info.setId(user.getId());
        info.setName(user.getName());
        info.setEmail(user.getEmail());
        info.setRole(user.getRole());
        info.setLoyaltyTier(user.getLoyaltyTier());
        info.setLoyaltyPoints(user.getLoyaltyPoints());
        info.setPremium(user.isPremium());
        info.setPremiumBadge(user.isPremiumBadge());
        info.setReferralCode(user.getReferralCode());

        AuthDto.AuthResponse res = new AuthDto.AuthResponse();
        res.setToken(token);
        res.setUser(info);
        return res;
    }

    private String generateReferralCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder("REF");
        Random rand = new Random();
        for (int i = 0; i < 6; i++) sb.append(chars.charAt(rand.nextInt(chars.length())));
        return sb.toString();
    }
}
