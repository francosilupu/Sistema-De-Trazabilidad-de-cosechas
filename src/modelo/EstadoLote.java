package modelo;

/** Estado de un lote dentro del flujo de la cooperativa. */
public enum EstadoLote {
    /** El lote fue recibido en el centro de acopio y aún no sale. */
    RECIBIDO,
    /** El lote ya fue incluido en un despacho. */
    DESPACHADO
}
