package org.example.controller;

import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.view.JasperViewer;
import org.example.model.DetalleVenta;
import org.example.model.Venta;

import javax.swing.*;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReporteController {
    public void generarReporteVenta(Venta venta,List<DetalleVenta> detalles, String nombreCajero){
        try {
            // Cargar el archivo JRXML desde los recursos
            InputStream reporteStream = getClass().getResourceAsStream("/ticket_venta.jrxml");

            if (reporteStream == null){
                System.out.println("El archivo del reporte no se encontró");
                return;
            }
            // Compilar el reporte
            JasperReport jasperReport = JasperCompileManager.compileReport(reporteStream);

            //pasar los parametros (cabecera)
            Map<String, Object> parametros = new HashMap<>(); // Mapa para los parámetros
            parametros.put("idVenta", venta.getId());
            parametros.put("total", venta.getTotal());
            parametros.put("cajero", nombreCajero);

            //pasar la lista de detalles(cuerpo)
            JRBeanCollectionDataSource datos = new JRBeanCollectionDataSource(detalles);

            // Llenar el reporte con los datos y parámetros
            JasperPrint print = JasperFillManager.fillReport(jasperReport, parametros, datos);

            // Mostrar el reporte en un visor
            JasperViewer viewer =  new JasperViewer(print, false);
            viewer.setTitle("Ticket de Venta");
            viewer.setVisible(true);

            // Opcional: Guardar el reporte como PDF
            JasperExportManager.exportReportToPdfFile(print, "ticket_"+venta.getId()+".pdf");
        } catch (JRException e){
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,"Error al generar el reporte: " + e.getMessage());
        }
    }
}
