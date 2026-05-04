package dev.userservice.dto;

public record LoginRequest(
        String email,
        String password
) {
}
