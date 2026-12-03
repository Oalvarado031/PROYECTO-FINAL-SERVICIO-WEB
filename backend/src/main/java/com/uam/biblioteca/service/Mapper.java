package com.uam.biblioteca.service;

import com.uam.biblioteca.dto.AuthDtos.UsuarioResponse;
import com.uam.biblioteca.dto.AutorDtos.AutorResponse;
import com.uam.biblioteca.dto.CategoriaDtos.CategoriaResponse;
import com.uam.biblioteca.dto.LibroDtos.LibroResponse;
import com.uam.biblioteca.dto.PrestamoDtos.PrestamoResponse;
import com.uam.biblioteca.model.*;

import java.util.Comparator;

/** Conversión de entidades a DTOs de salida (nunca se exponen las entidades JPA). */
public final class Mapper {
    private Mapper() { }

    public static CategoriaResponse categoria(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNombre(), c.getDescripcion());
    }

    public static AutorResponse autor(Autor a) {
        return new AutorResponse(a.getId(), a.getNombre(), a.getNacionalidad());
    }

    public static LibroResponse libro(Libro l) {
        return new LibroResponse(l.getId(), l.getTitulo(), l.getIsbn(), l.getAnioPublicacion(),
                l.getStockTotal(), l.getStockDisponible(), categoria(l.getCategoria()),
                l.getAutores().stream().sorted(Comparator.comparing(Autor::getNombre)).map(Mapper::autor).toList());
    }

    public static PrestamoResponse prestamo(Prestamo p) {
        return new PrestamoResponse(p.getId(), p.getLibro().getId(), p.getLibro().getTitulo(),
                p.getUsuario().getId(), p.getUsuario().getUsername(), p.getUsuario().getNombreCompleto(),
                p.getFechaPrestamo(), p.getFechaLimite(), p.getFechaDevolucion(), p.getEstado(), p.estaVencido());
    }

    public static UsuarioResponse usuario(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getUsername(), u.getNombreCompleto(), u.getEmail(), u.getRol());
    }
}
