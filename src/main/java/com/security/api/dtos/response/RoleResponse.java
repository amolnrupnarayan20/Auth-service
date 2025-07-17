package com.security.api.dtos.response;

public record RoleResponse(Long id,
         String name,
         String description,
         Long groupId,
         String groupName) {
}
