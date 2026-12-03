package com.uam.biblioteca.dto;

import jakarta.validation.constraints.*;
import java.util.List;
import java.util.Set;

public final class LibroDtos {
    private LibroDtos() { }

    public record LibroRequest(
            @NotBlank(message = "El título es obligatorio")
            @Size(max = 200, message = "El título admite máximo 200 caracteres") String titulo,
            @NotBlank(message = "El ISBN es obligatorio")
            @Pattern(regexp = "^[0-9-]{10,17}$", message = "El ISBN debe tener entre 10 y 17 dígitos o guiones") String isbn,
            @Min(value = 1450, message = "Año de publicación no válido")
            @Max(value = 2100, message = "Año de publicación no válido") Integer anioPublicacion,
            @NotNull(message = "El stock es obligatorio")
            @PositiveOrZero(message = "El stock no puede ser negativo") Integer stockTotal,
            @NotNull(message = "La categoría es obligatoria") Long categoriaId,
            @NotEmpty(message = "Debe indicar al menos un autor") Set<Long> autoresIds) { }

    public record LibroResponse(Long id, String titulo, String isbn, Integer anioPublicacion,
                                int stockTotal, int stockDisponible,
                                CategoriaDtos.CategoriaResponse categoria,
                                List<AutorDtos.AutorResponse> autores) { }
}
