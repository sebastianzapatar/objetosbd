package com.auth.repository;

import com.auth.models.Author;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class AuthorRepository {
    private final EntityManager em;
    public AuthorRepository(EntityManager em) { this.em = em; }

    public Author save(Author a) {
        if (a.getId() == null) { em.persist(a); return a; }
        return em.merge(a);
    }

    public Optional<Author> findById(Long id) {
        return Optional.ofNullable(em.find(Author.class, id));
    }

    public List<Author> findAll() {
        return em.createQuery("SELECT a FROM Author a ORDER BY a.name", Author.class)
                .getResultList();
    }

    public List<Author> findByNameContainingIgnoreCase(String q) {
        return em.createQuery("""
        SELECT a FROM Author a
        WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :q, '%'))
        ORDER BY a.name
        """, Author.class)
                .setParameter("q", q == null ? "" : q)
                .getResultList();
    }

    /** Evita N+1: carga autores con sus libros en un solo query */
    public List<Author> findAllWithBooks() {
        return em.createQuery("""
        SELECT DISTINCT a FROM Author a
        LEFT JOIN FETCH a.books
        ORDER BY a.name
        """, Author.class).getResultList();
    }

    /** Estadísticas por autor (ejemplo: promedio de precio) */
    public List<Object[]> averagePricePerAuthor() {
        return em.createQuery("""
        SELECT a.name, AVG(b.price)
        FROM Author a JOIN a.books b
        GROUP BY a.name
        ORDER BY a.name
        """, Object[].class).getResultList();
    }
}
