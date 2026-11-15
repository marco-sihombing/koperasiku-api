
package com.example.koperasiku_api.security;

import com.example.koperasiku_api.user.User;
import com.example.koperasiku_api.user.UserRole;
import com.example.koperasiku_api.user.repository.UserRepository;
import com.example.koperasiku_api.user.repository.UserRoleRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Pengguna tidak ditemukan"
                ));

        List<String> authorities = userRoleRepository
                .findAllByUser_Id(user.getId())
                .stream()
                .map(UserRole::getRole)
                .map(role -> "ROLE_" + role.getCode())
                .toList();

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPasswordHash())
                .authorities(authorities.toArray(new String[0]))
                .disabled(!Boolean.TRUE.equals(user.getActive()))
                .build();
    }
}
