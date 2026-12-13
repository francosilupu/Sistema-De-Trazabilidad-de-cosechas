package excepciones;

/**
 * Se lanza cuando falla el almacenamiento de los datos (por ejemplo, no hay
 * conexión con MySQL o una consulta SQL es rechazada). Hereda de
 * {@link CooperativaException}, de modo que la vista la captura junto con las demás.
 */
public class ErrorPersistenciaException extends CooperativaException {

    private static final long serialVersionUID = 1L;

    /**
     * @param mensaje descripción del error que se mostrará al usuario
     */
    public ErrorPersistenciaException(String mensaje) {
        super(mensaje);
    }

    /**
     * @param mensaje descripción del error que se mostrará al usuario
     * @param causa   excepción original (por ejemplo, una SQLException)
     */
    public ErrorPersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
