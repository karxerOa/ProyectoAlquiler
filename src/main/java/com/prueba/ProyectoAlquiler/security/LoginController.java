package com.prueba.ProyectoAlquiler.security;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Autenticación", description = "Inicio de sesión para administradores y empleados.")
@RestController
@RequiredArgsConstructor
public class LoginController {
    private final AuthenticationManager auth;
    private final JwtTokenUtil tokens;

    @Operation(summary = "Iniciar sesión",
            description = "Valida username y password. La respuesta contiene access_token con el rol ROLE_ADMIN o ROLE_EMPLEADO.")
    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@RequestBody JwtRequest request) {
        var result = auth.authenticate(new UsernamePasswordAuthenticationToken(
                request.getUsername(), request.getPassword()));
        return ResponseEntity.ok(new JwtResponse(tokens.generateToken((UserDetails) result.getPrincipal())));
    }
}
