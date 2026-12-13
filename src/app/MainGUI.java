package app;

import javax.swing.SwingUtilities;
import repositorio.ConexionBD;
import vista.gui.Estilos;
import vista.gui.VentanaPrincipal;

/**
 * Punto de entrada de la aplicación con interfaz gráfica (Swing). Usa los mismos
 * servicios que el menú de consola, por lo que ambas versiones comparten la lógica
 * del negocio y la base de datos MySQL.
 */
public class MainGUI {

    /**
     * @param args argumentos de la línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Estilos.instalar();
            Contexto ctx = Contexto.crear();
            VentanaPrincipal ventana = new VentanaPrincipal(ctx);
            ventana.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent e) {
                    ConexionBD.cerrar();
                }
            });
            ventana.setVisible(true);
        });
    }
}
