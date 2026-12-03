package com.uam.biblioteca.controller;

import com.uam.biblioteca.dto.PaginaResponse;
import com.uam.biblioteca.dto.PrestamoDtos.*;
import com.uam.biblioteca.model.EstadoPrestamo;
import com.uam.biblioteca.service.PrestamoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/prestamos")
@Tag(name = "Préstamos", description = "Máximo 3 préstamos activos por usuario; requiere stock disponible")
public class PrestamoController {

    private final PrestamoService service;

    public PrestamoController(PrestamoService service) { this.service = service; }

    @GetMapping
    @Operation(summary = "Lista todos los préstamos con filtros (ADMIN)")
    public PaginaResponse<PrestamoResponse> listar(@RequestParam(required = false) EstadoPrestamo estado,
                                                   @RequestParam(required = false) String username,
                                                   @RequestParam(defaultValue = "0") int pagina,
                                                   @RequestParam(defaultValue = "10") int tamanio) {
        return service.listar(estado, username, pagina(pagina, tamanio));
    }

    @GetMapping("/mios")
    @Operation(summary = "Préstamos del usuario autenticado")
    public PaginaResponse<PrestamoResponse> mios(Authentication auth,
                                                 @RequestParam(required = false) EstadoPrestamo estado,
                                                 @RequestParam(defaultValue = "0") int pagina,
                                                 @RequestParam(defaultValue = "10") int tamanio) {
        return service.listar(estado, auth.getName(), pagina(pagina, tamanio));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra un préstamo (201), 409 si se incumple una regla de negocio")
    public PrestamoResponse registrar(@Valid @RequestBody PrestamoRequest req, Authentication auth) {
        return service.registrar(req, auth.getName(), esAdmin(auth));
    }

    @PutMapping("/{id}/devolucion")
    @Operation(summary = "Registra la devolución de un préstamo y libera el ejemplar")
    public PrestamoResponse devolver(@PathVariable Long id, Authentication auth) {
        return service.devolver(id, auth.getName(), esAdmin(auth));
    }

    private static PageRequest pagina(int pagina, int tamanio) {
        return PageRequest.of(Math.max(pagina, 0), Math.min(Math.max(tamanio, 1), 50),
                Sort.by(Sort.Direction.DESC, "fechaPrestamo").and(Sort.by(Sort.Direction.DESC, "id")));
    }

    private static boolean esAdmin(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
