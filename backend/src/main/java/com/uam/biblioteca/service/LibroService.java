package com.uam.biblioteca.service;

import com.uam.biblioteca.dto.LibroDtos.LibroRequest;
import com.uam.biblioteca.dto.LibroDtos.LibroResponse;
import com.uam.biblioteca.dto.PaginaResponse;
import com.uam.biblioteca.exception.RecursoNoEncontradoException;
import com.uam.biblioteca.exception.ReglaNegocioException;
import com.uam.biblioteca.model.Autor;
import com.uam.biblioteca.model.Libro;
import com.uam.biblioteca.repository.AutorRepository;
import com.uam.biblioteca.repository.LibroRepository;
import com.uam.biblioteca.repository.PrestamoRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class LibroService {

    private final LibroRepository repo;
    private final AutorRepository autorRepo;
    private final CategoriaService categoriaService;
    private final PrestamoRepository prestamoRepo;

    public LibroService(LibroRepository repo, AutorRepository autorRepo,
                        CategoriaService categoriaService, PrestamoRepository prestamoRepo) {
        this.repo = repo;
        this.autorRepo = autorRepo;
        this.categoriaService = categoriaService;
        this.prestamoRepo = prestamoRepo;
    }

    @Transactional(readOnly = true)
    public PaginaResponse<LibroResponse> buscar(String titulo, Long categoriaId, boolean soloDisponibles, Pageable pageable) {
        String filtro = (titulo == null || titulo.isBlank()) ? null : titulo.trim();
        return PaginaResponse.de(repo.buscar(filtro, categoriaId, soloDisponibles, pageable).map(Mapper::libro));
    }

    @Transactional(readOnly = true)
    public LibroResponse obtener(Long id) {
        return Mapper.libro(buscarEntidad(id));
    }

    @Transactional
    public LibroResponse crear(LibroRequest req) {
        if (repo.existsByIsbn(req.isbn())) {
            throw new ReglaNegocioException("Ya existe un libro con el ISBN " + req.isbn());
        }
        Libro libro = new Libro(req.titulo().trim(), req.isbn(), req.anioPublicacion(), req.stockTotal(),
                categoriaService.buscar(req.categoriaId()), autores(req.autoresIds()));
        return Mapper.libro(repo.save(libro));
    }

    @Transactional
    public LibroResponse actualizar(Long id, LibroRequest req) {
        Libro libro = buscarEntidad(id);
        if (!libro.getIsbn().equals(req.isbn()) && repo.existsByIsbn(req.isbn())) {
            throw new ReglaNegocioException("Ya existe un libro con el ISBN " + req.isbn());
        }
        libro.setTitulo(req.titulo().trim());
        libro.setIsbn(req.isbn());
        libro.setAnioPublicacion(req.anioPublicacion());
        libro.cambiarStockTotal(req.stockTotal());
        libro.setCategoria(categoriaService.buscar(req.categoriaId()));
        libro.setAutores(autores(req.autoresIds()));
        return Mapper.libro(libro);
    }

    @Transactional
    public void eliminar(Long id) {
        Libro libro = buscarEntidad(id);
        if (prestamoRepo.existsByLibroId(id)) {
            throw new ReglaNegocioException("No se puede eliminar: el libro tiene préstamos registrados");
        }
        repo.delete(libro);
    }

    Libro buscarEntidad(Long id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Libro " + id + " no encontrado"));
    }

    private Set<Autor> autores(Set<Long> ids) {
        List<Autor> encontrados = autorRepo.findAllById(ids);
        if (encontrados.size() != ids.size()) {
            throw new RecursoNoEncontradoException("Uno o más autores no existen");
        }
        return new HashSet<>(encontrados);
    }
}
