package excepciones;

/**
 * Excepción base del sistema. Todas las excepciones propias de la cooperativa
 * heredan de esta clase, de modo que la vista pueda capturarlas en un solo bloque.
 */
public class CooperativaException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * @param mensaje descripción del error que se mostrará al usuario
     */
    public CooperativaException(String mensaje) {
        super(mensaje);
    }

    /**
     * @param mensaje descripción del error que se mostrará al usuario
     * @param causa   excepción original que provocó el error
     */
    public CooperativaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
