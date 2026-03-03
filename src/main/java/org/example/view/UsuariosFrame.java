package org.example.view;

import org.example.dao.UsuarioDAO;
import org.example.model.Usuario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UsuariosFrame extends JFrame {

    private JTextField txtNombre, txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRol;
    private JTable tablaUsuarios;
    private DefaultTableModel modelo;

    public UsuariosFrame() {
        setTitle("Gestión de Usuarios y Personal");
        setSize(850, 500);
        setLocationRelativeTo(null);
        setLayout(null); // Diseño absoluto para ubicar cosas rápido

        // --- PANEL IZQUIERDO (Formulario) ---
        JLabel lblTitulo = new JLabel("Registrar Nuevo Usuario");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitulo.setBounds(20, 20, 250, 20);
        add(lblTitulo);

        // Campos
        addLabelAndField("Nombre Completo:", 60, txtNombre = new JTextField());
        addLabelAndField("Usuario (Login):", 100, txtUsername = new JTextField());

        // Password (usamos JPasswordField para ocultar letras)
        JLabel lblPass = new JLabel("Contraseña:");
        lblPass.setBounds(20, 140, 100, 25);
        add(lblPass);
        txtPassword = new JPasswordField();
        txtPassword.setBounds(130, 140, 150, 25);
        add(txtPassword);

        // Combo Rol
        JLabel lblRol = new JLabel("Rol / Puesto:");
        lblRol.setBounds(20, 180, 100, 25);
        add(lblRol);
        cmbRol = new JComboBox<>(new String[]{"CAJERO", "ADMIN"});
        cmbRol.setBounds(130, 180, 150, 25);
        add(cmbRol);

        // Botón Guardar
        JButton btnGuardar = new JButton("Guardar Usuario");
        btnGuardar.setBackground(new Color(46, 204, 113));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setBounds(50, 240, 200, 35);
        add(btnGuardar);

        // Botón Eliminar
        JButton btnEliminar = new JButton("Eliminar Seleccionado");
        btnEliminar.setBackground(new Color(231, 76, 60));
        btnEliminar.setForeground(Color.WHITE);
        btnEliminar.setBounds(400, 410, 200, 30);
        add(btnEliminar);

        // --- PANEL DERECHO (Tabla) ---
        JScrollPane scroll = new JScrollPane();
        scroll.setBounds(320, 60, 500, 330);
        add(scroll);

        modelo = new DefaultTableModel();
        modelo.addColumn("ID");
        modelo.addColumn("Nombre");
        modelo.addColumn("Usuario");
        modelo.addColumn("Rol");
        // Nota: NO mostramos la contraseña en la tabla por seguridad

        tablaUsuarios = new JTable(modelo);
        scroll.setViewportView(tablaUsuarios);

        // --- ACCIONES ---
        btnGuardar.addActionListener(e -> guardarUsuario());
        btnEliminar.addActionListener(e -> eliminarUsuario());

        cargarTabla(); // Llenar al inicio
    }

    private void addLabelAndField(String text, int y, JTextField field) {
        JLabel lbl = new JLabel(text);
        lbl.setBounds(20, y, 120, 25);
        add(lbl);
        field.setBounds(130, y, 150, 25);
        add(field);
    }

    private void cargarTabla() {
        modelo.setRowCount(0);
        UsuarioDAO dao = new UsuarioDAO();
        List<Usuario> lista = dao.listarUsuarios();

        for (Usuario u : lista) {
            modelo.addRow(new Object[]{
                    u.getId(), u.getNombre(), u.getUsername(), u.getRol()
            });
        }
    }

    private void guardarUsuario() {
        // Validar campos vacíos
        if (txtNombre.getText().isEmpty() || txtUsername.getText().isEmpty() || txtPassword.getPassword().length == 0) {
            JOptionPane.showMessageDialog(this, "Complete todos los campos");
            return;
        }

        Usuario u = new Usuario();
        u.setNombre(txtNombre.getText());
        u.setUsername(txtUsername.getText());
        u.setPassword(new String(txtPassword.getPassword())); // Convertir char[] a String
        u.setRol((String) cmbRol.getSelectedItem());

        UsuarioDAO dao = new UsuarioDAO();
        if (dao.registrarUsuario(u)) {
            JOptionPane.showMessageDialog(this, "Usuario registrado exitosamente");
            cargarTabla();
            limpiarCampos();
        } else {
            JOptionPane.showMessageDialog(this, "Error: Quizás el usuario ya existe.");
        }
    }

    private void eliminarUsuario() {
        int fila = tablaUsuarios.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario de la tabla");
            return;
        }

        int id = (int) modelo.getValueAt(fila, 0);

        // Confirmación de seguridad
        int confirm = JOptionPane.showConfirmDialog(this, "¿Seguro que desea eliminar a este usuario?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            UsuarioDAO dao = new UsuarioDAO();
            if (dao.eliminarUsuario(id)) {
                cargarTabla();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo eliminar.");
            }
        }
    }

    private void limpiarCampos() {
        txtNombre.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        cmbRol.setSelectedIndex(0);
    }
}