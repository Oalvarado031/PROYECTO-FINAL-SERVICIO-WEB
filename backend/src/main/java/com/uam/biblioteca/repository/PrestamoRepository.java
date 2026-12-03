package com.uam.biblioteca.repository;

import com.uam.biblioteca.model.EstadoPrestamo;
import com.uam.biblioteca.model.Prestamo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    long countByUsuarioIdAndEstado(Long usuarioId, EstadoPrestamo estado);

    boolean existsByUsuarioIdAndLibroIdAndEstado(Long usuarioId, Long libroId, EstadoPrestamo estado);

    boolean existsByLibroId(Long libroId);

    @EntityGraph(attributePaths = {"libro", "usuario"})
    @Query("""
            SELECT p FROM Prestamo p
            WHERE (:estado IS NULL OR p.estado = :estado)
              AND (:username IS NULL OR p.usuario.username = :username)
            """)
    Page<Prestamo> buscar(@Param("estado") EstadoPrestamo estado,
                          @Param("username") String username,
                          Pageable pageable);
}
