package excepciones;

/** Se lanza cuando un dato ingresado no cumple las reglas de validación. */
public class DatoInvalidoException extends CooperativaException {

    private static final long serialVersionUID = 1L;

    /**
     * @param mensaje explicación de la regla que no se cumplió
     */
    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
