package vista.gui;

import app.Contexto;
import java.awt.Dimension;
import javax.swing.JFrame;

/**
 * Ventana principal de la aplicación con interfaz gráfica. Contiene el {@link PanelPrincipal}
 * (menú lateral, cabecera, secciones y barra de estado).
 */
public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    /**
     * @param ctx servicios de la aplicación, conectados a MySQL o a memoria
     */
    public VentanaPrincipal(Contexto ctx) {
        super("Cooperativa Agraria · Trazabilidad de cosechas");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setContentPane(new PanelPrincipal(ctx));
        setMinimumSize(new Dimension(1100, 680));
        setSize(1280, 780);
        setLocationRelativeTo(null);
    }
}
