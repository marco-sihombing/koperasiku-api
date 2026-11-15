package com.example.koperasiku_api.user.repository;

import com.example.koperasiku_api.user.UserRole;
import com.example.koperasiku_api.user.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserRoleRepository
        extends JpaRepository<UserRole, UserRoleId> {

    List<UserRole> findAllByUser_Id(Long userId);
}