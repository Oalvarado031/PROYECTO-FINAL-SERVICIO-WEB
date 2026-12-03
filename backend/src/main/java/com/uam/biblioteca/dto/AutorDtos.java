package com.uam.biblioteca.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AutorDtos {
    private AutorDtos() { }

    public record AutorRequest(
            @NotBlank(message = "El nombre es obligatorio")
            @Size(max = 120, message = "El nombre admite máximo 120 caracteres") String nombre,
            @Size(max = 80, message = "La nacionalidad admite máximo 80 caracteres") String nacionalidad) { }

    public record AutorResponse(Long id, String nombre, String nacionalidad) { }
}
