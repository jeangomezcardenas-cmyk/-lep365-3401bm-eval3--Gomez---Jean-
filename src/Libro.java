import java.io.Serial;

public class Libro extends Material implements Prestable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String autor;
    private boolean disponible;

    public Libro(String codigo, String titulo, int anio, int paginas, String autor, boolean disponible) {
        super(codigo, titulo, anio, paginas);
        if (autor == null || autor.trim().isEmpty()) {
            throw new IllegalArgumentException("El autor no puede estar vacío.");
        }
        this.autor = autor.trim();
        this.disponible = disponible;
    }

    public Libro(String codigo, String titulo, int anio, int paginas, String autor) {
        this(codigo, titulo, anio, paginas, autor, true);
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        if (autor == null || autor.trim().isEmpty()) {
            throw new IllegalArgumentException("El autor no puede estar vacío.");
        }
        this.autor = autor.trim();
    }

    @Override
    public boolean prestar() {
        if (!disponible) {
            return false;
        }
        disponible = false;
        return true;
    }

    @Override
    public boolean devolver() {
        if (disponible) {
            return false;
        }
        disponible = true;
        return true;
    }

    @Override
    public boolean estaDisponible() {
        return disponible;
    }

    @Override
    public String tipo() {
        return "Libro";
    }

    @Override
    public String ficha() {
        String estado = disponible ? "Disponible" : "Prestado";
        return String.format("[%s] %s | %s (%d) | %s | %d págs. | %s",
                tipo(), getCodigo(), getTitulo(), getAnio(), autor, getPaginas(), estado);
    }

    @Override
    public String aCsv() {
        String estado = disponible ? "Disponible" : "Prestado";
        return String.join(";",
                "Libro",
                getCodigo(),
                getTitulo(),
                String.valueOf(getAnio()),
                String.valueOf(getPaginas()),
                autor,
                estado);
    }
}