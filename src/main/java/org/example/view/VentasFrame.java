package org.example.view;

import org.example.controller.ReporteController;
import org.example.dao.ProductoDAO;
import org.example.dao.VentDAO;
import org.example.model.DetalleVenta;
import org.example.model.Producto;
import org.example.model.Usuario;
import org.example.model.Venta;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class VentasFrame extends JFrame {

    // Componentes Visuales
    private JComboBox<Producto> cmbProductos;
    private JTextField txtCantidad;
    private JTable tablaDetalle;
    private DefaultTableModel modeloTabla;
    private JLabel lblTotal;

    // Variables de Lógica
    private Usuario usuarioActual;
    private List<DetalleVenta> carrito;    // Lista para enviar a la BD
    private double totalVenta = 0.0;

    public VentasFrame(Usuario usuario) {
        this.usuarioActual = usuario;
        this.carrito = new ArrayList<>();

        // Configuración de la Ventana
        setTitle("Punto de Venta - Cajero: " + usuario.getNombre());
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ==========================================
        // 1. PANEL SUPERIOR (Selección de Producto)
        // ==========================================
        JPanel panelArriba = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        panelArriba.setBorder(BorderFactory.createTitledBorder("Agregar Producto"));
        panelArriba.setBackground(new Color(245, 245, 245));

        // Combo de Productos
        panelArriba.add(new JLabel("Producto:"));
        cmbProductos = new JComboBox<>();
        cmbProductos.setPreferredSize(new Dimension(300, 30));
        cargarProductos(); // Llenamos el combo al iniciar
        panelArriba.add(cmbProductos);

        // Campo Cantidad
        panelArriba.add(new JLabel("Cantidad:"));
        txtCantidad = new JTextField("1", 5);
        panelArriba.add(txtCantidad);

        // Botón Agregar
        JButton btnAgregar = new JButton("Agregar (+)");
        btnAgregar.setBackground(new Color(52, 152, 219)); // Azul
        btnAgregar.setForeground(Color.WHITE);
        panelArriba.add(btnAgregar);

        add(panelArriba, BorderLayout.NORTH);

        // ==========================================
        // 2. PANEL CENTRAL (Tabla / Carrito)
        // ==========================================
        // Inicializamos el Modelo primero
        modeloTabla = new DefaultTableModel();
        modeloTabla.addColumn("Producto");
        modeloTabla.addColumn("Precio Unit.");
        modeloTabla.addColumn("Cant.");
        modeloTabla.addColumn("Subtotal");

        // Inicializamos la Tabla pasándole el modelo (CRUCIAL)
        tablaDetalle = new JTable(modeloTabla);
        tablaDetalle.setRowHeight(25);

        // Ponemos la tabla dentro de un ScrollPane
        add(new JScrollPane(tablaDetalle), BorderLayout.CENTER);

        // ==========================================
        // 3. PANEL INFERIOR (Total y Cobrar)
        // ==========================================
        JPanel panelAbajo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 30, 20));
        panelAbajo.setBackground(new Color(230, 230, 230));

        lblTotal = new JLabel("TOTAL: $0.00");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 28));
        lblTotal.setForeground(new Color(192, 57, 43)); // Rojo oscuro
        panelAbajo.add(lblTotal);

        JButton btnCobrar = new JButton("COBRAR E IMPRIMIR");
        btnCobrar.setFont(new Font("Arial", Font.BOLD, 14));
        btnCobrar.setBackground(new Color(39, 174, 96)); // Verde
        btnCobrar.setForeground(Color.WHITE);
        btnCobrar.setPreferredSize(new Dimension(200, 50));
        panelAbajo.add(btnCobrar);

        add(panelAbajo, BorderLayout.SOUTH);

        // ==========================================
        // 4. ACCIONES (Listeners)
        // ==========================================
        btnAgregar.addActionListener(e -> agregarAlCarrito());
        btnCobrar.addActionListener(e -> realizarVenta());
    }

    // --- MÉTODOS DE LÓGICA ---

    private void cargarProductos() {
        // Limpiamos para evitar duplicados al recargar
        cmbProductos.removeAllItems();

        ProductoDAO dao = new ProductoDAO();
        List<Producto> lista = dao.listarProductos();

        for (Producto p : lista) {
            cmbProductos.addItem(p);
        }
    }

    private void agregarAlCarrito() {
        Producto pSeleccionado = (Producto) cmbProductos.getSelectedItem();

        if (pSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "No hay producto seleccionado");
            return;
        }

        try {
            int cantidad = Integer.parseInt(txtCantidad.getText());

            // Validaciones
            if (cantidad <= 0) {
                JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor a 0");
                return;
            }
            if (cantidad > pSeleccionado.getStock()) {
                JOptionPane.showMessageDialog(this, "Stock insuficiente. Disponibles: " + pSeleccionado.getStock());
                return;
            }

            // Cálculos
            double subtotal = pSeleccionado.getPrecioVenta() * cantidad;

            // 1. Crear Objeto Lógico (Para la BD)
            DetalleVenta detalle = new DetalleVenta();
            detalle.setIdProducto(pSeleccionado.getId()); // ¡IMPORTANTE: NO OLVIDAR ESTO!
            detalle.setNombreProducto(pSeleccionado.getNombre());
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(pSeleccionado.getPrecioVenta());
            detalle.setSubtotal(subtotal);

            // Agregar a la lista del carrito
            carrito.add(detalle);

            // 2. Agregar a la Tabla Visual
            modeloTabla.addRow(new Object[]{
                    pSeleccionado.getNombre(),
                    "$" + pSeleccionado.getPrecioVenta(),
                    cantidad,
                    "$" + String.format("%.2f", subtotal)
            });

            // 3. Actualizar Total
            totalVenta += subtotal;
            lblTotal.setText("TOTAL: $" + String.format("%.2f", totalVenta));

            // Resetear campo
            txtCantidad.setText("1");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese un número válido en cantidad");
        }
    }

    private void realizarVenta() {
        if (carrito.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El carrito está vacío");
            return;
        }

        // 1. Armar el objeto Venta
        Venta venta = new Venta();
        venta.setTotal(totalVenta);
        venta.setIdUsuario(usuarioActual.getId());
        venta.setDetalles(carrito);

        // 2. Enviar al DAO
        VentDAO dao = new VentDAO();

        // Recibimos el ID generado (INT), no un boolean
        int idVentaGenerada = dao.registrarVenta(venta);

        // 3. Verificar Éxito (Si el ID es mayor a 0, se guardó)
        if (idVentaGenerada > 0) {

            // Asignamos el ID real al objeto para el reporte
            venta.setId(idVentaGenerada);

            int respuesta = JOptionPane.showConfirmDialog(this,
                    "¡Venta #" + idVentaGenerada + " registrada!\n¿Desea generar el Ticket PDF?",
                    "Venta Exitosa",
                    JOptionPane.YES_NO_OPTION);

            if (respuesta == JOptionPane.YES_OPTION) {
                // Generar PDF
                ReporteController reporte = new ReporteController();
                reporte.generarReporteVenta(venta, carrito, usuarioActual.getNombre());
            }

            // Limpiar todo para la siguiente venta
            limpiarPantalla();

            // Recargar productos para actualizar el stock visual
            cargarProductos();

        } else {
            JOptionPane.showMessageDialog(this, "Error al registrar la venta.\nVerifique Stock o Conexión.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarPantalla() {
        carrito.clear();
        modeloTabla.setRowCount(0);
        totalVenta = 0.0;
        lblTotal.setText("TOTAL: $0.00");
        txtCantidad.setText("1");
    }
}