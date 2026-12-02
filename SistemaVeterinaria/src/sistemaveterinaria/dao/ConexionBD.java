package sistemaveterinaria.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import sistemaveterinaria.modelo.VeterinariaExcepcion;

public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/Veterinaria";
    private static final String USUARIO = "root";
    private static final String CONTRASENA = "root";

    public static Connection conectar() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
        } catch (ClassNotFoundException e) {
            throw new VeterinariaExcepcion("No se encontró el driver JDBC de MySQL: " + e.getMessage());
        } catch (SQLException e) {
            throw new VeterinariaExcepcion("Error al conectar a la base de datos: " + e.getMessage());
        }
    }
}
