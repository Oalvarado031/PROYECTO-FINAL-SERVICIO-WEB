package com.uam.biblioteca.config;

import com.uam.biblioteca.model.*;
import com.uam.biblioteca.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/** Datos de prueba para desarrollo. Solo se cargan si la base está vacía. */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UsuarioRepository usuarios;
    private final CategoriaRepository categorias;
    private final AutorRepository autores;
    private final LibroRepository libros;
    private final PasswordEncoder encoder;

    public DataSeeder(UsuarioRepository usuarios, CategoriaRepository categorias, AutorRepository autores,
                      LibroRepository libros, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.categorias = categorias;
        this.autores = autores;
        this.libros = libros;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarios.count() == 0) {
            usuarios.save(new Usuario("admin", encoder.encode("Admin123!"), "Administrador Biblioteca", "admin@biblioteca.test", Rol.ADMIN));
            usuarios.save(new Usuario("lector", encoder.encode("Lector123!"), "Lector de Prueba", "lector@biblioteca.test", Rol.LECTOR));
            log.info("Usuarios de prueba creados (admin / lector)");
        }
        if (libros.count() == 0) {
            Categoria novela = categorias.save(new Categoria("Novela", "Narrativa de ficción"));
            Categoria prog = categorias.save(new Categoria("Programación", "Desarrollo de software"));
            Categoria poesia = categorias.save(new Categoria("Poesía", "Obras en verso"));

            Autor garcia = autores.save(new Autor("Gabriel García Márquez", "Colombiana"));
            Autor dario = autores.save(new Autor("Rubén Darío", "Nicaragüense"));
            Autor belli = autores.save(new Autor("Gioconda Belli", "Nicaragüense"));
            Autor martin = autores.save(new Autor("Robert C. Martin", "Estadounidense"));
            Autor fowler = autores.save(new Autor("Martin Fowler", "Británica"));
            Autor beck = autores.save(new Autor("Kent Beck", "Estadounidense"));

            libros.save(new Libro("Cien años de soledad", "978-0307474728", 1967, 3, novela, Set.of(garcia)));
            libros.save(new Libro("El amor en los tiempos del cólera", "978-0307387264", 1985, 2, novela, Set.of(garcia)));
            libros.save(new Libro("La mujer habitada", "978-8432206425", 1988, 2, novela, Set.of(belli)));
            libros.save(new Libro("Azul", "978-8467037742", 1888, 1, poesia, Set.of(dario)));
            libros.save(new Libro("Cantos de vida y esperanza", "978-8437604510", 1905, 2, poesia, Set.of(dario)));
            libros.save(new Libro("Clean Code", "978-0132350884", 2008, 4, prog, Set.of(martin)));
            libros.save(new Libro("Refactoring", "978-0134757599", 2018, 2, prog, Set.of(fowler, beck)));
            libros.save(new Libro("Test Driven Development", "978-0321146533", 2002, 1, prog, Set.of(beck)));
            log.info("Catálogo de prueba creado");
        }
    }
}
