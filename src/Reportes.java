import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Reportes {
    private final List<Material> materiales;
    private final List<Prestamo> prestamos;

    public Reportes(List<Material> materiales, List<Prestamo> prestamos) {
        this.materiales = List.copyOf(materiales);
        this.prestamos = List.copyOf(prestamos);
    }

    public List<Material> porTipoYAnio(String tipo, int desde, int hasta) {
        return materiales.stream()
                .filter(m -> m.tipo().equalsIgnoreCase(tipo.trim()))
                .filter(m -> m.getAnio() >= desde && m.getAnio() <= hasta)
                .sorted(Comparator.comparing(Material::getTitulo, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public List<AutorConteo> topAutores(int n) {
        return materiales.stream()
                .filter(Libro.class::isInstance)
                .map(Libro.class::cast)
                .collect(Collectors.groupingBy(Libro::getAutor, Collectors.counting()))
                .entrySet().stream()
                .map(e -> new AutorConteo(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingLong(AutorConteo::cantidad).reversed()
                        .thenComparing(AutorConteo::autor, String.CASE_INSENSITIVE_ORDER))
                .limit(n)
                .toList();
    }

    public Map<Integer, Double> promedioPaginasPorDecada() {
        return materiales.stream()
                .collect(Collectors.groupingBy(
                        m -> (m.getAnio() / 10) * 10,
                        TreeMap::new,
                        Collectors.averagingInt(Material::getPaginas)
                ));
    }

    public ResumenDisponibilidad resumenDisponibilidad() {
        long disponibles = materiales.stream()
                .filter(Prestable.class::isInstance)
                .map(Prestable.class::cast)
                .filter(Prestable::estaDisponible)
                .count();
        long prestados = materiales.stream()
                .filter(Prestable.class::isInstance)
                .map(Prestable.class::cast)
                .filter(p -> !p.estaDisponible())
                .count();
        long noPrestables = materiales.stream()
                .filter(m -> !(m instanceof Prestable))
                .count();
        long totalPrestables = disponibles + prestados;
        double porcentaje = totalPrestables == 0
                ? 0.0
                : Math.round((prestados * 1000.0) / totalPrestables) / 10.0;
        return new ResumenDisponibilidad(disponibles, prestados, noPrestables, porcentaje);
    }

    public List<Material> buscar(String texto) {
        String criterio = texto == null ? "" : texto.trim().toLowerCase();
        return materiales.stream()
                .filter(m -> m.getTitulo().toLowerCase().contains(criterio)
                        || (m instanceof Libro l && l.getAutor().toLowerCase().contains(criterio)))
                .sorted(Comparator.comparing(Material::getTitulo, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Optional<Material> masLargo() {
        return materiales.stream()
                .max(Comparator.comparingInt(Material::getPaginas));
    }

    public int totalPaginas() {
        return materiales.stream()
                .mapToInt(Material::getPaginas)
                .sum();
    }

    public List<UsuarioConteo> topUsuarios(int n) {
        return prestamos.stream()
                .collect(Collectors.groupingBy(Prestamo::usuario, Collectors.counting()))
                .entrySet().stream()
                .map(e -> new UsuarioConteo(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingLong(UsuarioConteo::cantidad).reversed()
                        .thenComparing(UsuarioConteo::usuario, String.CASE_INSENSITIVE_ORDER))
                .limit(n)
                .toList();
    }

    public String generarContenidoReporte() {
        ResumenDisponibilidad res = resumenDisponibilidad();
        String cabecera = "REPORTE DE BIBLIOTECA" + System.lineSeparator()
                + "Total de materiales: " + materiales.size() + System.lineSeparator()
                + "Total de páginas: " + totalPaginas() + System.lineSeparator()
                + "Disponibles: " + res.disponibles()
                + " | Prestados: " + res.prestados()
                + " | No prestables: " + res.noPrestables()
                + " | % Prestados: " + res.porcentajePrestados() + System.lineSeparator()
                + "--- DETALLE DE MATERIALES ---" + System.lineSeparator();
        String cuerpo = materiales.stream()
                .map(Material::ficha)
                .collect(Collectors.joining(System.lineSeparator()));
        return cabecera + cuerpo + System.lineSeparator();
    }

    public void escribirReporteEnArchivo(Path destino) throws IOException {
        Path padre = destino.toAbsolutePath().getParent();
        if (padre != null) {
            Files.createDirectories(padre);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(destino, StandardCharsets.UTF_8)) {
            writer.write(generarContenidoReporte());
        }
    }
}