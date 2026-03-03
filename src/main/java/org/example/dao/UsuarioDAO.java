package org.example.dao;

import org.example.Conexion;
import org.example.model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

public class UsuarioDAO {
    // Metodo para autenticar un usuario en la base de datos
    public Usuario login(String user, String pass) {
        Usuario usuarioEncontrado = null; // Variable para almacenar el usuario encontrado

        String sql = "SELECT * FROM Usuarios WHERE username = ? AND password = ?";
        try {
            Connection con = Conexion.getConnection();

            PreparedStatement ps = con.prepareStatement(sql); // Preparar la consulta SQL
            ps.setString(1, user); // Asignar el parametro username
            ps.setString(2, pass); // Asignar el parametro password
            ResultSet rs = ps.executeQuery(); // Ejecutar la consulta

            if (rs.next()) { // Si se encuentra un usuario con las credenciales proporcionadas
                usuarioEncontrado = new Usuario();
                usuarioEncontrado.setId(rs.getInt("id_usuario"));
                usuarioEncontrado.setNombre(rs.getString("nombre"));
                usuarioEncontrado.setUsername(rs.getString("username"));
                usuarioEncontrado.setPassword(rs.getString("password"));
                usuarioEncontrado.setRol(rs.getString("rol"));
            }
            // Cerrar recursos
            rs.close();
            ps.close();

        } catch (SQLException e) {
            System.err.println("Error en login: " + e.getMessage());
        }
        return usuarioEncontrado; // Retornar el usuario encontrado o null si no se encontro
    }

    public List<Usuario> listarUsuarios() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM Usuarios";

        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Usuario u = new Usuario();
                u.setId(rs.getInt("id_usuario"));
                u.setNombre(rs.getString("nombre"));
                u.setUsername(rs.getString("username"));
                u.setRol(rs.getString("rol"));
                lista.add(u);
            }
        } catch (SQLException e) {
            System.out.println("Error al listar los usuarios: " + e.getMessage());
        }
        return lista;
    }

    // Metodo para registrar un nuevo usuario en la base de datos
    public boolean registrarUsuario(Usuario u) {
        String sql = "INSERT INTO Usuarios (nombre, username, password, rol) VALUES (?,?,?,?)";

        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getUsername());
            ps.setString(3, u.getPassword());
            ps.setString(4, u.getRol());

            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al registrar usuario: " + e.getMessage());
            return false;
        }
    }

    // Metodo para eliminar un usuario por su ID
    public boolean eliminarUsuario(int idUsuario) {
        String sql = "DELETE FROM Usuarios WHERE id_usuario = ?";

        try (Connection con = Conexion.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al eliminar usuario: " + e.getMessage());
            return false;
        }
    }

}
