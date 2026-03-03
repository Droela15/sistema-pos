package org.example;

import org.example.view.LoginFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {

        // Ejecutar la interfaz en el hilo correcto de eventos
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // Instanciamos y mostramos la ventana
                LoginFrame login = new LoginFrame();
                login.setVisible(true);
            }

        });
    }
}