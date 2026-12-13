package vista.gui;

/** Canal por el que los paneles avisan a la ventana principal de éxitos, errores y cambios de datos. */
interface Notificador {

    /** @param mensaje texto de confirmación que se muestra en la barra de estado */
    void exito(String mensaje);

    /** @param mensaje descripción del error que se muestra al usuario */
    void error(String mensaje);

    /** Indica que se modificaron datos y todos los paneles deben refrescarse. */
    void datosCambiaron();
}
