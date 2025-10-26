package com.auth;

import com.auth.models.Author;
import com.auth.models.Book;
import com.auth.service.LibraryService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("examplePU");
        EntityManager em = emf.createEntityManager();
        LibraryService svc = new LibraryService(em);

        seedIfEmpty(svc);

        boolean running = true;
        while (running) {
            switch (menuPrincipal()) {
                case 1 -> menuAutores(svc);
                case 2 -> menuLibros(svc);
                case 0 -> running = false;
                default -> msg("Opción inválida");
            }
        }

        sc.close();
        em.close();
        emf.close();
        System.out.println("Bye!");
    }

    /* ========================= MENÚS ========================= */

    private static int menuPrincipal() {
        System.out.println("""
      \n========== LIBRARY ==========
      1) Autores
      2) Libros
      0) Salir
      ---------------------------
      """);
        return readInt("Elige opción: ");
    }

    private static void menuAutores(LibraryService svc) {
        boolean back = false;
        while (!back) {
            System.out.println("""
        \n------ Autores ------
        1) Crear autor
        2) Listar autores
        3) Listar autores con sus libros
        4) Buscar autores por nombre (contiene)
        5) Promedio de precio por autor
        0) Volver
        --------------------
        """);
            int op = readInt("Elige opción: ");
            try {
                switch (op) {
                    case 1 -> crearAutorFlow(svc);
                    case 2 -> listarAutores(svc);
                    case 3 -> listarAutoresConLibros(svc);
                    case 4 -> buscarAutoresPorNombre(svc);
                    case 5 -> promedioPrecioPorAutor(svc);
                    case 0 -> back = true;
                    default -> msg("Opción inválida");
                }
            } catch (Exception ex) {
                err(ex);
            }
        }
    }

    private static void menuLibros(LibraryService svc) {
        boolean back = false;
        while (!back) {
            System.out.println("""
        \n------ Libros ------
        1) Insertar libro (asociado a Autor)
        2) Listar libros (con autor)
        3) Buscar por título (contiene)
        4) Listar libros por nombre de autor (contiene)
        5) Listar libros por ID de autor
        6) Actualizar título de libro por ID
        7) Eliminar libro por ID
        0) Volver
        -------------------
        """);
            int op = readInt("Elige opción: ");
            try {
                switch (op) {
                    case 1 -> insertarLibroFlow(svc);
                    case 2 -> listarLibros(svc);
                    case 3 -> buscarLibrosPorTitulo(svc);
                    case 4 -> listarLibrosPorAutorNombre(svc);
                    case 5 -> listarLibrosPorAutorId(svc);
                    case 6 -> actualizarTituloLibroFlow(svc);
                    case 7 -> eliminarLibroFlow(svc);
                    case 0 -> back = true;
                    default -> msg("Opción inválida");
                }
            } catch (Exception ex) {
                err(ex);
            }
        }
    }

    /* ========================= FLOWS AUTOR ========================= */

    private static void crearAutorFlow(LibraryService svc) {
        String name = readLine("Nombre del autor: ");
        String email = readLine("Email (opcional, Enter para omitir): ");
        Author a = svc.createAuthor(name, email.isBlank() ? null : email);
        msg("Autor creado: " + a.getId() + " - " + a.getName());
    }

    private static void listarAutores(LibraryService svc) {
        List<Author> list = svc.listAuthors();
        if (list.isEmpty()) msg("(sin autores)");
        else list.forEach(a -> System.out.println(a.getId() + " | " + a.getName() + (a.getEmail() != null ? " <" + a.getEmail() + ">" : "")));
    }

    private static void listarAutoresConLibros(LibraryService svc) {
        List<Author> list = svc.listAuthorsWithBooks();
        if (list.isEmpty()) {
            msg("(sin autores)");
            return;
        }
        list.forEach(a -> {
            System.out.println("- " + a.getId() + " | " + a.getName());
            if (a.getBooks().isEmpty()) {
                System.out.println("   (sin libros)");
            } else {
                a.getBooks().forEach(b ->
                        System.out.println("   • " + b.getId() + " | " + b.getTitle() + " (" + b.getYear() + ") $" + b.getPrice())
                );
            }
        });
    }

    private static void buscarAutoresPorNombre(LibraryService svc) {
        String q = readLine("Texto a buscar: ");
        List<Author> list = svc.searchAuthors(q);
        if (list.isEmpty()) msg("(sin resultados)");
        else list.forEach(a -> System.out.println(a.getId() + " | " + a.getName()));
    }

    private static void promedioPrecioPorAutor(LibraryService svc) {
        var rows = svc.avgPricePerAuthor();
        if (rows.isEmpty()) {
            msg("(sin datos)");
            return;
        }
        rows.forEach(r -> System.out.println(r[0] + " → promedio $" + r[1]));
    }

    /* ========================= FLOWS LIBRO ========================= */

    private static void insertarLibroFlow(LibraryService svc) {
        Long authorId = readLong("ID de autor: ");
        String title = readLine("Título del libro: ");
        int year = readInt("Año de publicación: ");
        BigDecimal price = readBigDecimal("Precio (ej: 120.00): ");
        Book b = svc.addBookToAuthor(authorId, title, year, price);
        msg("Libro creado: " + b.getId() + " | " + b.getTitle());
    }

    private static void listarLibros(LibraryService svc) {
        List<Book> list = svc.listBooks();
        if (list.isEmpty()) msg("(sin libros)");
        else list.forEach(b ->
                System.out.println(b.getId() + " | " + b.getTitle() + " (" + b.getYear() + ") - " +
                        b.getAuthor().getName() + " $" + b.getPrice()));
    }

    private static void buscarLibrosPorTitulo(LibraryService svc) {
        String q = readLine("Texto en título: ");
        List<Book> list = svc.searchBooksByTitle(q);
        if (list.isEmpty()) msg("(sin resultados)");
        else list.forEach(b ->
                System.out.println(b.getId() + " | " + b.getTitle() + " (" + b.getYear() + ") - " +
                        b.getAuthor().getName() + " $" + b.getPrice()));
    }

    private static void listarLibrosPorAutorNombre(LibraryService svc) {
        String name = readLine("Nombre de autor (contiene): ");
        List<Book> list = svc.listBooksByAuthorName(name);
        if (list.isEmpty()) msg("(sin resultados)");
        else list.forEach(b ->
                System.out.println(b.getId() + " | " + b.getTitle() + " (" + b.getYear() + ") - " +
                        b.getAuthor().getName() + " $" + b.getPrice()));
    }

    private static void listarLibrosPorAutorId(LibraryService svc) {
        Long id = readLong("ID de autor: ");
        List<Book> list = svc.listBooksByAuthorId(id);
        if (list.isEmpty()) msg("(sin resultados)");
        else list.forEach(b ->
                System.out.println(b.getId() + " | " + b.getTitle() + " (" + b.getYear() + ") - " +
                        b.getAuthor().getName() + " $" + b.getPrice()));
    }

    private static void actualizarTituloLibroFlow(LibraryService svc) {
        Long id = readLong("ID de libro: ");
        String t = readLine("Nuevo título: ");
        System.out.println("ensayo");
    }

    private static void eliminarLibroFlow(LibraryService svc) {
        Long id = readLong("ID de libro a eliminar: ");
        boolean ok = svc.deleteBook(id);
        msg(ok ? "Eliminado." : "No existe ese ID.");
    }

    /* ========================= SEED Y UTILIDADES ========================= */

    private static void seedIfEmpty(LibraryService svc) {
        if (!svc.listAuthors().isEmpty()) return;

        var a1 = svc.createAuthor("Robert C. Martin", "unclebob@example.com");
        var a2 = svc.createAuthor("Joshua Bloch", "jb@example.com");
        svc.addBookToAuthor(a1.getId(), "Clean Code", 2008, new BigDecimal("120.00"));
        svc.addBookToAuthor(a1.getId(), "Clean Architecture", 2017, new BigDecimal("140.00"));
        svc.addBookToAuthor(a2.getId(), "Effective Java", 2018, new BigDecimal("150.00"));
    }

    private static void msg(String s) { System.out.println(s); }
    private static void err(Exception ex) { System.out.println("Error: " + ex.getMessage()); }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }
    private static int readInt(String prompt) {
        while (true) {
            try { return Integer.parseInt(readLine(prompt)); }
            catch (NumberFormatException e) { System.out.println("Ingrese un número entero válido."); }
        }
    }
    private static long readLong(String prompt) {
        while (true) {
            try { return Long.parseLong(readLine(prompt)); }
            catch (NumberFormatException e) { System.out.println("Ingrese un número entero válido."); }
        }
    }
    private static BigDecimal readBigDecimal(String prompt) {
        while (true) {
            try { return new BigDecimal(readLine(prompt)); }
            catch (NumberFormatException e) { System.out.println("Ingrese un número decimal válido (ej: 120.00)."); }
        }
    }
}
