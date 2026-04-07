package com.ucenfotec.biblioteca.config;

import com.ucenfotec.biblioteca.entity.Libro;
import com.ucenfotec.biblioteca.entity.Usuario;
import com.ucenfotec.biblioteca.enums.Categoria;
import com.ucenfotec.biblioteca.enums.Rol;
import com.ucenfotec.biblioteca.repository.LibroRepository;
import com.ucenfotec.biblioteca.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Crea datos iniciales al arrancar la aplicación:
 * - Un usuario ADMIN por defecto.
 * - 10 libros de ejemplo si la tabla está vacía.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final LibroRepository libroRepository;

    public DataInitializer(UsuarioRepository usuarioRepository, LibroRepository libroRepository) {
        this.usuarioRepository = usuarioRepository;
        this.libroRepository = libroRepository;
    }

    @Override
    public void run(String... args) {
        initAdmin();
        initLibros();
    }

    private void initAdmin() {
        if (!usuarioRepository.existsByCedula("0000000000")) {
            Usuario admin = new Usuario();
            admin.setNombre("Administrador");
            admin.setCedula("0000000000");
            admin.setEmail("admin@biblioteca.com");
            admin.setPassword("admin123");
            admin.setRol(Rol.ADMIN);
            usuarioRepository.save(admin);
            System.out.println(">>> Usuario ADMIN inicial creado exitosamente.");
        } else {
            System.out.println(">>> Usuario ADMIN ya existe, no se creó de nuevo.");
        }
    }

    private void initLibros() {
        List<Libro> candidatos = List.of(
            libro("El origen de las especies",        "Charles Darwin",           "9788437604947", 4, Categoria.CIENCIA),
            libro("Una breve historia del tiempo",    "Stephen Hawking",          "9788423687001", 3, Categoria.CIENCIA),
            libro("El cosmos",                        "Carl Sagan",               "9788467227638", 5, Categoria.CIENCIA),
            libro("Cien años de soledad",             "Gabriel García Márquez",   "9788439720778", 6, Categoria.LITERATURA),
            libro("Don Quijote de la Mancha",         "Miguel de Cervantes",      "9788437604060", 2, Categoria.LITERATURA),
            libro("El principito",                    "Antoine de Saint-Exupéry", "9788426132897", 8, Categoria.LITERATURA),
            libro("Sapiens: De animales a dioses",    "Yuval Noah Harari",        "9788499422916", 5, Categoria.HISTORIA),
            libro("El arte de la guerra",             "Sun Tzu",                  "9788447350847", 4, Categoria.HISTORIA),
            libro("Clean Code",                       "Robert C. Martin",         "9780132350884", 3, Categoria.TECNOLOGIA),
            libro("The Pragmatic Programmer",         "David Thomas y Andrew Hunt","9780135957059", 3, Categoria.TECNOLOGIA)
        );

        List<Libro> nuevos = candidatos.stream()
                .filter(l -> !libroRepository.existsByIsbn(l.getIsbn()))
                .toList();

        if (nuevos.isEmpty()) {
            System.out.println(">>> Todos los libros de ejemplo ya existen en la BD.");
        } else {
            libroRepository.saveAll(nuevos);
            System.out.println(">>> " + nuevos.size() + " libro(s) de ejemplo insertados exitosamente.");
        }
    }

    private Libro libro(String titulo, String autor, String isbn, int cantidad, Categoria categoria) {
        Libro libro = new Libro();
        libro.setTitulo(titulo);
        libro.setAutor(autor);
        libro.setIsbn(isbn);
        libro.setCantidadDisponible(cantidad);
        libro.setCategoria(categoria);
        return libro;
    }
}
