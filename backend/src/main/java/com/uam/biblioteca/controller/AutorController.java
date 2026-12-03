package com.uam.biblioteca.controller;

import com.uam.biblioteca.dto.AutorDtos.*;
import com.uam.biblioteca.service.AutorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/autores")
@Tag(name = "Autores")
public class AutorController {

    private final AutorService service;

    public AutorController(AutorService service) { this.service = service; }

    @GetMapping
    public List<AutorResponse> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public AutorResponse obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un autor (ADMIN)")
    public AutorResponse crear(@Valid @RequestBody AutorRequest req) { return service.crear(req); }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza un autor (ADMIN)")
    public AutorResponse actualizar(@PathVariable Long id, @Valid @RequestBody AutorRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un autor sin libros (ADMIN)")
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}
