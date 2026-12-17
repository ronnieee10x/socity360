package com.society360.controller;

import com.society360.dto.request.CreateSocietyUserRequest;
import com.society360.dto.request.UpdateUserStatusRequest;
import com.society360.dto.response.ApiResponse;
import com.society360.dto.response.UserDto;
import com.society360.service.SocietyUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Society Users & Staff", description = "Manage Society Guards, Maintenance Staff, Committee Members, and Residents")
public class SocietyUserController {

    private final SocietyUserService societyUserService;

    public SocietyUserController(SocietyUserService societyUserService) {
        this.societyUserService = societyUserService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SOCIETY_ADMIN', 'COMMITTEE_MEMBER')")
    @Operation(summary = "List users in the current society (optionally filtered by role)")
    public ResponseEntity<ApiResponse<List<UserDto>>> getSocietyUsers(@RequestParam(required = false) String role) {
        return ResponseEntity.ok(ApiResponse.success(societyUserService.getSocietyUsers(role)));
    }

    @GetMapping("/maintenance-staff")
    @PreAuthorize("hasAnyRole('SOCIETY_ADMIN', 'COMMITTEE_MEMBER')")
    @Operation(summary = "List active maintenance technicians in the current society for ticket assignment")
    public ResponseEntity<ApiResponse<List<UserDto>>> getMaintenanceStaff() {
        return ResponseEntity.ok(ApiResponse.success(societyUserService.getActiveMaintenanceStaff()));
    }

    @PostMapping
    @PreAuthorize("hasRole('SOCIETY_ADMIN')")
    @Operation(summary = "Provision a Security Guard, Maintenance Staff, Committee Member, or Resident account")
    public ResponseEntity<ApiResponse<UserDto>> createSocietyUser(@Valid @RequestBody CreateSocietyUserRequest request) {
        UserDto created = societyUserService.createSocietyUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User account created successfully", created));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('SOCIETY_ADMIN')")
    @Operation(summary = "Activate, suspend, or deactivate a society user account")
    public ResponseEntity<ApiResponse<UserDto>> updateUserStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserStatusRequest request) {
        UserDto updated = societyUserService.updateUserStatus(id, request);
        return ResponseEntity.ok(ApiResponse.success("User status updated to " + updated.getStatus(), updated));
    }
}
