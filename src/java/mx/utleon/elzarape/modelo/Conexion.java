package mx.utleon.elzarape.modelo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Archivo: Conexion.java
 * Proyecto: El Zarape 
 * Autor: Axel Oliva Descripcion:
 * Clase utilitaria para abrir y cerrar la conexion a MySQL. Usar open() antes
 * de cualquier operacion y close() al terminar.
 */
public class Conexion {

    private static final String URL = "jdbc:mysql://localhost:3306/zarape";
    private static final String USUARIO = "root";
    private static final String PASSWORD = "axo08102006";

    private Connection conexion;

    public void open() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conexion = DriverManager.getConnection(URL, USUARIO, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.out.println("Driver no encontrado: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error al conectar: " + e.getMessage());
        }
    }

    public void close() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException e) {
            System.out.println("Error al cerrar conexion: " + e.getMessage());
        }
    }

    public Connection getConexion() {
        return conexion;
    }
}
