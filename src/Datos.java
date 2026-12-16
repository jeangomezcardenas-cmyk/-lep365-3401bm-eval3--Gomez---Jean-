import java.util.List;

public class Datos {
    public static List<Material> cargarMateriales() {
        return List.of(
                new Libro("LIB-001", "Cien años de soledad", 1967, 471, "Gabriel García Márquez", false),
                new Libro("LIB-002", "El amor en los tiempos del cólera", 1985, 368, "Gabriel García Márquez", true),
                new Libro("LIB-003", "Crónica de una muerte anunciada", 1981, 120, "Gabriel García Márquez", false),
                new Libro("LIB-004", "La casa de los espíritus", 1982, 433, "Isabel Allende", true),
                new Libro("LIB-005", "Eva Luna", 1987, 360, "Isabel Allende", true),
                new Libro("LIB-006", "Rayuela", 1963, 600, "Julio Cortázar", false),
                new Libro("LIB-007", "Ficciones", 1944, 174, "Jorge Luis Borges", true),
                new Libro("LIB-008", "El Aleph", 1949, 146, "Jorge Luis Borges", true),
                new Libro("LIB-009", "Pedagogía del oprimido", 1968, 240, "Paulo Freire", true),
                new Libro("LIB-010", "Los ríos profundos", 1958, 320, "José María Arguedas", true),
                new Revista("REV-001", "Revista Semana", 2024, 80, 1500, "Semanal"),
                new Revista("REV-002", "National Geographic", 2023, 120, 45, "Mensual"),
                new Revista("REV-003", "Muy Interesante", 2022, 100, 388, "Mensual"),
                new Revista("REV-004", "Revista Credencial", 2021, 90, 300, "Mensual"),
                new Revista("REV-005", "Ciencia Hoy", 2020, 70, 12, "Bimestral")
        );
    }

    public static List<Prestamo> cargarPrestamos() {
        return List.of(
                new Prestamo("1001", "Ana", "LIB-001", "2026-11-20"),
                new Prestamo("1001", "Ana", "LIB-004", "2026-11-25"),
                new Prestamo("1002", "Luis", "LIB-002", "2026-11-18"),
                new Prestamo("1002", "Luis", "LIB-006", "2026-11-22"),
                new Prestamo("1002", "Luis", "LIB-009", "2026-11-29"),
                new Prestamo("1003", "Marta", "LIB-003", "2026-11-19"),
                new Prestamo("1003", "Marta", "LIB-007", "2026-11-24"),
                new Prestamo("1003", "Marta", "LIB-008", "2026-11-28"),
                new Prestamo("1004", "Pedro", "LIB-005", "2026-11-26")
        );
    }
}