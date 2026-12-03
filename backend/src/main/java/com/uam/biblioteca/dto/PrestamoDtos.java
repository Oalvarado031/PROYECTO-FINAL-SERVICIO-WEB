package com.uam.biblioteca.dto;

import com.uam.biblioteca.model.EstadoPrestamo;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public final class PrestamoDtos {
    private PrestamoDtos() { }

    /** usuarioId solo lo usa el ADMIN; un LECTOR siempre presta a su nombre. */
    public record PrestamoRequest(
            @NotNull(message = "El libro es obligatorio") Long libroId,
            Long usuarioId,
            @Min(value = 1, message = "Mínimo 1 día") @Max(value = 30, message = "Máximo 30 días") Integer dias) { }

    public record PrestamoResponse(Long id, Long libroId, String libroTitulo,
                                   Long usuarioId, String username, String nombreUsuario,
                                   LocalDate fechaPrestamo, LocalDate fechaLimite, LocalDate fechaDevolucion,
                                   EstadoPrestamo estado, boolean vencido) { }
}
