package dev.userservice.Controller;

import dev.userservice.Model.Role;
import dev.userservice.Security.JwtUtils;
import dev.userservice.Security.MyUserDetailsService;
import dev.userservice.Service.ClientService;
import dev.userservice.dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(path = "api/clients")
public class ClientController {
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final ClientService clientService;
    private final MyUserDetailsService userDetailsService; // Ajouté pour le refresh

    public ClientController(AuthenticationManager authenticationManager,
                            JwtUtils jwtUtils,
                            ClientService clientService,
                            MyUserDetailsService userDetailsService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.clientService = clientService;
        this.userDetailsService = userDetailsService;
    }

    @PostMapping("/login")
    public ResponseEntity<AAuthResponseDto> login(@RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.email(),
                        loginRequest.password()
                )
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        // Génération de l'Access Token ET du Refresh Token
        String accessToken = jwtUtils.generateToken(userDetails);
        String refreshToken = jwtUtils.generateRefreshToken(userDetails);

        // Assure-toi que ton AuthResponseDto accepte maintenant (accessToken, refreshToken)
        return ResponseEntity.ok(new AAuthResponseDto(accessToken, refreshToken));
    }

    @PostMapping("/refresh")
// Le paramètre 'request' est de type 'RefreshTokenRequest' (ta nouvelle classe/record)
    public ResponseEntity<?> refreshToken(@RequestBody RefreshTokenRequest request) {

        // On utilise le getter du record (qui porte le nom du champ)
        String tokenValue = request.refreshToken();

        if (tokenValue != null) {
            String email = jwtUtils.extractUsername(tokenValue);
            UserDetails userDetails = userDetailsService.loadUserByUsername(email);

            if (jwtUtils.validateToken(tokenValue, userDetails)) {
                String newAccessToken = jwtUtils.generateToken(userDetails);
                // On renvoie le nouvel access token et on garde le refresh token reçu
                return ResponseEntity.ok(new AAuthResponseDto(newAccessToken, tokenValue));
            }
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Refresh Token invalide ou expiré");
    }

    @PostMapping("/register")
    public ResponseEntity<ClientResponseDto> createClient(@RequestBody ClientRequestDto requestDto) {
        return new ResponseEntity<>(clientService.saveClient(requestDto), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClientResponseDto> getClientById(@PathVariable Long id) {
        return ResponseEntity.ok(clientService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<ClientResponseDto>> getAllClients() {
        return ResponseEntity.ok(clientService.findAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClientResponseDto> updateClient(
            @PathVariable Long id,
            @RequestBody ClientRequestDto requestDto) {
        return ResponseEntity.ok(clientService.updateClient(id, requestDto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
        return clientService.delleteClient(id)
                .map(dto -> ResponseEntity.noContent().<Void>build())
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public ResponseEntity<Boolean> checkEmailExists(@RequestParam String email) {
        return ResponseEntity.ok(clientService.existsByEmail(email));
    }

    @PostMapping("/add-role")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<RoleResponseDto> addRoleToClient(
            @RequestParam String email,
            @RequestParam String roleName) {

        ClientRequestDto clientDto = new ClientRequestDto(null, null, email, null);
        RoleRequestDto roleDto = new RoleRequestDto(roleName);

        return clientService.addRoleToClient(clientDto, roleDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/roles/{name}")
    public ResponseEntity<Role> getRoleByName(@PathVariable String name) {
        return clientService.findByRoleName(name)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping(path = "/saveRole")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<RoleResponseDto> saveRole(@RequestBody RoleRequestDto roleRequestDto){
        return new ResponseEntity<>(clientService.saveRole(roleRequestDto), HttpStatus.CREATED);
    }
}