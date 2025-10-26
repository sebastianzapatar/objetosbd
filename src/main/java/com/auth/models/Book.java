package com.auth.models;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "books")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column( length = 100)
    private String authorName; // opcional si quieres redundar para búsquedas; si no, quítalo

    @Column( precision = 38, scale = 2)
    private BigDecimal price;

    // ⚠️ 'year' es palabra reservada en H2 — mapeamos como 'pub_year'
    @Column(name = "pub_year")
    private Integer year;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    @ToString.Exclude
    private Author author;
}

