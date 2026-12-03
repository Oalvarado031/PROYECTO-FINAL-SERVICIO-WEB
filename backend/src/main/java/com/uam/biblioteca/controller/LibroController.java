package com.uam.biblioteca.controller;

import com.uam.biblioteca.dto.LibroDtos.*;
import com.uam.biblioteca.dto.PaginaResponse;
import com.uam.biblioteca.service.LibroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/v1/libros")
@Tag(name = "Libros")
public class LibroController {

    private static final Set<String> ORDEN_PERMITIDO = Set.of("titulo", "anioPublicacion", "stockDisponible", "id");

    private final LibroService service;

    public LibroController(LibroService service) { this.service = service; }

    @GetMapping
    @Operation(summary = "Busca libros con paginación, filtros (título, categoría, disponibilidad) y ordenamiento")
    public PaginaResponse<LibroResponse> buscar(@RequestParam(required = false) String titulo,
                                                @RequestParam(required = false) Long categoriaId,
                                                @RequestParam(defaultValue = "false") boolean soloDisponibles,
                                                @RequestParam(defaultValue = "0") int pagina,
                                                @RequestParam(defaultValue = "10") int tamanio,
                                                @RequestParam(defaultValue = "titulo") String orden) {
        String campo = ORDEN_PERMITIDO.contains(orden) ? orden : "titulo";
        var pageable = PageRequest.of(Math.max(pagina, 0), Math.min(Math.max(tamanio, 1), 50), Sort.by(campo));
        return service.buscar(titulo, categoriaId, soloDisponibles, pageable);
    }

    @GetMapping("/{id}")
    public LibroResponse obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra un libro (ADMIN)")
    public LibroResponse crear(@Valid @RequestBody LibroRequest req) { return service.crear(req); }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza un libro (ADMIN)")
    public LibroResponse actualizar(@PathVariable Long id, @Valid @RequestBody LibroRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un libro sin préstamos (ADMIN)")
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}
