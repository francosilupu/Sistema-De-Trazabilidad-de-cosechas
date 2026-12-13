package vista.gui;

import app.Contexto;
import excepciones.CooperativaException;
import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Base de los paneles de la interfaz: guarda el contexto y centraliza el manejo de errores. */
abstract class PanelBase extends JPanel {

    /** Operación que puede lanzar las excepciones propias del sistema. */
    @FunctionalInterface
    protected interface Accion {
        void ejecutar() throws CooperativaException;
    }

    protected final Contexto ctx;
    protected final Notificador nota;

    PanelBase(Contexto ctx, Notificador nota) {
        super(new BorderLayout());
        this.ctx = ctx;
        this.nota = nota;
        setOpaque(false);
        setBorder(new EmptyBorder(22, 28, 22, 28));
    }

    /** Vuelve a leer los datos y refresca lo que se muestra, sin borrar lo que el usuario está escribiendo. */
    abstract void actualizar();

    /**
     * Ejecuta una operación; si falla, muestra el mensaje al usuario sin cerrar la aplicación.
     *
     * @param accion operación a ejecutar
     * @return true si terminó sin errores
     */
    protected boolean ejecutar(Accion accion) {
        try {
            accion.ejecutar();
            return true;
        } catch (CooperativaException e) {
            nota.error(e.getMessage());
        } catch (RuntimeException e) {
            nota.error("Error inesperado: " + e);
        }
        return false;
    }
}
