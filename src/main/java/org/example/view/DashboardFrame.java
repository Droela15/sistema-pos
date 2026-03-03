package org.example.view;

import org.example.model.Usuario;
import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {

    private Usuario usuarioActual;

    public DashboardFrame(Usuario usuario) {
        this.usuarioActual = usuario;

        // 1. Configuración de la ventana
        setTitle("Sistema POS - Menú Principal [" + usuario.getRol() + "]");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        

        // 2. Encabezado (Bienvenida)
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(50, 50, 50)); // Gris oscuro
        headerPanel.setPreferredSize(new Dimension(800, 60));

        JLabel lblBienvenida = new JLabel("Bienvenido: " + usuario.getNombre() + " | Rol: " + usuario.getRol());
        lblBienvenida.setForeground(Color.WHITE);
        lblBienvenida.setFont(new Font("Arial", Font.BOLD, 16));
        headerPanel.add(lblBienvenida);

        add(headerPanel, BorderLayout.NORTH);

        // 3. Panel de Botones (Grid 2x2 para empezar)
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(2, 2, 20, 20)); // Filas, Cols, gapH, gapV
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        // --- CREACIÓN DE BOTONES ---
        JButton btnVentas = crearBoton("PUNTO DE VENTA", new Color(46, 204, 113));
        btnVentas.addActionListener(e->{
            VentasFrame ventanaVentas = new VentasFrame(usuarioActual);
            ventanaVentas.setVisible(true);
        });

        JButton btnProductos = crearBoton("INVENTARIO (Productos)", new Color(52, 152, 219));
        // Acción para abrir Inventario
        btnProductos.addActionListener(e -> {
            ProductosFrame ventanaProductos = new ProductosFrame();
            ventanaProductos.setVisible(true);
            // No hacemos 'this.dispose()' porque queremos volver al menú al cerrar la de productos
            // Opcional: ventanaProductos.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        });

        JButton btnReportes = crearBoton("REPORTES", new Color(155, 89, 182));
        // Acción para abrir Reportes
        btnReportes.addActionListener(e -> {
            ReportesFrame ventanaReportes = new ReportesFrame();
            ventanaReportes.setVisible(true);
        });

        JButton btnUsuarios = crearBoton("GESTIÓN USUARIOS", new Color(230, 126, 34));
        // Acción para abrir Gestión de Usuarios
        btnUsuarios.addActionListener(e -> {
            UsuariosFrame ventanaUsuarios = new UsuariosFrame();
            ventanaUsuarios.setVisible(true);
        });

        // --- LÓGICA DE ROLES (SEGURIDAD) ---
        // Si es CAJERO, bloqueamos lo que no debe tocar
        if ("CAJERO".equalsIgnoreCase(usuario.getRol())) {
            btnProductos.setEnabled(false); // No puede editar inventario
            btnProductos.setToolTipText("Solo Administradores");

            btnReportes.setEnabled(false);  // Reportes complejos bloqueados (según tu requerimiento)

            btnUsuarios.setEnabled(false);  // No puede crear otros usuarios
        }

        // Agregamos botones al panel
        buttonPanel.add(btnVentas);
        buttonPanel.add(btnProductos);
        buttonPanel.add(btnReportes);
        buttonPanel.add(btnUsuarios);

        add(buttonPanel, BorderLayout.CENTER);
    }

    // Método auxiliar para diseñar botones bonitos rápido
    private JButton crearBoton(String texto, Color colorFondo) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setBackground(colorFondo);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }
}