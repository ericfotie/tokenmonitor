package dev.userservice.Mapper;

import dev.userservice.Model.Role;
import dev.userservice.dto.RoleRequestDto;
import dev.userservice.dto.RoleResponseDto;
import org.springframework.stereotype.Component;

@Component
public class RoleMapper {


    public Role toEntity(RoleRequestDto dto) {
        if (dto == null) return null;

        Role role = new Role();
        role.setRoleName(dto.roleName());
        return role;
    }


    public RoleResponseDto toResponseDto(Role role) {
        if (role == null) return null;

        return new RoleResponseDto(
                role.getId(),
                role.getRoleName()
        );
    }

    public void updateRoleFromDto(RoleRequestDto dto, Role role) {
        if (dto == null || role == null) return;

        if (dto.roleName() != null && !dto.roleName().isBlank()) {
            role.setRoleName(dto.roleName());
        }
    }
}