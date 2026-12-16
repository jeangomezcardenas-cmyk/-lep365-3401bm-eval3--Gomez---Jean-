import java.io.Serial;

public class Revista extends Material {
    @Serial
    private static final long serialVersionUID = 1L;

    private int numero;
    private String periodicidad;

    public Revista(String codigo, String titulo, int anio, int paginas, int numero, String periodicidad) {
        super(codigo, titulo, anio, paginas);
        if (numero <= 0) {
            throw new IllegalArgumentException("El número de revista debe ser mayor que cero.");
        }
        if (periodicidad == null || periodicidad.trim().isEmpty()) {
            throw new IllegalArgumentException("La periodicidad no puede estar vacía.");
        }
        this.numero = numero;
        this.periodicidad = periodicidad.trim();
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        if (numero <= 0) {
            throw new IllegalArgumentException("El número de revista debe ser mayor que cero.");
        }
        this.numero = numero;
    }

    public String getPeriodicidad() {
        return periodicidad;
    }

    public void setPeriodicidad(String periodicidad) {
        if (periodicidad == null || periodicidad.trim().isEmpty()) {
            throw new IllegalArgumentException("La periodicidad no puede estar vacía.");
        }
        this.periodicidad = periodicidad.trim();
    }

    @Override
    public String tipo() {
        return "Revista";
    }

    @Override
    public String ficha() {
        return String.format("[%s] %s | %s (%d) | N.º %d, %s | %d págs. | No prestable",
                tipo(), getCodigo(), getTitulo(), getAnio(), numero, periodicidad, getPaginas());
    }

    @Override
    public String aCsv() {
        return String.join(";",
                "Revista",
                getCodigo(),
                getTitulo(),
                String.valueOf(getAnio()),
                String.valueOf(getPaginas()),
                String.valueOf(numero),
                periodicidad);
    }
}