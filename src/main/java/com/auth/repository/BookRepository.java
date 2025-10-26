package com.auth.repository;

import com.auth.models.Book;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class BookRepository {
    private final EntityManager em;
    public BookRepository(EntityManager em) { this.em = em; }

    public Book save(Book b) {
        if (b.getId() == null) { em.persist(b); return b; }
        return em.merge(b);
    }

    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(em.find(Book.class, id));
    }

    public List<Book> findAll() {
        return em.createQuery("""
        SELECT b FROM Book b
        JOIN FETCH b.author
        ORDER BY b.id
        """, Book.class).getResultList();
    }

    public List<Book> findByTitleContainingIgnoreCase(String q) {
        return em.createQuery("""
        SELECT b FROM Book b
        JOIN FETCH b.author
        WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :q, '%'))
        ORDER BY b.title
        """, Book.class)
                .setParameter("q", q == null ? "" : q)
                .getResultList();
    }

    public List<Book> findByAuthorName(String authorName) {
        return em.createQuery("""
        SELECT b FROM Book b
        JOIN FETCH b.author a
        WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :name, '%'))
        ORDER BY b.title
        """, Book.class)
                .setParameter("name", authorName == null ? "" : authorName)
                .getResultList();
    }

    public List<Book> findByAuthorId(Long authorId) {
        return em.createQuery("""
        SELECT b FROM Book b
        JOIN FETCH b.author a
        WHERE a.id = :id
        ORDER BY b.title
        """, Book.class)
                .setParameter("id", authorId)
                .getResultList();
    }

    public boolean deleteById(Long id) {
        Book b = em.find(Book.class, id);
        if (b == null) return false;
        em.remove(b);
        return true;
    }
}
