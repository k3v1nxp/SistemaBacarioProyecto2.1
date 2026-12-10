/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author 09092026
 */
public class Conexion {
    private static final String URL = "jdbc:mariadb://localhost:3306/sistema_bancario?sslMode=disable";
    private static final String USUARIO = "usuario_banco";
    private static final String CONTRASENA = "Banco2026";

    private Conexion() {
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }
    }

//    public static void main(String[] args) {
//        try (Connection con = obtenerConexion()) {
//            System.out.println("¡Conexión exitosa a sistema_bancario!");
//        } catch (SQLException e) {
//            System.err.println("Error de conexión: " + e.getMessage());
//        }
//    }
}
