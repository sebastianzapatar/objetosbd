package com.auth.service;

import com.auth.models.Book;
import com.auth.repository.BookRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;
import java.util.Optional;

public class BookService {

    private final EntityManager em;
    private final BookRepository repo;

    public BookService(EntityManager em) {
        this.em = em;
        this.repo = new BookRepository(em);
    }

    // Crea un libro (inserta)
    public Book create(String title) {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        try {
            Book b = Book.builder().title(title).build();
            repo.save(b);
            tx.commit();
            return b;
        } catch (RuntimeException ex) {
            tx.rollback();
            throw ex;
        }
    }

    // Actualiza el título de un libro por id
    public Optional<Book> updateTitle(Long id, String newTitle) {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        try {
            Optional<Book> opt = repo.findById(id);
            if (opt.isPresent()) {
                Book b = opt.get();
                b.setTitle(newTitle);
                repo.save(b); // merge
                tx.commit();
                return Optional.of(b);
            } else {
                tx.commit(); // nada que actualizar
                return Optional.empty();
            }
        } catch (RuntimeException ex) {
            tx.rollback();
            throw ex;
        }
    }

    // Elimina por id
    public boolean delete(Long id) {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        try {
            boolean ok = repo.deleteById(id);
            tx.commit();
            return ok;
        } catch (RuntimeException ex) {
            tx.rollback();
            throw ex;
        }
    }

    // Consultas (solo lectura, sin transacción explícita)
    public Optional<Book> findById(Long id) { return repo.findById(id); }
    public List<Book> findAll() { return repo.findAll(); }
    public List<Book> searchByTitle(String q) { return repo.findByTitleContainingIgnoreCase(q); }
}
