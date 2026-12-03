package com.uam.biblioteca.model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "libros")
public class Libro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(nullable = false, unique = true, length = 20)
    private String isbn;

    private Integer anioPublicacion;

    @Column(nullable = false)
    private int stockTotal;

    @Column(nullable = false)
    private int stockDisponible;

    /** Relación Muchos a Uno: muchos libros pertenecen a una categoría. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    /** Relación Muchos a Muchos: un libro tiene varios autores y un autor varios libros. */
    @ManyToMany
    @JoinTable(name = "libro_autor",
            joinColumns = @JoinColumn(name = "libro_id"),
            inverseJoinColumns = @JoinColumn(name = "autor_id"))
    private Set<Autor> autores = new HashSet<>();

    protected Libro() { }

    public Libro(String titulo, String isbn, Integer anioPublicacion, int stockTotal, Categoria categoria, Set<Autor> autores) {
        this.titulo = titulo;
        this.isbn = isbn;
        this.anioPublicacion = anioPublicacion;
        this.stockTotal = stockTotal;
        this.stockDisponible = stockTotal;
        this.categoria = categoria;
        this.autores = autores;
    }

    /** Regla de negocio: solo se presta si hay ejemplares disponibles. */
    public void prestarEjemplar() {
        if (stockDisponible <= 0) {
            throw new IllegalStateException("No hay ejemplares disponibles de \"" + titulo + "\"");
        }
        stockDisponible--;
    }

    public void devolverEjemplar() {
        if (stockDisponible < stockTotal) stockDisponible++;
    }

    /** Ajusta el stock total respetando los ejemplares que están prestados. */
    public void cambiarStockTotal(int nuevoTotal) {
        int prestados = stockTotal - stockDisponible;
        if (nuevoTotal < prestados) {
            throw new IllegalStateException("El stock total no puede ser menor a los " + prestados + " ejemplares prestados");
        }
        this.stockTotal = nuevoTotal;
        this.stockDisponible = nuevoTotal - prestados;
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public Integer getAnioPublicacion() { return anioPublicacion; }
    public void setAnioPublicacion(Integer anioPublicacion) { this.anioPublicacion = anioPublicacion; }
    public int getStockTotal() { return stockTotal; }
    public int getStockDisponible() { return stockDisponible; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public Set<Autor> getAutores() { return autores; }
    public void setAutores(Set<Autor> autores) { this.autores = autores; }
}
