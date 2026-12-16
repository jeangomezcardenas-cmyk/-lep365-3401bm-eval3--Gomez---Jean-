import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class PruebasPersistencia {
    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Path tempDir = Files.createTempDirectory("eval3-pruebas-");
        try {
            List<Material> originales = Datos.cargarMateriales();

            Path binFile = tempDir.resolve("biblioteca.bin");
            RepositorioBinario repoBin = new RepositorioBinario(binFile);
            repoBin.guardar(originales);
            List<Material> leidosBin = repoBin.cargar();
            assertEquals(originales.size(), leidosBin.size(), "round-trip binario tamaño");
            assertEquals(originales.getFirst().getCodigo(), leidosBin.getFirst().getCodigo(), "round-trip binario primer código");

            Path csvFile = tempDir.resolve("biblioteca.csv");
            RepositorioCsv repoCsv = new RepositorioCsv(csvFile);
            repoCsv.guardar(originales);
            List<Material> leidosCsv = repoCsv.cargar();
            assertEquals(originales.size(), leidosCsv.size(), "round-trip CSV tamaño");
            assertEquals(originales.get(10).getTitulo(), leidosCsv.get(10).getTitulo(), "round-trip CSV revista");

            Path inexistenteBin = tempDir.resolve("no-existe.bin");
            RepositorioBinario repoInexistente = new RepositorioBinario(inexistenteBin);
            assertEquals(0, repoInexistente.cargar().size(), "binario inexistente devuelve lista vacía");

            Path corruptoBin = tempDir.resolve("corrupto.bin");
            Files.writeString(corruptoBin, "contenido-binario-danado", StandardCharsets.UTF_8);
            Biblioteca bibFallback = new Biblioteca(List.of(), Datos.cargarPrestamos());
            String aviso = bibFallback.cargarDesdePersistencia(new RepositorioBinario(corruptoBin), repoCsv, corruptoBin);
            assertTrue(aviso.toLowerCase().contains("corrupto"), "aviso de binario corrupto");
            assertEquals(originales.size(), bibFallback.getMateriales().size(), "fallback a CSV");

            Path reporteFile = tempDir.resolve("reporte.txt");
            Reportes reportes = new Reportes(originales, Datos.cargarPrestamos());
            reportes.escribirReporteEnArchivo(reporteFile);
            assertTrue(Files.exists(reporteFile), "archivo de reporte creado");
            String contenidoReporte = Files.readString(reporteFile, StandardCharsets.UTF_8);
            assertTrue(contenidoReporte.contains("Total de páginas: 3692"), "reporte contiene total de páginas");

            assertTrue(contenidoReporte != null && ! contenidoReporte.isBlank(), "Reporte generado no vacio");
            assertTrue(contenidoReporte.contains("LIB-"), "Reporte contiene codigo de material");

            System.out.println("TODAS LAS PRUEBAS DE PERSISTENCIA Y REPORTES PASARON.");
        } finally {
            Files.walk(tempDir)
                    .sorted((a, b) -> b.compareTo(a))
                    .forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                        } catch (IOException ignored) {
                        }
                    });
        }
    }

    private static void assertEquals(Object esperado, Object actual, String prueba) {
        if (!esperado.equals(actual)) {
            throw new AssertionError(prueba + " -> esperado: " + esperado + ", actual: " + actual);
        }
    }

    private static void assertTrue(boolean condicion, String prueba) {
        if (!condicion) {
            throw new AssertionError(prueba + " -> falló");
        }
    }
}