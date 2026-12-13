package excepciones;

/** Se lanza cuando se intenta registrar un elemento cuyo identificador ya existe. */
public class ElementoDuplicadoException extends CooperativaException {

    private static final long serialVersionUID = 1L;

    /**
     * @param mensaje explicación del duplicado detectado
     */
    public ElementoDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
