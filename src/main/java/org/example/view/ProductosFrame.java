package org.example.view;

import org.example.dao.ProductoDAO;
import org.example.model.Producto;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProductosFrame extends JFrame {

    private JTextField txtNombre, txtDesc, txtPCompra, txtPVenta, txtStock;
    private JTable tablaProductos;
    private DefaultTableModel modeloTabla;
    private ProductoDAO productoDAO;

    public ProductosFrame() {
        productoDAO = new ProductoDAO();

        setTitle("Gestión de Inventario");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setLayout(null);

        // --- PANEL IZQUIERDO (FORMULARIO) ---
        JLabel lblTitulo = new JLabel("Nuevo Producto");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitulo.setBounds(20, 10, 200, 20);
        add(lblTitulo);

        addLabelAndField("Nombre:", 50, txtNombre = new JTextField());
        addLabelAndField("Descripción:", 90, txtDesc = new JTextField());
        addLabelAndField("Precio Compra:", 130, txtPCompra = new JTextField());
        addLabelAndField("Precio Venta:", 170, txtPVenta = new JTextField());
        addLabelAndField("Stock:", 210, txtStock = new JTextField());

        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.setBounds(80, 260, 150, 30);
        btnGuardar.setBackground(new Color(46, 204, 113));
        btnGuardar.setForeground(Color.WHITE);
        add(btnGuardar);

        JButton btnEliminar = new JButton("Eliminar Seleccionado");
        btnEliminar.setBounds(400, 420, 200, 30);
        btnEliminar.setBackground(new Color(231, 76, 60));
        btnEliminar.setForeground(Color.WHITE);
        add(btnEliminar);

        // --- PANEL DERECHO (TABLA) ---
        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setBounds(300, 50, 550, 350);
        add(scrollPane);

        tablaProductos = new JTable();
        modeloTabla = new DefaultTableModel();
        // Definimos columnas
        modeloTabla.addColumn("ID");
        modeloTabla.addColumn("Nombre");
        modeloTabla.addColumn("P. Venta");
        modeloTabla.addColumn("Stock");
        tablaProductos.setModel(modeloTabla);
        scrollPane.setViewportView(tablaProductos);

        // --- FUNCIONALIDAD ---
        cargarTabla(); // Cargar datos al abrir

        // Acción Guardar
        btnGuardar.addActionListener(e -> guardarProducto());

        // Acción Eliminar
        btnEliminar.addActionListener(e -> eliminarProducto());
    }

    // Método auxiliar para poner etiquetas y campos rápido
    private void addLabelAndField(String text, int y, JTextField field) {
        JLabel lbl = new JLabel(text);
        lbl.setBounds(20, y, 100, 25);
        add(lbl);
        field.setBounds(120, y, 150, 25);
        add(field);
    }

    private void cargarTabla() {
        // Limpiar tabla actual
        modeloTabla.setRowCount(0);

        // Traer datos de la BD
        List<Producto> lista = productoDAO.listarProductos();

        // Llenar tabla
        for (Producto p : lista) {
            modeloTabla.addRow(new Object[]{
                    p.getId(), p.getNombre(), p.getPrecioVenta(), p.getStock()
            });
        }
    }

    private void guardarProducto() {
        try {
            Producto p = new Producto();
            p.setNombre(txtNombre.getText());
            p.setDescripcion(txtDesc.getText());
            p.setPrecioCompra(Double.parseDouble(txtPCompra.getText()));
            p.setPrecioVenta(Double.parseDouble(txtPVenta.getText()));
            p.setStock(Integer.parseInt(txtStock.getText()));

            if (productoDAO.guardar(p)) {
                JOptionPane.showMessageDialog(this, "Producto Guardado!");
                cargarTabla(); // Refrescar la tabla
                // Limpiar campos
                txtNombre.setText(""); txtDesc.setText(""); txtPCompra.setText("");
                txtPVenta.setText(""); txtStock.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Error al guardar");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Por favor revise los números (Precios/Stock).");
        }
    }

    private void eliminarProducto() {
        int fila = tablaProductos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto de la tabla");
            return;
        }

        // Obtener ID de la fila seleccionada (columna 0)
        int id = (int) modeloTabla.getValueAt(fila, 0);

        if (productoDAO.eliminar(id)) {
            JOptionPane.showMessageDialog(this, "Producto eliminado");
            cargarTabla();
        }
    }
}