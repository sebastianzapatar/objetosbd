package com.auth.service;

import com.auth.models.Author;
import com.auth.models.Book;
import com.auth.repository.AuthorRepository;
import com.auth.repository.BookRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class LibraryService {
    private final EntityManager em;
    private final AuthorRepository authors;
    private final BookRepository books;

    public LibraryService(EntityManager em) {
        this.em = em;
        this.authors = new AuthorRepository(em);
        this.books = new BookRepository(em);
    }

    /* ==================== AUTOR ==================== */

    public Author createAuthor(String name, String email) {
        EntityTransaction tx = em.getTransaction(); tx.begin();
        try {
            Author a = Author.builder().name(name).email(email).build();
            authors.save(a);
            tx.commit();
            return a;
        } catch (RuntimeException ex) { tx.rollback(); throw ex; }
    }

    public List<Author> listAuthors() { return authors.findAll(); }

    public List<Author> listAuthorsWithBooks() { return authors.findAllWithBooks(); }

    public List<Author> searchAuthors(String q) { return authors.findByNameContainingIgnoreCase(q); }

    public List<Object[]> avgPricePerAuthor() { return authors.averagePricePerAuthor(); }

    /* ==================== LIBRO ==================== */

    public Book addBookToAuthor(Long authorId, String title, int year, BigDecimal price) {
        EntityTransaction tx = em.getTransaction(); tx.begin();
        try {
            Author a = authors.findById(authorId)
                    .orElseThrow(() -> new IllegalArgumentException("Autor no existe: " + authorId));
            Book b = Book.builder()
                    .title(title)
                    .year(year)
                    .price(price)
                    .author(a)
                    .authorName(a.getName())  // si mantienes la redundancia; quítalo si no lo usas
                    .build();
            a.addBook(b);                 // mantiene consistencia bidireccional
            books.save(b);                // persist cascada también funcionaría, pero es explícito
            tx.commit();
            return b;
        } catch (RuntimeException ex) { tx.rollback(); throw ex; }
    }

    public List<Book> listBooks() { return books.findAll(); }

    public List<Book> searchBooksByTitle(String q) { return books.findByTitleContainingIgnoreCase(q); }

    public List<Book> listBooksByAuthorName(String authorName) { return books.findByAuthorName(authorName); }

    public List<Book> listBooksByAuthorId(Long authorId) { return books.findByAuthorId(authorId); }

    public boolean deleteBook(Long id) {
        EntityTransaction tx = em.getTransaction(); tx.begin();
        try {
            boolean ok = books.deleteById(id);
            tx.commit();
            return ok;
        } catch (RuntimeException ex) { tx.rollback(); throw ex; }
    }
}
