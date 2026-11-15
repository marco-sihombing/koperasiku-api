
package com.example.koperasiku_api.admin;

import com.example.koperasiku_api.admin.dto.AdminUserResponse;
import com.example.koperasiku_api.admin.dto.CreateRoleRequest;
import com.example.koperasiku_api.admin.dto.CreateUserRequest;
import com.example.koperasiku_api.admin.dto.RoleResponse;

import com.example.koperasiku_api.admin.service.AdminManagementService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminManagementController {

    private final AdminManagementService adminManagementService;

    @GetMapping("/roles")
    public List<RoleResponse> getAllRoles() {
        return adminManagementService.getAllRoles();
    }

    @PostMapping("/roles")
    @ResponseStatus(HttpStatus.CREATED)
    public RoleResponse createRole(
            @Valid @RequestBody CreateRoleRequest request
    ) {
        return adminManagementService.createRole(request);
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminUserResponse createUser(
            @Valid @RequestBody CreateUserRequest request
    ) {
        return adminManagementService.createUser(request);
    }

    @GetMapping("/users")
    public List<AdminUserResponse> getAllUsers() {
        return adminManagementService.getAllUsers();
    }

    @DeleteMapping("/users/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long userId) {
        adminManagementService.deleteUser(userId);
    }

    @PatchMapping("/users/{userId}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeUserStatus(
            @PathVariable Long userId,
            @RequestParam boolean active
    ) {
        adminManagementService.changeUserStatus(userId, active);
    }
}
