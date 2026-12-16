package com.society360.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.society360.domain.auth.Role;
import com.society360.domain.auth.UserAccount;
import com.society360.domain.society.Society;
import com.society360.dto.response.ApiResponse;
import com.society360.repository.SocietyRepository;
import com.society360.repository.UserAccountRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * Authenticates Bearer access tokens and enforces user/society lifecycle status.
 *
 * <p>Limited Token Policy for {@code PENDING_VERIFICATION} Residents:
 * Newly self-registered residents receive a short-scoped onboarding token (claim {@code scope=ONBOARDING})
 * permitted solely on {@code /api/v1/residents/join-request}, {@code /api/v1/residents/onboarding-flats},
 * {@code /api/v1/residents/my-occupancy}, {@code /api/v1/auth/me}, {@code /api/v1/auth/logout},
 * {@code /api/v1/societies/public-list}, and {@code /api/v1/health}. All operational endpoints return
 * HTTP 403 until a Society Admin approves KYC and transitions the account to {@code ACTIVE}.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final List<String> PENDING_RESIDENT_ALLOWED_PATHS = List.of(
            "/api/v1/auth/me",
            "/api/v1/auth/logout",
            "/api/v1/residents/join-request",
            "/api/v1/residents/my-occupancy",
            "/api/v1/residents/onboarding-flats",
            "/api/v1/societies/public-list",
            "/api/v1/health"
    );

    private static final List<String> FORCE_PASSWORD_CHANGE_ALLOWED_PATHS = List.of(
            "/api/v1/auth/me",
            "/api/v1/auth/change-password",
            "/api/v1/auth/logout",
            "/api/v1/health"
    );

    private final JwtTokenProvider tokenProvider;
    private final UserAccountRepository userRepository;
    private final SocietyRepository societyRepository;
    private final ObjectMapper objectMapper;

    public JwtAuthenticationFilter(
            JwtTokenProvider tokenProvider,
            UserAccountRepository userRepository,
            SocietyRepository societyRepository,
            ObjectMapper objectMapper) {
        this.tokenProvider = tokenProvider;
        this.userRepository = userRepository;
        this.societyRepository = societyRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {
        try {
            String jwt = getJwtFromRequest(request);

            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {
                String tokenType = tokenProvider.getTokenType(jwt);
                if (!"access".equals(tokenType)) {
                    SecurityContextHolder.clearContext();
                    writeUnauthorized(response, "Invalid token type: access token required.");
                    return;
                }

                UUID userId = tokenProvider.getUserIdFromToken(jwt);
                UserAccount user = userRepository.findById(userId).orElse(null);

                if (user == null) {
                    filterChain.doFilter(request, response);
                    return;
                }

                // 1. Block users belonging to suspended/inactive/missing societies (except Super Admin)
                if (user.getSocietyId() != null && user.getRole() != Role.PLATFORM_SUPER_ADMIN) {
                    Society society = societyRepository.findById(user.getSocietyId()).orElse(null);
                    if (society == null || !"ACTIVE".equalsIgnoreCase(society.getStatus())) {
                        SecurityContextHolder.clearContext();
                        writeForbidden(response, "Access denied: Your residential society workspace is currently suspended or inactive.");
                        return;
                    }
                }

                // 2. Enforce ACTIVE account status (PENDING_VERIFICATION only receives strictly scoped onboarding access)
                if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
                    if ("PENDING_VERIFICATION".equalsIgnoreCase(user.getStatus())) {
                        if (!isAllowedForPendingResident(request.getRequestURI())) {
                            SecurityContextHolder.clearContext();
                            writeForbidden(response, "Verification Required: Your resident KYC must be approved by a Society Admin before accessing society services.");
                            return;
                        }
                    } else {
                        SecurityContextHolder.clearContext();
                        writeForbidden(response, "Account is not active (" + user.getStatus().toLowerCase() + "). Access denied.");
                        return;
                    }
                }

                // 3. Enforce first-login password change before allowing access to operational APIs
                if (user.isMustChangePassword() && !isAllowedForPasswordChange(request.getRequestURI())) {
                    SecurityContextHolder.clearContext();
                    writeForbidden(response, "Password change required: please update your initial password before continuing.");
                    return;
                }

                CustomUserPrincipal principal = new CustomUserPrincipal(user);
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);

                // Ensure server-side TenantContextHolder is populated strictly from verified server user entity
                if (user.getSocietyId() != null) {
                    TenantContextHolder.setTenantId(user.getSocietyId());
                }
            }
        } catch (Exception ex) {
            logger.error("Could not set user authentication in security context", ex);
        }

        filterChain.doFilter(request, response);
    }

    private boolean isAllowedForPendingResident(String uri) {
        if (uri == null) return false;
        return PENDING_RESIDENT_ALLOWED_PATHS.stream().anyMatch(uri::equals);
    }

    private boolean isAllowedForPasswordChange(String uri) {
        if (uri == null) return false;
        return FORCE_PASSWORD_CHANGE_ALLOWED_PATHS.stream().anyMatch(uri::equals);
    }

    private void writeForbidden(HttpServletResponse response, String message) throws IOException {
        writeError(response, HttpStatus.FORBIDDEN, message);
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        writeError(response, HttpStatus.UNAUTHORIZED, message);
    }

    private void writeError(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), ApiResponse.error(message));
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
