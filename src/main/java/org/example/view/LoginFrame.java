package org.example.view;

import org.example.dao.UsuarioDAO;
import org.example.model.Usuario;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginFrame extends JFrame {

    private JTextField txtUser;
    private JPasswordField txtPass;
    private JButton btnLogin;

    public LoginFrame() {
        // 1. Configuración básica de la ventana
        setTitle("Sistema POS - Login");
        setSize(350, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centrar en pantalla
        setLayout(null); // Diseño absoluto (para ubicar cosas con coordenadas x,y)
        setResizable(false);

        // 2. Componentes (Etiquetas y Cajas de texto)
        JLabel lblTitulo = new JLabel("INICIAR SESIÓN");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setBounds(100, 20, 200, 25);
        add(lblTitulo);

        JLabel lblUser = new JLabel("Usuario:");
        lblUser.setBounds(40, 70, 80, 25);
        add(lblUser);

        txtUser = new JTextField();
        txtUser.setBounds(110, 70, 180, 25);
        add(txtUser);

        JLabel lblPass = new JLabel("Contraseña:");
        lblPass.setBounds(40, 110, 80, 25);
        add(lblPass);

        txtPass = new JPasswordField();
        txtPass.setBounds(110, 110, 180, 25);
        add(txtPass);

        // 3. Botón de Entrar
        btnLogin = new JButton("Ingresar");
        btnLogin.setBounds(110, 160, 180, 30);
        btnLogin.setBackground(new Color(60, 120, 200)); // Un azul bonito
        btnLogin.setForeground(Color.WHITE);
        add(btnLogin);

        // --- 4. LA MAGIA: CONECTAR BOTÓN CON DAO ---
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                validarLogin();
            }
        });
    }

    private void validarLogin() {
        // A. Capturamos lo que escribió el usuario
        String usuario = txtUser.getText();
        String password = new String(txtPass.getPassword());

        // B. Validaciones básicas (que no esté vacío)
        if (usuario.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor llene todos los campos.");
            return;
        }

        // C. Llamamos al DAO (Tu lógica blindada)
        UsuarioDAO dao = new UsuarioDAO();
        Usuario usuarioLogueado = dao.login(usuario, password);

        // D. Decidimos qué hacer
            if (usuarioLogueado != null) {
                // 1. Cerramos la ventana de Login (para que no estorbe)
                this.dispose();

                // 2. Abrimos el Dashboard pasándole el usuario
                DashboardFrame menu = new DashboardFrame(usuarioLogueado);
                menu.setVisible(true);

            }else {
            JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}