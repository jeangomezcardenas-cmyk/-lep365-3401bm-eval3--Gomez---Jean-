import java.io.Serializable;

public record Prestamo(String cedula, String usuario, String codigoMaterial, String fecha) implements Serializable {
}