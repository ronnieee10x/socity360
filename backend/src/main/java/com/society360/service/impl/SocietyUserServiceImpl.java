package com.society360.service.impl;

import com.society360.domain.audit.AuditLog;
import com.society360.domain.auth.Role;
import com.society360.domain.auth.UserAccount;
import com.society360.domain.society.Society;
import com.society360.dto.request.CreateSocietyUserRequest;
import com.society360.dto.request.UpdateUserStatusRequest;
import com.society360.dto.response.UserDto;
import com.society360.exception.BadRequestException;
import com.society360.exception.DuplicateResourceException;
import com.society360.exception.ResourceNotFoundException;
import com.society360.repository.AuditLogRepository;
import com.society360.repository.SocietyRepository;
import com.society360.repository.UserAccountRepository;
import com.society360.security.CustomUserPrincipal;
import com.society360.security.TenantContextHolder;
import com.society360.service.SocietyUserService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class SocietyUserServiceImpl implements SocietyUserService {

    private final UserAccountRepository userRepository;
    private final SocietyRepository societyRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;

    public SocietyUserServiceImpl(
            UserAccountRepository userRepository,
            SocietyRepository societyRepository,
            AuditLogRepository auditLogRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.societyRepository = societyRepository;
        this.auditLogRepository = auditLogRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private UUID requireTenantId() {
        UUID tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            throw new BadRequestException("No active society tenant context found");
        }
        return tenantId;
    }

    private CustomUserPrincipal getCurrentActor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserPrincipal p) {
            return p;
        }
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> getSocietyUsers(String role) {
        UUID tenantId = requireTenantId();
        Society society = societyRepository.findById(tenantId).orElse(null);
        String societyName = society != null ? society.getName() : null;
        String societyCode = society != null ? society.getCode() : null;

        List<UserAccount> users;
        if (role != null && !role.isBlank()) {
            try {
                Role parsedRole = Role.valueOf(role.toUpperCase().trim());
                users = userRepository.findAllBySocietyIdAndRole(tenantId, parsedRole);
            } catch (IllegalArgumentException ex) {
                throw new BadRequestException("Invalid role filter: " + role);
            }
        } else {
            users = userRepository.findAllBySocietyId(tenantId);
        }

        return users.stream()
                .map(u -> new UserDto(u, societyName, societyCode))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> getActiveMaintenanceStaff() {
        UUID tenantId = requireTenantId();
        Society society = societyRepository.findById(tenantId).orElse(null);
        String societyName = society != null ? society.getName() : null;
        String societyCode = society != null ? society.getCode() : null;

        return userRepository.findAllBySocietyIdAndRole(tenantId, Role.MAINTENANCE_STAFF)
                .stream()
                .filter(u -> "ACTIVE".equalsIgnoreCase(u.getStatus()))
                .map(u -> new UserDto(u, societyName, societyCode))
                .toList();
    }

    @Override
    public UserDto createSocietyUser(CreateSocietyUserRequest request) {
        UUID tenantId = requireTenantId();
        String email = request.getEmail().toLowerCase().trim();

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("A user account already exists with email: " + email);
        }

        Role targetRole;
        try {
            targetRole = Role.valueOf(request.getRole().toUpperCase().trim());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid role specified");
        }

        if (targetRole == Role.PLATFORM_SUPER_ADMIN || targetRole == Role.SOCIETY_ADMIN) {
            throw new AccessDeniedException("Cannot create admin role accounts through society staff endpoint");
        }

        Society society = societyRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Society not found"));

        UserAccount user = new UserAccount(
                tenantId,
                request.getFullName().trim(),
                email,
                request.getPhone().trim(),
                passwordEncoder.encode(request.getPassword()),
                targetRole
        );
        user.setStatus("ACTIVE");
        user = userRepository.save(user);

        CustomUserPrincipal actor = getCurrentActor();
        auditLogRepository.save(new AuditLog(
                tenantId,
                actor != null ? actor.getId() : null,
                actor != null ? actor.getUsername() : "society-admin",
                "CREATE_SOCIETY_USER",
                "UserAccount",
                user.getId().toString(),
                "Provisioned " + targetRole.name() + " account for " + user.getEmail()
        ));

        return new UserDto(user, society.getName(), society.getCode());
    }

    @Override
    public UserDto updateUserStatus(UUID userId, UpdateUserStatusRequest request) {
        UUID tenantId = requireTenantId();
        CustomUserPrincipal actor = getCurrentActor();

        UserAccount target = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!tenantId.equals(target.getSocietyId())) {
            throw new AccessDeniedException("Cannot manage a user belonging to a different society");
        }

        if (target.getRole() == Role.PLATFORM_SUPER_ADMIN ||
                (actor != null && actor.getId().equals(target.getId()))) {
            throw new BadRequestException("Cannot change status of your own account or Super Admin");
        }

        String oldStatus = target.getStatus();
        target.setStatus(request.getStatus().toUpperCase().trim());
        target = userRepository.save(target);

        auditLogRepository.save(new AuditLog(
                tenantId,
                actor != null ? actor.getId() : null,
                actor != null ? actor.getUsername() : "society-admin",
                "UPDATE_USER_STATUS",
                "UserAccount",
                target.getId().toString(),
                "Changed status for " + target.getEmail() + " from " + oldStatus + " to " + target.getStatus()
        ));

        Society society = societyRepository.findById(tenantId).orElse(null);
        return new UserDto(
                target,
                society != null ? society.getName() : null,
                society != null ? society.getCode() : null
        );
    }
}
