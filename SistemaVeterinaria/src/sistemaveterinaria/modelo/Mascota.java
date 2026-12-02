package sistemaveterinaria.modelo;

public class Mascota extends Animal {
    private Propietario propietario;

    public Mascota() {
        super();
    }

    public Mascota(String codigo, String nombre, String especie, String raza,
                   int edad, String sexo, double peso, Propietario propietario) {
        super(codigo, nombre, especie, raza, edad, sexo, peso);
        setPropietario(propietario);
    }

    public Propietario getPropietario() { return propietario; }
    public void setPropietario(Propietario propietario) {
        if (propietario == null) {
            throw new IllegalArgumentException("La mascota debe tener un propietario.");
        }
        this.propietario = propietario;
    }

    @Override
    public String toString() {
        return nombre + " (" + especie + ")";
    }
}