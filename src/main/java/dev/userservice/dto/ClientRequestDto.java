package dev.userservice.dto;

public record ClientRequestDto(
        String nom,
        String prenom,
        String email,
        String password
) {
}
