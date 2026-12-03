package com.uam.biblioteca.service;

import com.uam.biblioteca.dto.AutorDtos.AutorRequest;
import com.uam.biblioteca.dto.AutorDtos.AutorResponse;
import com.uam.biblioteca.exception.RecursoNoEncontradoException;
import com.uam.biblioteca.exception.ReglaNegocioException;
import com.uam.biblioteca.model.Autor;
import com.uam.biblioteca.repository.AutorRepository;
import com.uam.biblioteca.repository.LibroRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AutorService {

    private final AutorRepository repo;
    private final LibroRepository libroRepo;

    public AutorService(AutorRepository repo, LibroRepository libroRepo) {
        this.repo = repo;
        this.libroRepo = libroRepo;
    }

    @Transactional(readOnly = true)
    public List<AutorResponse> listar() {
        return repo.findAll(Sort.by("nombre")).stream().map(Mapper::autor).toList();
    }

    @Transactional(readOnly = true)
    public AutorResponse obtener(Long id) {
        return Mapper.autor(buscar(id));
    }

    @Transactional
    public AutorResponse crear(AutorRequest req) {
        return Mapper.autor(repo.save(new Autor(req.nombre().trim(), req.nacionalidad())));
    }

    @Transactional
    public AutorResponse actualizar(Long id, AutorRequest req) {
        Autor a = buscar(id);
        a.setNombre(req.nombre().trim());
        a.setNacionalidad(req.nacionalidad());
        return Mapper.autor(a);
    }

    @Transactional
    public void eliminar(Long id) {
        Autor a = buscar(id);
        if (libroRepo.existsByAutoresId(id)) {
            throw new ReglaNegocioException("No se puede eliminar: el autor tiene libros asociados");
        }
        repo.delete(a);
    }

    Autor buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Autor " + id + " no encontrado"));
    }
}
