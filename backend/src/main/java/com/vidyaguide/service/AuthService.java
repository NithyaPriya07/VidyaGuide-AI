package com.vidyaguide.service;

import com.vidyaguide.dto.auth.*;
import com.vidyaguide.entity.User;
import com.vidyaguide.entity.UserProfile;
import com.vidyaguide.exception.ApiException;
import com.vidyaguide.repository.UserProfileRepository;
import com.vidyaguide.repository.UserRepository;
import com.vidyaguide.security.JwtTokenProvider;
import com.vidyaguide.security.UserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final ProgressLogService progressLogService;

    public AuthService(UserRepository userRepository,
                       UserProfileRepository userProfileRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider jwtTokenProvider,
                       ProgressLogService progressLogService) {
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.progressLogService = progressLogService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole("ROLE_USER");
        user.setActive(true);
        user = userRepository.save(user);

        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setFullName(user.getFullName());
        profile.setEmail(user.getEmail());
        if (request.getTargetJobRole() != null && !request.getTargetJobRole().isBlank()) {
            profile.setTargetJobRole(request.getTargetJobRole().trim());
        }
        if (request.getExperienceLevel() != null && !request.getExperienceLevel().isBlank()) {
            profile.setExperienceLevel(request.getExperienceLevel().trim().toUpperCase());
        }
        profile.setProfileCompletion(15);
        userProfileRepository.save(profile);

        progressLogService.log(user, "PROFILE_UPDATED", "Account Created",
                "Joined VidyaGuide AI and initialized professional profile.", 15);

        UserPrincipal principal = new UserPrincipal(user);
        String token = jwtTokenProvider.generateToken(principal);
        return new AuthResponse(token, toUserDto(user, profile));
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
            );
        } catch (BadCredentialsException ex) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }

        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password."));
        UserProfile profile = userProfileRepository.findByUserId(user.getId()).orElse(null);

        UserPrincipal principal = new UserPrincipal(user);
        String token = jwtTokenProvider.generateToken(principal);
        return new AuthResponse(token, toUserDto(user, profile));
    }

    public UserDto getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
        UserProfile profile = userProfileRepository.findByUserId(userId).orElse(null);
        return toUserDto(user, profile);
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Current password is incorrect.");
        }
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        progressLogService.log(user, "ACCOUNT_SECURITY", "Password Updated",
                "Account password changed successfully.", null);
    }

    private UserDto toUserDto(User user, UserProfile profile) {
        Integer completion = profile != null ? profile.getProfileCompletion() : 0;
        String targetRole = profile != null ? profile.getTargetJobRole() : null;
        return new UserDto(user.getId(), user.getFullName(), user.getEmail(), user.getRole(), completion, targetRole);
    }
}
