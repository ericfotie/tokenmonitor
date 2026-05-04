package dev.userservice.Service;

import dev.userservice.Model.Client;
import dev.userservice.Model.Role;
import dev.userservice.dto.ClientRequestDto;
import dev.userservice.dto.ClientResponseDto;
import dev.userservice.dto.RoleRequestDto;
import dev.userservice.dto.RoleResponseDto;

import java.util.List;
import java.util.Optional;

public interface ClientService {
    ClientResponseDto saveClient(ClientRequestDto clientRequestDto);
    ClientResponseDto findById(Long id);
    List<ClientResponseDto> findAll();
    Optional<ClientResponseDto> delleteClient(Long id);
    ClientResponseDto updateClient(Long id ,ClientRequestDto clientRequestDto);
    Optional<Client> findByEmail(String email);
    Boolean existsByEmail(String email);
    RoleResponseDto saveRole(RoleRequestDto roleRequestDto);
    Optional<RoleResponseDto> addRoleToClient(ClientRequestDto clientRequestDto, RoleRequestDto roleRequestDto);
    Optional<Role> findByRoleName(String roleName);


}
