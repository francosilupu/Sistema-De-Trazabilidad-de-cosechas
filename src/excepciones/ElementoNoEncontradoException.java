package excepciones;

/** Se lanza cuando se busca un elemento por su identificador y no existe. */
public class ElementoNoEncontradoException extends CooperativaException {

    private static final long serialVersionUID = 1L;

    /**
     * @param mensaje explicación de qué elemento no se encontró
     */
    public ElementoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
