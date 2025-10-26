package com.auth;

import com.auth.models.Book;
import com.auth.service.BookService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Library Console (JPA) ===");

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("examplePU");
        EntityManager em = emf.createEntityManager();
        BookService service = new BookService(em);

        // Semilla básica si no hay datos
        if (service.findAll().isEmpty()) {
            service.create("Clean Code");
            service.create("Effective Java");
            service.create("Domain-Driven Design");
        }

        var sc = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\nMenú:");
            System.out.println("1) Listar libros");
            System.out.println("2) Buscar por título");
            System.out.println("3) Insertar libro");
            System.out.println("4) Actualizar título por ID");
            System.out.println("5) Eliminar por ID");
            System.out.println("0) Salir");
            System.out.print("Opción: ");
            String opt = sc.nextLine().trim();

            try {
                switch (opt) {
                    case "1" -> {
                        List<Book> all = service.findAll();
                        if (all.isEmpty()) System.out.println("(sin resultados)");
                        else all.forEach(System.out::println);
                    }
                    case "2" -> {
                        System.out.print("Título a buscar (contiene): ");
                        String q = sc.nextLine();
                        var r = service.searchByTitle(q);
                        if (r.isEmpty()) System.out.println("(sin resultados)");
                        else r.forEach(System.out::println);
                    }
                    case "3" -> {
                        System.out.print("Título: ");
                        String title = sc.nextLine();
                        Book created = service.create(title);
                        System.out.println("Creado: " + created);
                    }
                    case "4" -> {
                        System.out.print("ID: ");
                        Long id = Long.parseLong(sc.nextLine().trim());
                        System.out.print("Nuevo título: ");
                        String t = sc.nextLine().trim();
                        var updated = service.updateTitle(id, t);
                        System.out.println(updated.map(b -> "Actualizado: " + b)
                                .orElse("No existe el ID " + id));
                    }
                    case "5" -> {
                        System.out.print("ID: ");
                        Long id = Long.parseLong(sc.nextLine().trim());
                        boolean ok = service.delete(id);
                        System.out.println(ok ? "Eliminado." : "No existe el ID.");
                    }
                    case "0" -> running = false;
                    default -> System.out.println("Opción inválida.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        sc.close();
        em.close();
        emf.close();
        System.out.println("Bye!");
    }
}
