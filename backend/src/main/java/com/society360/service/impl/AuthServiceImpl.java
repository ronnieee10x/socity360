package com.society360.service.impl;

import com.society360.domain.audit.AuditLog;
import com.society360.domain.auth.PasswordResetToken;
import com.society360.domain.auth.RefreshToken;
import com.society360.domain.auth.Role;
import com.society360.domain.auth.UserAccount;
import com.society360.domain.society.Society;
import com.society360.dto.request.*;
import com.society360.dto.response.AuthResponse;
import com.society360.dto.response.UserDto;
import com.society360.exception.BadRequestException;
import com.society360.exception.DuplicateResourceException;
import com.society360.exception.InvalidCredentialsException;
import com.society360.exception.ResourceNotFoundException;
import com.society360.repository.AuditLogRepository;
import com.society360.repository.PasswordResetTokenRepository;
import com.society360.repository.RefreshTokenRepository;
import com.society360.repository.SocietyRepository;
import com.society360.repository.UserAccountRepository;
import com.society360.security.CustomUserPrincipal;
import com.society360.security.JwtTokenProvider;
import com.society360.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserAccountRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final SocietyRepository societyRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final Environment environment;

    public AuthServiceImpl(
            UserAccountRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            SocietyRepository societyRepository,
            AuditLogRepository auditLogRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider tokenProvider,
            Environment environment) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.societyRepository = societyRepository;
        this.auditLogRepository = auditLogRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
        this.environment = environment;
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        UserAccount user = userRepository.findByEmail(request.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        if ("DEACTIVATED".equalsIgnoreCase(user.getStatus()) || "SUSPENDED".equalsIgnoreCase(user.getStatus())) {
            throw new AccessDeniedException(
                    "Account has been " + user.getStatus().toLowerCase() + ". Please contact your administrator.");
        }

        // Check if society is suspended
        String societyName = null;
        String societyCode = null;
        if (user.getSocietyId() != null) {
            Society society = societyRepository.findById(user.getSocietyId()).orElse(null);
            if (society != null) {
                if (!"ACTIVE".equalsIgnoreCase(society.getStatus()) && user.getRole() != Role.PLATFORM_SUPER_ADMIN) {
                    throw new AccessDeniedException(
                            "Access denied: Your residential society has been suspended by the platform administrator.");
                }
                societyName = society.getName();
                societyCode = society.getCode();
            }
        }

        String accessToken = tokenProvider.generateAccessToken(user);
        String refreshTokenStr = tokenProvider.generateRefreshToken(user);

        RefreshToken refreshToken = new RefreshToken(user.getId(), refreshTokenStr,
                Instant.now().plus(7, ChronoUnit.DAYS));
        refreshTokenRepository.save(refreshToken);

        UserDto userDto = new UserDto(user, societyName, societyCode);
        return new AuthResponse(accessToken, refreshTokenStr, userDto);
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        String email = request.getEmail().toLowerCase().trim();
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("An account already exists with this email address");
        }

        if (request.getSocietyId() == null) {
            throw new BadRequestException("Housing society selection is required");
        }

        Society society = societyRepository.findById(request.getSocietyId())
                .orElseThrow(() -> new ResourceNotFoundException("Selected housing society was not found"));
        if (!"ACTIVE".equalsIgnoreCase(society.getStatus())) {
            throw new BadRequestException("Selected society is not currently accepting registrations");
        }
        String societyName = society.getName();
        String societyCode = society.getCode();

        UserAccount user = new UserAccount();
        user.setEmail(email);
        user.setFullName(request.getFullName().trim());
        user.setPhone(request.getPhone().trim());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setSocietyId(request.getSocietyId());
        user.setRole(Role.TENANT); // Default unverified resident role until KYC is approved
        user.setStatus("PENDING_VERIFICATION");

        user = userRepository.save(user);

        String accessToken = tokenProvider.generateAccessToken(user);
        String refreshTokenStr = tokenProvider.generateRefreshToken(user);

        RefreshToken refreshToken = new RefreshToken(user.getId(), refreshTokenStr,
                Instant.now().plus(7, ChronoUnit.DAYS));
        refreshTokenRepository.save(refreshToken);

        UserDto userDto = new UserDto(user, societyName, societyCode);
        return new AuthResponse(accessToken, refreshTokenStr, userDto);
    }

    @Override
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String rawRefreshToken = request.getRefreshToken();
        if (!tokenProvider.validateToken(rawRefreshToken)
                || !"refresh".equals(tokenProvider.getTokenType(rawRefreshToken))) {
            throw new InvalidCredentialsException("Invalid token type: refresh token required");
        }

        RefreshToken refreshToken = refreshTokenRepository.findByToken(rawRefreshToken)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid refresh token"));

        if (refreshToken.isRevoked() || refreshToken.getExpiresAt().isBefore(Instant.now())) {
            throw new InvalidCredentialsException("Refresh token has expired or been revoked");
        }

        UserAccount user = userRepository.findById(refreshToken.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new AccessDeniedException("Account is not active (status: " + user.getStatus().toLowerCase() + ")");
        }

        String societyName = null;
        String societyCode = null;
        if (user.getSocietyId() != null) {
            Society s = societyRepository.findById(user.getSocietyId()).orElse(null);
            if ((s == null || !"ACTIVE".equalsIgnoreCase(s.getStatus()))
                    && user.getRole() != Role.PLATFORM_SUPER_ADMIN) {
                throw new AccessDeniedException("Society workspace is currently suspended or inactive");
            }
            if (s != null) {
                societyName = s.getName();
                societyCode = s.getCode();
            }
        }

        String newAccessToken = tokenProvider.generateAccessToken(user);
        return new AuthResponse(newAccessToken, refreshToken.getToken(), new UserDto(user, societyName, societyCode));
    }

    @Override
    public void logout(String refreshToken) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            refreshTokenRepository.findByToken(refreshToken).ifPresent(token -> {
                token.setRevoked(true);
                refreshTokenRepository.save(token);
            });
        }
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserPrincipal principal)) {
            throw new BadRequestException("No authenticated user session found");
        }

        UserAccount user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found"));

        String societyName = null;
        String societyCode = null;
        if (user.getSocietyId() != null) {
            Society s = societyRepository.findById(user.getSocietyId()).orElse(null);
            if (s != null) {
                societyName = s.getName();
                societyCode = s.getCode();
            }
        }

        return new UserDto(user, societyName, societyCode);
    }

    @Override
    public Map<String, String> forgotPassword(ForgotPasswordRequest request) {
        String email = request.getEmail().toLowerCase().trim();
        Map<String, String> result = new LinkedHashMap<>();
        result.put("message",
                "If an account exists for " + email + ", password reset instructions have been generated.");

        userRepository.findByEmail(email).ifPresent(user -> {
            passwordResetTokenRepository.deleteAllByUserId(user.getId());

            byte[] bytes = new byte[24];
            RANDOM.nextBytes(bytes);
            String tokenStr = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

            PasswordResetToken resetToken = new PasswordResetToken(
                    user.getId(),
                    tokenStr,
                    Instant.now().plus(30, ChronoUnit.MINUTES));
            passwordResetTokenRepository.save(resetToken);

            auditLogRepository.save(new AuditLog(
                    user.getSocietyId(),
                    user.getId(),
                    user.getEmail(),
                    "REQUEST_PASSWORD_RESET",
                    "UserAccount",
                    user.getId().toString(),
                    "Generated single-use password reset token"));

            log.info("Password reset token generated for {} (expires in 30 mins)", user.getEmail());
            if (environment.acceptsProfiles(Profiles.of("dev"))) {
                result.put("devResetToken", tokenStr);
            }
        });

        return result;
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(request.getToken().trim())
                .orElseThrow(() -> new BadRequestException("Invalid password reset token"));

        if (resetToken.isUsed() || resetToken.getExpiresAt().isBefore(Instant.now())) {
            throw new BadRequestException("Password reset token has expired or already been used");
        }

        UserAccount user = userRepository.findById(resetToken.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);
        refreshTokenRepository.deleteByUserId(user.getId());

        auditLogRepository.save(new AuditLog(
                user.getSocietyId(),
                user.getId(),
                user.getEmail(),
                "RESET_PASSWORD",
                "UserAccount",
                user.getId().toString(),
                "Password successfully reset via recovery token"));
    }

    @Override
    public void changePassword(ChangePasswordRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserPrincipal principal)) {
            throw new BadRequestException("No authenticated user session found");
        }

        UserAccount user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }

        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
            throw new BadRequestException("New password must differ from your current password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setMustChangePassword(false);
        userRepository.save(user);
        refreshTokenRepository.deleteByUserId(user.getId());

        auditLogRepository.save(new AuditLog(
                user.getSocietyId(),
                user.getId(),
                user.getEmail(),
                "CHANGE_PASSWORD",
                "UserAccount",
                user.getId().toString(),
                "User changed password from profile settings"));
    }
}
