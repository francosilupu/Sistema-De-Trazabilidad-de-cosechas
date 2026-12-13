package modelo;

/**
 * Resultado de consultar la trazabilidad de un lote: el lote (con su productor)
 * y, si ya salió del centro de acopio, el despacho en el que salió.
 *
 * @param lote     lote consultado
 * @param despacho despacho del lote, o null si el lote aún no se despacha
 */
public record Trazabilidad(Lote lote, Despacho despacho) {

    /** @return true si el lote ya salió en un despacho */
    public boolean fueDespachado() {
        return despacho != null;
    }
}
