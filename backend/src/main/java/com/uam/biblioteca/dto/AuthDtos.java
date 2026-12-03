package com.uam.biblioteca.dto;

import com.uam.biblioteca.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() { }

    public record LoginRequest(
            @NotBlank(message = "El usuario es obligatorio") String username,
            @NotBlank(message = "La contraseña es obligatoria") String password) { }

    public record RegistroRequest(
            @NotBlank(message = "El usuario es obligatorio")
            @Size(min = 4, max = 50, message = "El usuario debe tener entre 4 y 50 caracteres") String username,
            @NotBlank(message = "La contraseña es obligatoria")
            @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres") String password,
            @NotBlank(message = "El nombre es obligatorio") String nombreCompleto,
            @NotBlank(message = "El correo es obligatorio")
            @Email(message = "El correo no es válido") String email) { }

    public record LoginResponse(String token, String tipo, long expiraEnSegundos, UsuarioResponse usuario) { }

    public record UsuarioResponse(Long id, String username, String nombreCompleto, String email, Rol rol) { }
}
