import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Path RUTA_CSV = Path.of("datos", "biblioteca.csv");
    private static final Path RUTA_BIN = Path.of("datos", "biblioteca.bin");
    private static final Path RUTA_REPORTE = Path.of("datos", "reporte.txt");
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        RepositorioCsv repoCsv = new RepositorioCsv(RUTA_CSV);
        RepositorioBinario repoBin = new RepositorioBinario(RUTA_BIN);
        Biblioteca biblioteca = new Biblioteca(List.of(), Datos.cargarPrestamos());

        try {
            if (!RUTA_CSV.toFile().exists()) {
                repoCsv.guardar(Datos.cargarMateriales());
            }
            String mensajeCarga = biblioteca.cargarDesdePersistencia(repoBin, repoCsv, RUTA_BIN);
            System.out.println(mensajeCarga);
        } catch (IOException e) {
            System.out.println("Error al inicializar la persistencia: " + e.getMessage());
        }

        int opcion;
        do {
            System.out.println("==== PERSISTENCIA Y REPORTES LEP365 ====");
            System.out.println("1. Listar materiales");
            System.out.println("2. Registrar libro");
            System.out.println("3. Guardar (binario atómico)");
            System.out.println("4. Exportar CSV");
            System.out.println("5. Generar reporte (datos/reporte.txt)");
            System.out.println("6. Ver resumen y top autores");
            System.out.println("0. Salir");
            opcion = leerEntero("Seleccione una opción: ");

            switch (opcion) {
                case 1 -> biblioteca.getMateriales().forEach(m -> System.out.println(m.ficha()));
                case 2 -> registrarLibro(biblioteca);
                case 3 -> {
                    try {
                        repoBin.guardar(biblioteca.getMateriales());
                        System.out.println("Guardado binario atómico realizado en " + RUTA_BIN);
                    } catch (IOException e) {
                        System.out.println("Error al guardar binario: " + e.getMessage());
                    }
                }
                case 4 -> {
                    try {
                        repoCsv.guardar(biblioteca.getMateriales());
                        System.out.println("CSV exportado en " + RUTA_CSV);
                    } catch (IOException e) {
                        System.out.println("Error al exportar CSV: " + e.getMessage());
                    }
                }
                case 5 -> {
                    try {
                        Reportes reportes = new Reportes(biblioteca.getMateriales(), biblioteca.getPrestamos());
                        reportes.escribirReporteEnArchivo(RUTA_REPORTE);
                        System.out.println("Reporte generado en " + RUTA_REPORTE);
                    } catch (IOException e) {
                        System.out.println("Error al generar reporte: " + e.getMessage());
                    }
                }
                case 6 -> {
                    Reportes reportes = new Reportes(biblioteca.getMateriales(), biblioteca.getPrestamos());
                    ResumenDisponibilidad r = reportes.resumenDisponibilidad();
                    System.out.printf("Disponibles: %d | Prestados: %d | No prestables: %d | %.1f%% prestados%n",
                            r.disponibles(), r.prestados(), r.noPrestables(), r.porcentajePrestados());
                    reportes.topAutores(3).forEach(a -> System.out.printf("Autor: %s (%d)%n", a.autor(), a.cantidad()));
                }
                case 0 -> System.out.println("Saliendo...");
                default -> System.out.println("Opción inválida.");
            }
            System.out.println();
        } while (opcion != 0);
        scanner.close();
    }

    private static void registrarLibro(Biblioteca biblioteca) {
        String codigo = leerTexto("Código: ");
        String titulo = leerTexto("Título: ");
        int anio = leerEntero("Año: ");
        int paginas = leerEntero("Páginas: ");
        String autor = leerTexto("Autor: ");
        if (biblioteca.registrar(new Libro(codigo, titulo, anio, paginas, autor, true))) {
            System.out.println("Libro registrado.");
        } else {
            System.out.println("No se pudo registrar (código duplicado o datos inválidos).");
        }
    }

    private static int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número entero válido.");
            }
        }
    }

    private static String leerTexto(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = scanner.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("El campo no puede estar vacío.");
        }
    }
}