package sistemaveterinaria.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import sistemaveterinaria.modelo.Propietario;
import sistemaveterinaria.modelo.VeterinariaExcepcion;

public class PropietarioDAO {

    public void insertar(Propietario p) {
        String sql = "INSERT INTO Propietarios (dni, Nombre, Telefono, Direccion) VALUES (?, ?, ?, ?)";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(p.getDni()));
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getTelefono());
            ps.setString(4, p.getDireccion());
            ps.executeUpdate();
        } catch (NumberFormatException e) {
            throw new VeterinariaExcepcion("El DNI debe ser numérico.");
        } catch (SQLException e) {
            throw new VeterinariaExcepcion("Error al registrar propietario: " + e.getMessage());
        }
    }

    public List<Propietario> listar() {
        List<Propietario> lista = new ArrayList<>();
        String sql = "SELECT dni, Nombre, Telefono, Direccion FROM Propietarios";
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
                lista.add(p);
            }
            return lista;
        } catch (SQLException e) {
            throw new VeterinariaExcepcion("Error al listar propietarios: " + e.getMessage());
        }
    }

    public void actualizar(Propietario p) {
        String sql = "UPDATE Propietarios SET Nombre = ?, Telefono = ?, Direccion = ? WHERE dni = ?";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getTelefono());
            ps.setString(3, p.getDireccion());
            ps.setInt(4, Integer.parseInt(p.getDni()));
            ps.executeUpdate();
        } catch (NumberFormatException e) {
            throw new VeterinariaExcepcion("El DNI debe ser numérico.");
        } catch (SQLException e) {
            throw new VeterinariaExcepcion("Error al actualizar propietario: " + e.getMessage());
        }
    }

    public void eliminar(String dni) {
        String sql = "DELETE FROM Propietarios WHERE dni = ?";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(dni));
            ps.executeUpdate();
        } catch (NumberFormatException e) {
            throw new VeterinariaExcepcion("El DNI debe ser numérico.");
        } catch (SQLException e) {
            throw new VeterinariaExcepcion("Error al eliminar propietario: " + e.getMessage());
        }
    }
    public List<Propietario> buscar(String texto) {
        List<Propietario> lista = new ArrayList<>();
        String sql = "SELECT dni, Nombre, Telefono, Direccion FROM Propietarios "
                + "WHERE CAST(dni AS CHAR) LIKE ? OR Nombre LIKE ? OR Telefono LIKE ? OR Direccion LIKE ?";
        try (Connection cn = ConexionBD.conectar();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            String patron = "%" + texto + "%";
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, patron);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Propietario(
                            String.valueOf(rs.getInt("dni")),
                            rs.getString("Nombre"),
                            rs.getString("Telefono"),
                            rs.getString("Direccion")));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new VeterinariaExcepcion("Error al buscar propietarios: " + e.getMessage());
        }
    }
}