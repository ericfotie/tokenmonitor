package dev.userservice.dto;

public record RoleAssignmentRequest(
        String email,
        String roleName
) {
}
