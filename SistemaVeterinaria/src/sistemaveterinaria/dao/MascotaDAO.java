package sistemaveterinaria.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import sistemaveterinaria.modelo.Mascota;
import sistemaveterinaria.modelo.Propietario;
import sistemaveterinaria.modelo.VeterinariaExcepcion;

public class MascotaDAO {

    public void insertar(Mascota m) {
        String sql = "INSERT INTO Mascota (Cod_Mascota, Nombre_MA, Especie, Raza, Edad, Sexo, Peso, Propietarios_dni) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, m.getCodigo());
            ps.setString(2, m.getNombre());
            ps.setString(3, m.getEspecie());
            ps.setString(4, m.getRaza());
            ps.setInt(5, m.getEdad());
            ps.setString(6, m.getSexo());
            ps.setDouble(7, m.getPeso());
            ps.setInt(8, Integer.parseInt(m.getPropietario().getDni()));
            ps.executeUpdate();
        } catch (NumberFormatException e) {
            throw new VeterinariaExcepcion("El DNI del propietario debe ser numérico.");
        } catch (SQLException e) {
            throw new VeterinariaExcepcion("Error al registrar mascota: " + e.getMessage());
        }
    }

    public List<Mascota> listar() {
        List<Mascota> lista = new ArrayList<>();
        String sql = "SELECT m.Cod_Mascota, m.Nombre_MA, m.Especie, m.Raza, m.Edad, m.Sexo, m.Peso, "
                   + "p.dni, p.Nombre, p.Telefono, p.Direccion "
                   + "FROM Mascota m INNER JOIN Propietarios p ON m.Propietarios_dni = p.dni";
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
                        rs.getDouble("Peso"),
                        p
                );
                lista.add(m);
            }
            return lista;
        } catch (SQLException e) {
            throw new VeterinariaExcepcion("Error al listar mascotas: " + e.getMessage());
        }
    }

    public void actualizar(Mascota m) {
        String sql = "UPDATE Mascota SET Nombre_MA = ?, Especie = ?, Raza = ?, Edad = ?, Sexo = ?, Propietarios_dni = ? WHERE Cod_Mascota = ?";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, m.getNombre());
            ps.setString(2, m.getEspecie());
            ps.setString(3, m.getRaza());
            ps.setInt(4, m.getEdad());
            ps.setString(5, m.getSexo());
            ps.setDouble(6, m.getPeso());
            ps.setInt(7, Integer.parseInt(m.getPropietario().getDni()));
            ps.setString(8, m.getCodigo());
            ps.executeUpdate();
        } catch (NumberFormatException e) {
            throw new VeterinariaExcepcion("El DNI del propietario debe ser numérico.");
        } catch (SQLException e) {
            throw new VeterinariaExcepcion("Error al actualizar mascota: " + e.getMessage());
        }
    }

    public void eliminar(String codigo) {
        String sql = "DELETE FROM Mascota WHERE Cod_Mascota = ?";
        try (Connection cn = ConexionBD.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new VeterinariaExcepcion("Error al eliminar mascota: " + e.getMessage());
        }
    }
    
    public List<Mascota> buscar(String texto) {    
        List<Mascota> lista = new ArrayList<>();
        String sql = "SELECT m.Cod_Mascota, m.Nombre_MA, m.Especie, m.Raza, m.Edad, m.Sexo, m.Peso, "
                + "p.dni, p.Nombre, p.Telefono, p.Direccion "
                + "FROM Mascota m INNER JOIN Propietarios p ON m.Propietarios_dni = p.dni "
                + "WHERE m.Cod_Mascota LIKE ? OR m.Nombre_MA LIKE ? OR m.Especie LIKE ? "
                + "OR m.Raza LIKE ? OR p.Nombre LIKE ?";
        try (Connection cn = ConexionBD.conectar();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            String patron = "%" + texto + "%";
            for (int i = 1; i <= 5; i++) {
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
                    lista.add(m);
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new VeterinariaExcepcion("Error al buscar mascotas: " + e.getMessage());
        }
    }
}