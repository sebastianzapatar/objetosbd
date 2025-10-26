package com.auth.repository;

import com.auth.models.Book;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

public class BookRepository {

    private final EntityManager em;

    public BookRepository(EntityManager em) {
        this.em = em;
    }

    public Book save(Book b) {
        if (b.getId() == null) {
            em.persist(b);
            return b;
        } else {
            return em.merge(b);
        }
    }

    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(em.find(Book.class, id));
    }

    public List<Book> findAll() {
        return em.createQuery("SELECT b FROM Book b ORDER BY b.id", Book.class)
                .getResultList();
    }

    public List<Book> findByTitleContainingIgnoreCase(String q) {
        TypedQuery<Book> query = em.createQuery(
                "SELECT b FROM Book b WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :q, '%')) ORDER BY b.title",
                Book.class);
        query.setParameter("q", q == null ? "" : q);
        return query.getResultList();
    }

    public boolean deleteById(Long id) {
        Book b = em.find(Book.class, id);
        if (b == null) return false;
        em.remove(b);
        return true;
    }
}
