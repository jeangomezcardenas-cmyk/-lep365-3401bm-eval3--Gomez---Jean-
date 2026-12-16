import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class RepositorioBinario implements Repositorio {
    private final Path archivo;

    public RepositorioBinario(Path archivo) {
        if (archivo == null) {
            throw new IllegalArgumentException("La ruta del archivo binario no puede ser nula.");
        }
        this.archivo = archivo;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Material> cargar() throws IOException, ClassNotFoundException {
        if (Files.notExists(archivo)) {
            return new ArrayList<>();
        }
        try (InputStream in = new BufferedInputStream(Files.newInputStream(archivo));
             ObjectInputStream ois = new ObjectInputStream(in)) {
            Object obj = ois.readObject();
            if (!(obj instanceof List<?> lista)) {
                throw new IOException("El archivo binario no contiene una lista de materiales válida.");
            }
            List<Material> resultado = new ArrayList<>();
            for (Object item : lista) {
                if (!(item instanceof Material material)) {
                    throw new IOException("Elemento inválido dentro del archivo binario.");
                }
                resultado.add(material);
            }
            return resultado;
        }
    }

    @Override
    public void guardar(List<Material> materiales) throws IOException {
        Path padre = archivo.toAbsolutePath().getParent();
        if (padre != null) {
            Files.createDirectories(padre);
        }
        Path temporal = Files.createTempFile(padre != null ? padre : Path.of("."), "biblioteca-", ".tmp");
        try {
            try (ObjectOutputStream oos = new ObjectOutputStream(new BufferedOutputStream(Files.newOutputStream(temporal)))) {
                oos.writeObject(new ArrayList<>(materiales));
            }
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            Files.deleteIfExists(temporal);
            throw e;
        }
    }
}