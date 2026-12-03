package sistemaveterinaria.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import sistemaveterinaria.modelo.Atencion;
import sistemaveterinaria.modelo.Cita;
import sistemaveterinaria.modelo.Mascota;
import sistemaveterinaria.modelo.Propietario;
import sistemaveterinaria.modelo.VeterinariaExcepcion;

public class AtencionDAO {

    private Date convertirFecha(String fecha) {
        try {
            return Date.valueOf(fecha.trim());
        } catch (IllegalArgumentException e) {
            throw new VeterinariaExcepcion("La fecha debe tener formato aaaa-MM-dd.");
        }
    }

    public void insertar(Atencion a) {
        String sql = "INSERT INTO Atencion (Cod_Atencion, Diagnostico, Tratamiento, Costo, Fecha_Atencion, Cita_Cod) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, a.getCodigoAtencion());
            ps.setString(2, a.getDiagnostico());
            ps.setString(3, a.getTratamiento());
            ps.setDouble(4, a.getCosto());
            ps.setDate(5, convertirFecha(a.getFecha()));
            ps.setString(6, a.getCita().getCodigo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new VeterinariaExcepcion("Error al registrar atención: " + e.getMessage());
        }
    }

    public List<Atencion> listar() {
        List<Atencion> lista = new ArrayList<>();
        String sql = "SELECT a.Cod_Atencion, a.Diagnostico, a.Tratamiento, a.Costo, a.Fecha_Atencion, "
                   + "c.Cod_Cita, c.Fecha_Cita, c.Hora, c.Motivo, c.Estado, "
                   + "m.Cod_Mascota, m.Nombre_MA, m.Especie, m.Raza, m.Edad, m.Sexo, "
                   + "p.dni, p.Nombre, p.Telefono, p.Direccion "
                   + "FROM Atencion a "
                   + "INNER JOIN Cita c ON a.Cita_Cod = c.Cod_Cita "
                   + "INNER JOIN Mascota m ON c.Mascota_Cod = m.Cod_Mascota "
                   + "INNER JOIN Propietarios p ON m.Propietarios_dni = p.dni";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Propietario p = new Propietario(
                        String.valueOf(rs.getInt("dni")),
                        rs.getString("Nombre"),
                        rs.getString("Telefono"),
                        rs.getString("Direccion")
                );
                Mascota m = new Mascota(
                        rs.getString("Cod_Mascota"),
                        rs.getString("Nombre_MA"),
                        rs.getString("Especie"),
                        rs.getString("Raza"),
                        rs.getInt("Edad"),
                        rs.getString("Sexo"),
                        1.0,
                        p
                );
                Cita c = new Cita(
                        rs.getString("Cod_Cita"),
                        rs.getDate("Fecha_Cita").toString(),
                        rs.getTime("Hora").toString(),
                        rs.getString("Motivo"),
                        rs.getString("Estado"),
                        m
                );
                Atencion a = new Atencion(
                        rs.getString("Cod_Atencion"),
                        rs.getString("Diagnostico"),
                        rs.getString("Tratamiento"),
                        rs.getDouble("Costo"),
                        rs.getDate("Fecha_Atencion").toString(),
                        c
                );
                lista.add(a);
            }
            return lista;
        } catch (SQLException e) {
            throw new VeterinariaExcepcion("Error al listar atenciones: " + e.getMessage());
        }
    }

    public void actualizar(Atencion a) {
        String sql = "UPDATE Atencion SET Diagnostico = ?, Tratamiento = ?, Costo = ?, Fecha_Atencion = ?, Cita_Cod = ? WHERE Cod_Atencion = ?";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, a.getDiagnostico());
            ps.setString(2, a.getTratamiento());
            ps.setDouble(3, a.getCosto());
            ps.setDate(4, convertirFecha(a.getFecha()));
            ps.setString(5, a.getCita().getCodigo());
            ps.setString(6, a.getCodigoAtencion());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new VeterinariaExcepcion("Error al actualizar atención: " + e.getMessage());
        }
    }

    public void eliminar(String codigoAtencion) {
        String sql = "DELETE FROM Atencion WHERE Cod_Atencion = ?";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigoAtencion);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new VeterinariaExcepcion("Error al eliminar atención: " + e.getMessage());
        }
    }
    public List<Atencion> buscar(String texto) {
        List<Atencion> lista = new ArrayList<>();
        String sql = "SELECT a.Cod_Atencion, a.Diagnostico, a.Tratamiento, a.Costo, a.Fecha_Atencion, "
                + "c.Cod_Cita, c.Fecha_Cita, c.Hora, c.Motivo, c.Estado, "
                + "m.Cod_Mascota, m.Nombre_MA, m.Especie, m.Raza, m.Edad, m.Sexo, "
                + "p.dni, p.Nombre, p.Telefono, p.Direccion "
                + "FROM Atencion a "
                + "INNER JOIN Cita c ON a.Cita_Cod = c.Cod_Cita "
                + "INNER JOIN Mascota m ON c.Mascota_Cod = m.Cod_Mascota "
                + "INNER JOIN Propietarios p ON m.Propietarios_dni = p.dni "
                + "WHERE a.Cod_Atencion LIKE ? OR a.Diagnostico LIKE ? OR a.Tratamiento LIKE ? "
                + "OR CAST(a.Costo AS CHAR) LIKE ? OR CAST(a.Fecha_Atencion AS CHAR) LIKE ? "
                + "OR c.Cod_Cita LIKE ? OR m.Nombre_MA LIKE ?";
        try (Connection cn = ConexionBD.conectar();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            String patron = "%" + texto + "%";
            for (int i = 1; i <= 7; i++) {
                ps.setString(i, patron);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Propietario p = new Propietario(
                            String.valueOf(rs.getInt("dni")),
                            rs.getString("Nombre"),
                            rs.getString("Telefono"),
                            rs.getString("Direccion")
                    );
                    Mascota m = new Mascota(
                            rs.getString("Cod_Mascota"),
                            rs.getString("Nombre_MA"),
                            rs.getString("Especie"),
                            rs.getString("Raza"),
                            rs.getInt("Edad"),
                            rs.getString("Sexo"),
                            rs.getDouble("Peso"),
                            p
                    );
                    Cita c = new Cita(
                            rs.getString("Cod_Cita"),
                            rs.getDate("Fecha_Cita").toString(),
                            rs.getTime("Hora").toString(),
                            rs.getString("Motivo"),
                            rs.getString("Estado"),
                            m
                    );
                    Atencion a = new Atencion(                       
                            rs.getString("Cod_Atencion"),
                            rs.getString("Diagnostico"),
                            rs.getString("Tratamiento"),
                            rs.getDouble("Costo"),
                            rs.getDate("Fecha_Atencion").toString(),
                            c
                    );
                    lista.add(a);
                }
            }
            return lista;
        } catch (SQLException e) {            
            throw new VeterinariaExcepcion("Error al buscar atenciones: " + e.getMessage());
        }
    }
}