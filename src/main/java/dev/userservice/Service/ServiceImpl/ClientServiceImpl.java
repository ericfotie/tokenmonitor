package dev.userservice.Service.ServiceImpl;

import dev.userservice.Mapper.ClientMapper;
import dev.userservice.Mapper.RoleMapper;
import dev.userservice.Model.Client;
import dev.userservice.Model.Role;
import dev.userservice.Repository.ClientRepository;
import dev.userservice.Repository.RoleRepository;
import dev.userservice.Service.ClientService;
import dev.userservice.dto.ClientRequestDto;
import dev.userservice.dto.ClientResponseDto;
import dev.userservice.dto.RoleRequestDto;
import dev.userservice.dto.RoleResponseDto;
import lombok.RequiredArgsConstructor; // Optionnel mais recommandé
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class ClientServiceImpl implements ClientService {
    private final PasswordEncoder passwordEncoder;
    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;
    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;

    public ClientServiceImpl(PasswordEncoder passwordEncoder, ClientRepository clientRepository, ClientMapper clientMapper, RoleRepository roleRepository, RoleMapper roleMapper) {
        this.passwordEncoder = passwordEncoder;
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
        this.roleRepository = roleRepository;
        this.roleMapper = roleMapper;
    }

    @Override
    public ClientResponseDto saveClient(ClientRequestDto clientRequestDto) {
        log.info("Enregistrement d'un nouveau client : {}", clientRequestDto.email());


        if (clientRepository.existsByEmail(clientRequestDto.email())) {
            throw new RuntimeException("Un client avec cet email existe déjà.");
        }

        Client client = clientMapper.toEntity(clientRequestDto);
        client.setPassword(passwordEncoder.encode(clientRequestDto.password()));


        Role defaultRole = roleRepository.findByRoleName("USER")
                .orElseGet(() -> {
                    log.warn("Rôle USER non trouvé, création en cours...");
                    Role newRole = new Role();
                    newRole.setRoleName("USER");
                    return roleRepository.save(newRole);
                });

        client.getRoles().add(defaultRole);

        return clientMapper.toResponseDto(clientRepository.save(client));
    }

    @Override
    @Transactional(readOnly = true)
    public ClientResponseDto findById(Long id) {
        return clientRepository.findById(id)
                .map(clientMapper::toResponseDto)
                .orElseThrow(() -> new RuntimeException("Client non trouvé avec l'id : " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientResponseDto> findAll() {
        return clientRepository.findAll().stream()
                .map(clientMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<ClientResponseDto> delleteClient(Long id) { // Gardé dellete pour coller à ton interface actuelle
        log.info("Suppression du client id : {}", id);
        return clientRepository.findById(id).map(client -> {
            ClientResponseDto dto = clientMapper.toResponseDto(client);
            clientRepository.delete(client);
            return dto;
        });
    }

    @Override
    public ClientResponseDto updateClient(Long id, ClientRequestDto clientRequestDto) {
        Client existingClient = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client non trouvé"));
        clientMapper.updateClientFromDto(clientRequestDto, existingClient);
        return clientMapper.toResponseDto(clientRepository.save(existingClient));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Client> findByEmail(String email) {
        return clientRepository.findByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public Boolean existsByEmail(String email) {
        return clientRepository.existsByEmail(email);
    }

    @Override
    public RoleResponseDto saveRole(RoleRequestDto roleRequestDto) {
        Role role = roleMapper.toEntity(roleRequestDto);
        return roleMapper.toResponseDto(roleRepository.save(role));
    }

    @Override
    public Optional<RoleResponseDto> addRoleToClient(ClientRequestDto clientDto, RoleRequestDto roleDto) {
        log.info("Association rôle {} au client {}", roleDto.roleName(), clientDto.email());

        return clientRepository.findByEmail(clientDto.email()).flatMap(client ->
                roleRepository.findByRoleName(roleDto.roleName()).map((Role role) -> {
                    if (!client.getRoles().contains(role)) {
                        client.getRoles().add(role);
                        clientRepository.save(client);
                    }
                    return roleMapper.toResponseDto(role);
                })
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Role> findByRoleName(String roleName) {
        return roleRepository.findByRoleName(roleName);
    }
}