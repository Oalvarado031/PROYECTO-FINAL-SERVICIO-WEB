package com.uam.biblioteca.service;

import com.uam.biblioteca.dto.PaginaResponse;
import com.uam.biblioteca.dto.PrestamoDtos.PrestamoRequest;
import com.uam.biblioteca.dto.PrestamoDtos.PrestamoResponse;
import com.uam.biblioteca.exception.RecursoNoEncontradoException;
import com.uam.biblioteca.exception.ReglaNegocioException;
import com.uam.biblioteca.model.*;
import com.uam.biblioteca.repository.LibroRepository;
import com.uam.biblioteca.repository.PrestamoRepository;
import com.uam.biblioteca.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class PrestamoService {

    public static final int MAX_PRESTAMOS_ACTIVOS = 3;
    public static final int DIAS_POR_DEFECTO = 14;

    private static final Logger log = LoggerFactory.getLogger(PrestamoService.class);

    private final PrestamoRepository repo;
    private final LibroRepository libroRepo;
    private final UsuarioRepository usuarioRepo;

    public PrestamoService(PrestamoRepository repo, LibroRepository libroRepo, UsuarioRepository usuarioRepo) {
        this.repo = repo;
        this.libroRepo = libroRepo;
        this.usuarioRepo = usuarioRepo;
    }

    @Transactional(readOnly = true)
    public PaginaResponse<PrestamoResponse> listar(EstadoPrestamo estado, String username, Pageable pageable) {
        return PaginaResponse.de(repo.buscar(estado, username, pageable).map(Mapper::prestamo));
    }

    /**
     * Reglas de negocio:
     * 1. Un LECTOR solo puede prestar a su nombre; el ADMIN puede indicar cualquier usuario.
     * 2. Máximo 3 préstamos activos por usuario.
     * 3. No se presta dos veces el mismo libro al mismo usuario mientras esté activo.
     * 4. Debe haber ejemplares disponibles (stock).
     */
    @Transactional
    public PrestamoResponse registrar(PrestamoRequest req, String usernameActual, boolean esAdmin) {
        Usuario usuario;
        if (esAdmin && req.usuarioId() != null) {
            usuario = usuarioRepo.findById(req.usuarioId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Usuario " + req.usuarioId() + " no encontrado"));
        } else {
            usuario = usuarioActual(usernameActual);
        }
        Libro libro = libroRepo.findById(req.libroId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Libro " + req.libroId() + " no encontrado"));

        if (repo.countByUsuarioIdAndEstado(usuario.getId(), EstadoPrestamo.ACTIVO) >= MAX_PRESTAMOS_ACTIVOS) {
            throw new ReglaNegocioException("El usuario ya tiene " + MAX_PRESTAMOS_ACTIVOS + " préstamos activos");
        }
        if (repo.existsByUsuarioIdAndLibroIdAndEstado(usuario.getId(), libro.getId(), EstadoPrestamo.ACTIVO)) {
            throw new ReglaNegocioException("El usuario ya tiene un préstamo activo de este libro");
        }
        libro.prestarEjemplar();

        int dias = req.dias() != null ? req.dias() : DIAS_POR_DEFECTO;
        LocalDate hoy = LocalDate.now();
        Prestamo prestamo = repo.save(new Prestamo(libro, usuario, hoy, hoy.plusDays(dias)));
        log.info("Préstamo {} registrado: libro={} usuario={}", prestamo.getId(), libro.getId(), usuario.getUsername());
        return Mapper.prestamo(prestamo);
    }

    @Transactional
    public PrestamoResponse devolver(Long id, String usernameActual, boolean esAdmin) {
        Prestamo prestamo = repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Préstamo " + id + " no encontrado"));
        if (!esAdmin && !prestamo.getUsuario().getUsername().equals(usernameActual)) {
            throw new AccessDeniedException("No puede devolver préstamos de otro usuario");
        }
        prestamo.registrarDevolucion(LocalDate.now());
        log.info("Préstamo {} devuelto", id);
        return Mapper.prestamo(prestamo);
    }

    private Usuario usuarioActual(String username) {
        return usuarioRepo.findByUsername(username)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario " + username + " no encontrado"));
    }
}
