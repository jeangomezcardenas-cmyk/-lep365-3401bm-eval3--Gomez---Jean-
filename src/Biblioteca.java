import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Biblioteca {
    private final List<Material> materiales;
    private final List<Prestamo> prestamos;

    public Biblioteca() {
        this.materiales = new ArrayList<>();
        this.prestamos = new ArrayList<>();
    }

    public Biblioteca(List<Material> materiales, List<Prestamo> prestamos) {
        this.materiales = new ArrayList<>(materiales);
        this.prestamos = new ArrayList<>(prestamos);
    }

    public List<Material> getMateriales() {
        return new ArrayList<>(materiales);
    }

    public List<Prestamo> getPrestamos() {
        return new ArrayList<>(prestamos);
    }

    public boolean registrar(Material material) {
        if (material == null || buscar(material.getCodigo()).isPresent()) {
            return false;
        }
        return materiales.add(material);
    }

    public Optional<Material> buscar(String codigo) {
        if (codigo == null) {
            return Optional.empty();
        }
        String buscado = codigo.trim();
        return materiales.stream()
                .filter(m -> m.getCodigo().equalsIgnoreCase(buscado))
                .findFirst();
    }

    public boolean actualizar(String codigo, String nuevoTitulo, int nuevoAnio) {
        Optional<Material> encontrado = buscar(codigo);
        if (encontrado.isEmpty()) {
            return false;
        }
        Material material = encontrado.get();
        material.setTitulo(nuevoTitulo);
        material.setAnio(nuevoAnio);
        return true;
    }

    public boolean eliminar(String codigo) {
        Optional<Material> encontrado = buscar(codigo);
        if (encontrado.isEmpty()) {
            return false;
        }
        return materiales.remove(encontrado.get());
    }

    public String cargarDesdePersistencia(RepositorioBinario binario, RepositorioCsv csv, Path rutaBinario) throws IOException {
        if (Files.exists(rutaBinario)) {
            try {
                List<Material> cargados = binario.cargar();
                materiales.clear();
                materiales.addAll(cargados);
                return "Datos cargados desde el archivo binario.";
            } catch (IOException | ClassNotFoundException e) {
                List<Material> respaldo = csv.cargar();
                materiales.clear();
                materiales.addAll(respaldo);
                return "Aviso: el archivo binario estaba corrupto (" + e.getMessage() + "). Se cargó desde CSV.";
            }
        }
        List<Material> cargadosCsv = csv.cargar();
        materiales.clear();
        materiales.addAll(cargadosCsv);
        return "Archivo binario no encontrado. Datos cargados desde CSV.";
    }
}