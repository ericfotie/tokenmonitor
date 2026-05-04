package dev.userservice.dto;

import java.util.Set;

public record ClientResponseDto(
        Long id,
        String nom,
        String prenom,
        String email,
        Set<String> roles

) {
}
