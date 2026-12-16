import java.io.Serial;
import java.io.Serializable;

public abstract class Material implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String codigo;
    private String titulo;
    private int anio;
    private int paginas;

    public Material(String codigo, String titulo, int anio, int paginas) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título no puede estar vacío.");
        }
        if (anio <= 0) {
            throw new IllegalArgumentException("El año debe ser mayor que cero.");
        }
        if (paginas <= 0) {
            throw new IllegalArgumentException("Las páginas deben ser mayores que cero.");
        }
        this.codigo = codigo.trim();
        this.titulo = titulo.trim();
        this.anio = anio;
        this.paginas = paginas;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título no puede estar vacío.");
        }
        this.titulo = titulo.trim();
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        if (anio <= 0) {
            throw new IllegalArgumentException("El año debe ser mayor que cero.");
        }
        this.anio = anio;
    }

    public int getPaginas() {
        return paginas;
    }

    public void setPaginas(int paginas) {
        if (paginas <= 0) {
            throw new IllegalArgumentException("Las páginas deben ser mayores que cero.");
        }
        this.paginas = paginas;
    }

    public abstract String tipo();
    public abstract String ficha();
    public abstract String aCsv();
}