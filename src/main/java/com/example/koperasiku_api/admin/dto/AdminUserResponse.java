
package com.example.koperasiku_api.admin.dto;

public record AdminUserResponse(
    Long id,
    String username,
    String fullName,
    String roleCode,
    Boolean active
) {}
