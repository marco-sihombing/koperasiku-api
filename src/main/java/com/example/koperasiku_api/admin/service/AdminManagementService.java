
package com.example.koperasiku_api.admin.service;

import com.example.koperasiku_api.admin.dto.AdminUserResponse;
import com.example.koperasiku_api.admin.dto.CreateRoleRequest;
import com.example.koperasiku_api.admin.dto.CreateUserRequest;
import com.example.koperasiku_api.admin.dto.RoleResponse;

import com.example.koperasiku_api.user.Role;
import com.example.koperasiku_api.user.User;
import com.example.koperasiku_api.user.UserRole;
import com.example.koperasiku_api.user.UserRoleId;

import com.example.koperasiku_api.user.repository.RoleRepository;
import com.example.koperasiku_api.user.repository.UserRepository;
import com.example.koperasiku_api.user.repository.UserRoleRepository;

import com.example.koperasiku_api.cash.CashAccount;
import com.example.koperasiku_api.cash.repository.CashAccountRepository;

import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AdminManagementService {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final CashAccountRepository cashAccountRepository;

    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getPrincipal().equals("anonymousUser")) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Anda belum login"
            );
        }

        String username = authentication.getName();

        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User yang sedang login tidak ditemukan"
                ));
    }

    @Transactional(readOnly = true)
    public List<RoleResponse> getAllRoles() {

        return roleRepository.findAll()
                .stream()
                .map(role -> new RoleResponse(
                        role.getId(),
                        role.getCode(),
                        role.getName()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AdminUserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(user -> {
                    String roleCode = userRoleRepository
                            .findAll()
                            .stream()
                            .filter(userRole -> userRole.getUser().getId().equals(user.getId()))
                            .findFirst()
                            .map(userRole -> userRole.getRole().getCode())
                            .orElse(null);

                    return new AdminUserResponse(
                            user.getId(),
                            user.getUsername(),
                            user.getFullName(),
                            roleCode,
                            user.getActive()
                    );
                })
                .toList();
    }

    @Transactional
    public RoleResponse createRole(CreateRoleRequest request) {

        String code = request.code()
                .trim()
                .toUpperCase(Locale.ROOT);

        String name = request.name().trim();

        if (roleRepository.findByCode(code).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Kode role sudah digunakan"
            );
        }

        Role role = new Role();
        role.setCode(code);
        role.setName(name);

        Role savedRole = roleRepository.save(role);

        return new RoleResponse(
                savedRole.getId(),
                savedRole.getCode(),
                savedRole.getName()
        );
    }

    @Transactional
    public AdminUserResponse createUser(CreateUserRequest request) {

        String username = request.username().trim();

        String roleCode = request.roleCode()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (userRepository.existsByUsername(username)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username sudah digunakan"
            );
        }

        Role role = roleRepository.findByCode(roleCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Role tidak ditemukan: " + roleCode
                ));

        User user = new User();

        user.setUsername(username);
        user.setPasswordHash(
                passwordEncoder.encode(request.password())
        );
        user.setFullName(request.fullName().trim());
        user.setActive(true);

        User savedUser = userRepository.save(user);

        UserRoleId userRoleId = new UserRoleId();
        userRoleId.setUserId(savedUser.getId());
        userRoleId.setRoleId(role.getId());

        UserRole userRole = new UserRole();
        userRole.setId(userRoleId);
        userRole.setUser(savedUser);
        userRole.setRole(role);

        userRoleRepository.save(userRole);

        if ("KASIR".equals(role.getCode())) {

            CashAccount cashAccount = new CashAccount();
            cashAccount.setCashier(savedUser);
            cashAccount.setBalance(BigDecimal.ZERO);
            cashAccount.setActive(true);

            cashAccountRepository.save(cashAccount);
        }

        return new AdminUserResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getFullName(),
                role.getCode(),
                savedUser.getActive()
        );
    }

    @Transactional
    public void changeUserStatus(Long userId, boolean active) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User tidak ditemukan: " + userId
                ));
        user.setActive(active);
        userRepository.save(user);
    }

    @Transactional
    public void deleteUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User tidak ditemukan: " + userId
                ));

        if (user.getId().equals(getCurrentUser().getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Anda tidak bisa menghapus diri sendiri"
            );
        }

        userRoleRepository.deleteAll(
                userRoleRepository.findAll()
                        .stream()
                        .filter(userRole ->
                                userRole.getUser().getId().equals(user.getId()))
                        .toList()
        );

        userRepository.delete(user);
    }
}
