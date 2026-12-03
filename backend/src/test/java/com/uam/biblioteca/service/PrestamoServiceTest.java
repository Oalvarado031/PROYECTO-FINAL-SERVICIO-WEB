package com.uam.biblioteca.service;

import com.uam.biblioteca.dto.PrestamoDtos.PrestamoRequest;
import com.uam.biblioteca.exception.ReglaNegocioException;
import com.uam.biblioteca.model.*;
import com.uam.biblioteca.repository.LibroRepository;
import com.uam.biblioteca.repository.PrestamoRepository;
import com.uam.biblioteca.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PrestamoServiceTest {

    private final PrestamoRepository prestamoRepo = mock(PrestamoRepository.class);
    private final LibroRepository libroRepo = mock(LibroRepository.class);
    private final UsuarioRepository usuarioRepo = mock(UsuarioRepository.class);
    private final PrestamoService service = new PrestamoService(prestamoRepo, libroRepo, usuarioRepo);

    private final Usuario lector = new Usuario("lector", "x", "Lector", "l@test", Rol.LECTOR);
    private final Libro libro = new Libro("Azul", "978-8467037742", 1888, 1,
            new Categoria("Poesía", null), Set.of(new Autor("Rubén Darío", null)));

    @Test
    void rechazaCuartoPrestamoActivo() {
        when(usuarioRepo.findByUsername("lector")).thenReturn(Optional.of(lector));
        when(libroRepo.findById(1L)).thenReturn(Optional.of(libro));
        when(prestamoRepo.countByUsuarioIdAndEstado(any(), eq(EstadoPrestamo.ACTIVO))).thenReturn(3L);

        assertThrows(ReglaNegocioException.class,
                () -> service.registrar(new PrestamoRequest(1L, null, null), "lector", false));
        verify(prestamoRepo, never()).save(any());
    }

    @Test
    void prestamoDescuentaStockYSinStockFalla() {
        when(usuarioRepo.findByUsername("lector")).thenReturn(Optional.of(lector));
        when(libroRepo.findById(1L)).thenReturn(Optional.of(libro));
        when(prestamoRepo.countByUsuarioIdAndEstado(any(), any())).thenReturn(0L);
        when(prestamoRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var resp = service.registrar(new PrestamoRequest(1L, null, 7), "lector", false);
        assertEquals(EstadoPrestamo.ACTIVO, resp.estado());
        assertEquals(0, libro.getStockDisponible());

        assertThrows(IllegalStateException.class,
                () -> service.registrar(new PrestamoRequest(1L, null, 7), "lector", false));
    }
}
