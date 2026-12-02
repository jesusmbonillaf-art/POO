package sistemaveterinaria.modelo;

public class Propietario extends Persona {

    public Propietario() {
        super();
    }

    public Propietario(String dni, String nombre, String telefono, String direccion) {
        super(dni, nombre, telefono, direccion);
    }

    @Override
    public String obtenerDatos() {
        return "Propietario: " + nombre + " [DNI: " + dni + "]";
    }

    @Override
    public String toString() {
        return nombre + " (" + dni + ")";
    }
}