package cl.duoc.fotolumen.conexion;



import java.sql.*;


public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/reserva_fotos";
    private static final String USUARIO = "alumno_java2";
    private static final String CLAVE = "duoc2026";


    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
