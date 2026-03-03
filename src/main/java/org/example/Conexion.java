package org.example;

import java.sql.Connection;
import java.sql.SQLException;

public class Conexion {
    private static final String URL = "jdbc:mysql://localhost:3306/pos_db"; // url de la base de datos
    private static final String USER = "root";
    private static final String PASSWORD = "admin";

    public static Connection getConnection(){
        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // Cargar el driver de MySQL que se encuentra en el classpath
            con = java.sql.DriverManager.getConnection(URL, USER, PASSWORD); // Establecer la conexion pasando la url, usuario y contraseña
            System.out.println("Conexion exitosa");
        } catch (ClassNotFoundException e){ // Manejo de error si no se encuentra el driver
            System.out.println("Error: Driver no encontrado");
        } catch (SQLException e){
            System.out.println("Error de conexion: " + e.getMessage());
        }
        return con;
    }


}
