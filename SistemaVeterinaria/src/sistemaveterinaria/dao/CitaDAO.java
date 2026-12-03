package sistemaveterinaria.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import sistemaveterinaria.modelo.Cita;
import sistemaveterinaria.modelo.Mascota;
import sistemaveterinaria.modelo.Propietario;
import sistemaveterinaria.modelo.VeterinariaExcepcion;

public class CitaDAO {

    private Time convertirHora(String hora) {
        String h = hora.trim();
        if (h.length() == 5) {
            h = h + ":00";
        }
        try {
            return Time.valueOf(h);
        } catch (IllegalArgumentException e) {
            throw new VeterinariaExcepcion("La hora debe tener formato HH:MM o HH:MM:SS.");
        }
    }

    private Date convertirFecha(String fecha) {
        try {
            return Date.valueOf(fecha.trim());
        } catch (IllegalArgumentException e) {
            throw new VeterinariaExcepcion("La fecha debe tener formato aaaa-MM-dd.");
        }
    }

    public void insertar(Cita c) {
        String sql = "INSERT INTO Cita (Cod_Cita, Fecha_Cita, Hora, Motivo, Estado, Mascota_Cod) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getCodigo());
            ps.setDate(2, convertirFecha(c.getFecha()));
            ps.setTime(3, convertirHora(c.getHora()));
            ps.setString(4, c.getMotivo());
            ps.setString(5, c.getEstado());
            ps.setString(6, c.getMascota().getCodigo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new VeterinariaExcepcion("Error al registrar cita: " + e.getMessage());
        }
    }

    public List<Cita> listar() {
        List<Cita> lista = new ArrayList<>();
        String sql = "SELECT c.Cod_Cita, c.Fecha_Cita, c.Hora, c.Motivo, c.Estado, "
                   + "m.Cod_Mascota, m.Nombre_MA, m.Especie, m.Raza, m.Edad, m.Sexo, "
                   + "p.dni, p.Nombre, p.Telefono, p.Direccion "
                   + "FROM Cita c "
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
                lista.add(c);
            }
            return lista;
        } catch (SQLException e) {
            throw new VeterinariaExcepcion("Error al listar citas: " + e.getMessage());
        }
    }

    public void eliminar(String codigo) {
        String sql = "DELETE FROM Cita WHERE Cod_Cita = ?";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new VeterinariaExcepcion("Error al eliminar cita: " + e.getMessage());
        }
    }
    public void actualizar(Cita c) {
        String sql = "UPDATE Cita SET Fecha_Cita = ?, Hora = ?, Motivo = ?, Estado = ?, Mascota_Cod = ? WHERE Cod_Cita = ?";
        try (Connection cn = ConexionBD.conectar();
                PreparedStatement ps = cn.prepareStatement(sql)) { 
            ps.setDate(1, convertirFecha(c.getFecha()));
            ps.setTime(2, convertirHora(c.getHora()));
            ps.setString(3, c.getMotivo());
            ps.setString(4, c.getEstado());
            ps.setString(5, c.getMascota().getCodigo());
            ps.setString(6, c.getCodigo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new VeterinariaExcepcion("Error al actualizar cita: " + e.getMessage());
        }
    }
    public List<Cita> buscar(String texto) {
        List<Cita> lista = new ArrayList<>();
        String sql = "SELECT c.Cod_Cita, c.Fecha_Cita, c.Hora, c.Motivo, c.Estado, "
                + "m.Cod_Mascota, m.Nombre_MA, m.Especie, m.Raza, m.Edad, m.Sexo, "
                + "p.dni, p.Nombre, p.Telefono, p.Direccion "
                + "FROM Cita c "
                + "INNER JOIN Mascota m ON c.Mascota_Cod = m.Cod_Mascota "
                + "INNER JOIN Propietarios p ON m.Propietarios_dni = p.dni "
                + "WHERE c.Cod_Cita LIKE ? OR CAST(c.Fecha_Cita AS CHAR) LIKE ? "
                + "OR CAST(c.Hora AS CHAR) LIKE ? OR c.Motivo LIKE ? OR c.Estado LIKE ? "
                + "OR m.Nombre_MA LIKE ? OR p.Nombre LIKE ?";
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
                    lista.add(c);
                }
            }
            return lista;
        } catch (SQLException e) {            
            throw new VeterinariaExcepcion("Error al buscar citas: " + e.getMessage());
        }
    }
}