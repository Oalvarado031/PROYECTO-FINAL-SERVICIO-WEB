package com.uam.biblioteca.dto;

import org.springframework.data.domain.Page;
import java.util.List;

/** Respuesta paginada estable (evita serializar PageImpl directamente). */
public record PaginaResponse<T>(List<T> contenido, int pagina, int tamanio,
                                long totalElementos, int totalPaginas, boolean ultima) {
    public static <T> PaginaResponse<T> de(Page<T> page) {
        return new PaginaResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages(), page.isLast());
    }
}
