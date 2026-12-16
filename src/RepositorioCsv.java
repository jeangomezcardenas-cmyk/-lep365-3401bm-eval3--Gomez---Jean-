import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class RepositorioCsv implements Repositorio {
    private static final String CABECERA = "tipo;codigo;titulo;anio;paginas;campo6;campo7";
    private final Path archivo;

    public RepositorioCsv(Path archivo) {
        if (archivo == null) {
            throw new IllegalArgumentException("La ruta del archivo CSV no puede ser nula.");
        }
        this.archivo = archivo;
    }

    @Override
    public List<Material> cargar() throws IOException {
        if (Files.notExists(archivo)) {
            return new ArrayList<>();
        }
        List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        List<Material> materiales = new ArrayList<>();
        for (int i = 0; i < lineas.size(); i++) {
            String linea = lineas.get(i).trim();
            if (linea.isEmpty() || (i == 0 && linea.equalsIgnoreCase(CABECERA))) {
                continue;
            }
            materiales.add(parsearLinea(linea, i + 1));
        }
        return materiales;
    }

    @Override
    public void guardar(List<Material> materiales) throws IOException {
        Path padre = archivo.toAbsolutePath().getParent();
        if (padre != null) {
            Files.createDirectories(padre);
        }
        Path temporal = Files.createTempFile(padre != null ? padre : Path.of("."), "biblioteca-csv-", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temporal, StandardCharsets.UTF_8)) {
                writer.write(CABECERA);
                writer.newLine();
                for (Material material : materiales) {
                    writer.write(material.aCsv());
                    writer.newLine();
                }
            }
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            Files.deleteIfExists(temporal);
            throw e;
        }
    }

    private Material parsearLinea(String linea, int numeroLinea) throws IOException {
        String[] partes = linea.split(";", -1);
        if (partes.length != 7) {
            throw new IOException("Formato CSV inválido en línea " + numeroLinea);
        }
        String tipo = partes[0].trim();
        String codigo = partes[1].trim();
        String titulo = partes[2].trim();
        int anio;
        int paginas;
        try {
            anio = Integer.parseInt(partes[3].trim());
            paginas = Integer.parseInt(partes[4].trim());
        } catch (NumberFormatException e) {
            throw new IOException("Número inválido en línea " + numeroLinea, e);
        }

        if (tipo.equalsIgnoreCase("Libro")) {
            String autor = partes[5].trim();
            boolean disponible = partes[6].trim().equalsIgnoreCase("Disponible");
            return new Libro(codigo, titulo, anio, paginas, autor, disponible);
        }
        if (tipo.equalsIgnoreCase("Revista")) {
            int numero;
            try {
                numero = Integer.parseInt(partes[5].trim());
            } catch (NumberFormatException e) {
                throw new IOException("Número de revista inválido en línea " + numeroLinea, e);
            }
            String periodicidad = partes[6].trim();
            return new Revista(codigo, titulo, anio, paginas, numero, periodicidad);
        }
        throw new IOException("Tipo de material desconocido en línea " + numeroLinea + ": " + tipo);
    }
}