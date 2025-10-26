package com.auth.models;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "authors")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Author {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120, unique = true)
    private String name;

    @Column(length = 150)
    private String email;

    @Builder.Default
    @OneToMany(
            mappedBy = "author",
            cascade = CascadeType.ALL,     // persiste/merge/borrado en cascada
            orphanRemoval = true           // si quitas un libro de la lista, se borra
    )
    private List<Book> books = new ArrayList<>();

    // helpers para mantener la relación bidireccional coherente
    public void addBook(Book b) {
        books.add(b);
        b.setAuthor(this);
    }
    public void removeBook(Book b) {
        books.remove(b);
        b.setAuthor(null);
    }
}
