package com.uam.biblioteca.repository;

import com.uam.biblioteca.model.Libro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    /** Búsqueda paginada con filtros opcionales. El EntityGraph evita el problema N+1. */
    @EntityGraph(attributePaths = {"categoria", "autores"})
    @Query("""
            SELECT l FROM Libro l
            WHERE (:titulo IS NULL OR LOWER(l.titulo) LIKE LOWER(CONCAT('%', CAST(:titulo AS string), '%')))
              AND (:categoriaId IS NULL OR l.categoria.id = :categoriaId)
              AND (:soloDisponibles = false OR l.stockDisponible > 0)
            """)
    Page<Libro> buscar(@Param("titulo") String titulo,
                       @Param("categoriaId") Long categoriaId,
                       @Param("soloDisponibles") boolean soloDisponibles,
                       Pageable pageable);

    boolean existsByIsbn(String isbn);
    boolean existsByCategoriaId(Long categoriaId);
    boolean existsByAutoresId(Long autorId);
}
