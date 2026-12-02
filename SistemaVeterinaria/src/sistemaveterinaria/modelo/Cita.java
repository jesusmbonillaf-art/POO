package sistemaveterinaria.modelo;

public class Cita {
    private String codigo;
    private String fecha;
    private String hora;
    private String motivo;
    private String estado;
    private Mascota mascota;

    public Cita() {
    }

    public Cita(String codigo, String fecha, String hora, String motivo,
                String estado, Mascota mascota) {
        setCodigo(codigo);
        setFecha(fecha);
        setHora(hora);
        setMotivo(motivo);
        setEstado(estado);
        setMascota(mascota);
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código de la cita es obligatorio.");
        }
        this.codigo = codigo.trim();
    }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) {
        if (fecha == null || fecha.trim().isEmpty()) {
            throw new IllegalArgumentException("La fecha es obligatoria.");
        }
        this.fecha = fecha.trim();
    }

    public String getHora() { return hora; }
    public void setHora(String hora) {
        if (hora == null || hora.trim().isEmpty()) {
            throw new IllegalArgumentException("La hora es obligatoria.");
        }
        this.hora = hora.trim();
    }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) {
        if (motivo == null || motivo.trim().isEmpty()) {
            throw new IllegalArgumentException("El motivo es obligatorio.");
        }
        this.motivo = motivo.trim();
    }

    public String getEstado() { return estado; }
    public void setEstado(String estado) {
        if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException("El estado es obligatorio.");
        }
        this.estado = estado.trim();
    }

    public Mascota getMascota() { return mascota; }
    public void setMascota(Mascota mascota) {
        if (mascota == null) {
            throw new IllegalArgumentException("Debe seleccionar una mascota.");
        }
        this.mascota = mascota;
    }

    @Override
    public String toString() {
        if (codigo == null || fecha == null || hora == null || mascota == null || mascota.getNombre() == null) {
            return "Cita incompleta";
        }
        String dueno = (mascota.getPropietario() != null && mascota.getPropietario().getNombre() != null)
                ? mascota.getPropietario().getNombre()
                : "Sin propietario";
        return fecha + " " + hora + " - " + mascota.getNombre() + " (" + dueno + ")";
    }
}