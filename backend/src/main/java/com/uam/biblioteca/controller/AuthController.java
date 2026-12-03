package com.uam.biblioteca.controller;

import com.uam.biblioteca.dto.AuthDtos.*;
import com.uam.biblioteca.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Login con JWT, registro de lectores y perfil")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) { this.service = service; }

    @PostMapping("/login")
    @Operation(summary = "Inicia sesión y devuelve un JWT (200) o 401 si las credenciales son incorrectas")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return service.login(req);
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra un nuevo usuario con rol LECTOR")
    public UsuarioResponse registro(@Valid @RequestBody RegistroRequest req) {
        return service.registrar(req);
    }

    @GetMapping("/perfil")
    @Operation(summary = "Devuelve el usuario identificado en el token")
    public UsuarioResponse perfil(Authentication auth) {
        return service.perfil(auth.getName());
    }

    @GetMapping("/usuarios")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Lista los usuarios (solo ADMIN)")
    public List<UsuarioResponse> usuarios() {
        return service.listarUsuarios();
    }
}
