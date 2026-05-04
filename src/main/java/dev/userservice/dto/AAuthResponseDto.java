package dev.userservice.dto;

public record AAuthResponseDto(
        String accessToken,
        String refreshToken
) {
}
