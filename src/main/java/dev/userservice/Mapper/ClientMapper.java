package dev.userservice.Mapper;

import dev.userservice.Model.Client;
import dev.userservice.dto.ClientRequestDto;
import dev.userservice.dto.ClientResponseDto;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class ClientMapper {


    public ClientResponseDto toResponseDto(Client client) {
        if (client == null) return null;

        return new ClientResponseDto(
                client.getId(),
                client.getNom(),
                client.getPrenom(),
                client.getEmail(),
                client.getRoles().stream()
                        .map(role -> String.valueOf(role.getRoleName()))
                        .collect(Collectors.toSet())
        );
    }

    public Client toEntity(ClientRequestDto dto) {
        if (dto == null) return null;

        return Client.builder()
                .nom(dto.nom())
                .prenom(dto.prenom())
                .email(dto.email())
                .password(dto.password())
                .build();
    }

    public void updateClientFromDto(ClientRequestDto dto, Client client) {
        if (dto == null || client == null) return;

        if (dto.nom() != null) client.setNom(dto.nom());
        if (dto.prenom() != null) client.setPrenom(dto.prenom());


        if (dto.email() != null) client.setEmail(dto.email());


    }
}