package org.example.view;

import org.example.dao.UsuarioDAO;
import org.example.dao.VentDAO;
import org.example.model.Usuario;
import org.example.model.Venta;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ReportesFrame extends JFrame {

    private JTable tablaVentas;
    private DefaultTableModel modelo;
    private JLabel lblTotalAcumulado;

    // Filtros
    private JComboBox<String> cmbPeriodo;
    private JComboBox<Usuario> cmbCajeros;

    public ReportesFrame() {
        setTitle("Historial de Ventas y Reportes");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- 1. PANEL SUPERIOR (FILTROS) ---
        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        panelFiltros.setBorder(BorderFactory.createTitledBorder("Filtros de Búsqueda"));
        panelFiltros.setBackground(new Color(240, 240, 240));

        // Combo Periodo
        panelFiltros.add(new JLabel("Periodo:"));
        cmbPeriodo = new JComboBox<>(new String[]{"Todos", "Hoy", "Esta Semana", "Este Mes"});
        panelFiltros.add(cmbPeriodo);

        // Combo Cajeros
        panelFiltros.add(new JLabel("Cajero:"));
        cmbCajeros = new JComboBox<>();
        cmbCajeros.setPreferredSize(new Dimension(200, 25));
        cargarCajeros(); // Metodo para llenar este combo
        panelFiltros.add(cmbCajeros);

        // Botón Buscar
        JButton btnFiltrar = new JButton("Filtrar / Buscar");
        btnFiltrar.setBackground(new Color(52, 152, 219));
        btnFiltrar.setForeground(Color.WHITE);
        panelFiltros.add(btnFiltrar);

        add(panelFiltros, BorderLayout.NORTH);

        // --- 2. TABLA ---
        modelo = new DefaultTableModel();
        modelo.addColumn("Folio");
        modelo.addColumn("Fecha");
        modelo.addColumn("Cajero");
        modelo.addColumn("Total");

        tablaVentas = new JTable(modelo);
        add(new JScrollPane(tablaVentas), BorderLayout.CENTER);

        // --- 3. TOTALES ---
        JPanel panelAbajo = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        lblTotalAcumulado = new JLabel("Ingresos Totales: $0.00");
        lblTotalAcumulado.setFont(new Font("Arial", Font.BOLD, 18));
        lblTotalAcumulado.setForeground(new Color(39, 174, 96));
        panelAbajo.add(lblTotalAcumulado);
        add(panelAbajo, BorderLayout.SOUTH);

        // --- ACCIONES ---
        btnFiltrar.addActionListener(e -> filtrarDatos());

        // Cargar todo al inicio
        filtrarDatos();
    }

    private void cargarCajeros() {
        cmbCajeros.removeAllItems();

        // Agregamos una opción ficticia para "Todos los cajeros"
        Usuario todos = new Usuario();
        todos.setId(0); // ID 0 representa "Todos"
        todos.setNombre("--- Todos ---");
        cmbCajeros.addItem(todos);

        UsuarioDAO dao = new UsuarioDAO();
        List<Usuario> lista = dao.listarUsuarios();
        for (Usuario u : lista) {
            cmbCajeros.addItem(u);
        }
    }

    private void filtrarDatos() {
        // 1. Obtener valores de los combos
        String periodo = (String) cmbPeriodo.getSelectedItem();
        Usuario usuarioSel = (Usuario) cmbCajeros.getSelectedItem();
        int idUsuario = (usuarioSel != null) ? usuarioSel.getId() : 0;

        // 2. Consultar BD
        VentDAO dao = new VentDAO();
        List<Venta> lista = dao.listarVentasConFiltros(periodo, idUsuario);

        // 3. Llenar tabla y sumar
        modelo.setRowCount(0);
        double sumaTotal = 0;

        for (Venta v : lista) {
            modelo.addRow(new Object[]{
                    v.getId(),
                    v.getFecha(),
                    v.getNombreUsuario(),
                    "$" + v.getTotal()
            });
            sumaTotal += v.getTotal();
        }

        lblTotalAcumulado.setText("Ingresos Filtrados: $" + String.format("%.2f", sumaTotal));

        if (lista.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No se encontraron ventas con esos filtros.");
        }
    }
}