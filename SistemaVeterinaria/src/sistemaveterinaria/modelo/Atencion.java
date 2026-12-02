package sistemaveterinaria.modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class Atencion {
    private String codigoAtencion;
    private String diagnostico;
    private String tratamiento;
    private double costo;
    private String fecha;
    private Cita cita;

    public Atencion() {
    }

    public Atencion(String codigoAtencion, String diagnostico, String tratamiento,
                    double costo, String fecha, Cita cita) {
        setCodigoAtencion(codigoAtencion);
        setDiagnostico(diagnostico);
        setTratamiento(tratamiento);
        setCosto(costo);
        setFecha(fecha);
        setCita(cita);
    }

    public String getCodigoAtencion() { return codigoAtencion; }
    public void setCodigoAtencion(String codigoAtencion) {
        if (codigoAtencion == null || codigoAtencion.trim().isEmpty()) {
            throw new IllegalArgumentException("El código de la atención es obligatorio.");
        }
        this.codigoAtencion = codigoAtencion.trim();
    }

    public String getDiagnostico() { return diagnostico; }
    public void setDiagnostico(String diagnostico) {
        if (diagnostico == null || diagnostico.trim().isEmpty()) {
            throw new IllegalArgumentException("El diagnóstico es obligatorio.");
        }
        this.diagnostico = diagnostico.trim();
    }

    public String getTratamiento() { return tratamiento; }
    public void setTratamiento(String tratamiento) {
        if (tratamiento == null || tratamiento.trim().isEmpty()) {
            throw new IllegalArgumentException("El tratamiento es obligatorio.");
        }
        this.tratamiento = tratamiento.trim();
    }

    public double getCosto() { return costo; }
    public void setCosto(double costo) {
        if (!Double.isFinite(costo) || costo <= 0) {
            throw new IllegalArgumentException("El costo debe ser un número mayor a 0.");
        }
        this.costo = costo;
    }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) {
        if (fecha == null || fecha.trim().isEmpty()) {
            throw new IllegalArgumentException("La fecha de la atención es obligatoria.");
        }
        String valor = fecha.trim();
        try {
            LocalDate.parse(valor, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("La fecha debe tener formato aaaa-MM-dd.", ex);
        }
        this.fecha = valor;
    }

    public Cita getCita() { return cita; }
    public void setCita(Cita cita) {
        if (cita == null) {
            throw new IllegalArgumentException("La atención debe estar asociada a una cita válida.");
        }
        this.cita = cita;
    }

    @Override
    public String toString() {
        if (codigoAtencion == null || fecha == null || diagnostico == null || cita == null) {
            return "Atención incompleta";
        }
        String codCita = (cita.getCodigo() == null) ? "Sin código" : cita.getCodigo();
        return "Atención " + codigoAtencion + " - " + fecha
                + " - Cita: " + codCita
                + " - Diagnóstico: " + diagnostico + " - Costo: " + costo;
    }
}