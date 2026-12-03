package com.uam.biblioteca.service;

import com.uam.biblioteca.dto.CategoriaDtos.CategoriaRequest;
import com.uam.biblioteca.dto.CategoriaDtos.CategoriaResponse;
import com.uam.biblioteca.exception.RecursoNoEncontradoException;
import com.uam.biblioteca.exception.ReglaNegocioException;
import com.uam.biblioteca.model.Categoria;
import com.uam.biblioteca.repository.CategoriaRepository;
import com.uam.biblioteca.repository.LibroRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    public static final String CACHE = "categorias";

    private final CategoriaRepository repo;
    private final LibroRepository libroRepo;

    public CategoriaService(CategoriaRepository repo, LibroRepository libroRepo) {
        this.repo = repo;
        this.libroRepo = libroRepo;
    }

    /** El catálogo de categorías cambia poco: se guarda en caché y se invalida al modificarlo. */
    @Cacheable(CACHE)
    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return repo.findAll(Sort.by("nombre")).stream().map(Mapper::categoria).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponse obtener(Long id) {
        return Mapper.categoria(buscar(id));
    }

    @CacheEvict(value = CACHE, allEntries = true)
    @Transactional
    public CategoriaResponse crear(CategoriaRequest req) {
        if (repo.existsByNombreIgnoreCase(req.nombre().trim())) {
            throw new ReglaNegocioException("Ya existe una categoría con ese nombre");
        }
        return Mapper.categoria(repo.save(new Categoria(req.nombre().trim(), req.descripcion())));
    }

    @CacheEvict(value = CACHE, allEntries = true)
    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest req) {
        Categoria c = buscar(id);
        if (!c.getNombre().equalsIgnoreCase(req.nombre().trim()) && repo.existsByNombreIgnoreCase(req.nombre().trim())) {
            throw new ReglaNegocioException("Ya existe una categoría con ese nombre");
        }
        c.setNombre(req.nombre().trim());
        c.setDescripcion(req.descripcion());
        return Mapper.categoria(c);
    }

    @CacheEvict(value = CACHE, allEntries = true)
    @Transactional
    public void eliminar(Long id) {
        Categoria c = buscar(id);
        if (libroRepo.existsByCategoriaId(id)) {
            throw new ReglaNegocioException("No se puede eliminar: la categoría tiene libros asociados");
        }
        repo.delete(c);
    }

    Categoria buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Categoría " + id + " no encontrada"));
    }
}
