package servicio;

import excepciones.CooperativaException;
import modelo.Despacho;
import modelo.EstadoLote;
import modelo.Lote;
import modelo.Trazabilidad;

/** Consulta la historia de un lote: quién lo entregó, cuándo y a dónde salió. */
public class TrazabilidadServicio {

    private final LoteServicio loteServicio;
    private final DespachoServicio despachoServicio;

    /**
     * @param loteServicio     servicio para buscar el lote y su productor
     * @param despachoServicio servicio para buscar el despacho del lote
     */
    public TrazabilidadServicio(LoteServicio loteServicio, DespachoServicio despachoServicio) {
        this.loteServicio = loteServicio;
        this.despachoServicio = despachoServicio;
    }

    /**
     * Reúne los datos de trazabilidad de un lote.
     *
     * @param codigo código del lote (no distingue mayúsculas)
     * @return el lote y, si ya salió, su despacho
     * @throws CooperativaException si el código está vacío, el lote no existe o falla el almacén
     */
    public Trazabilidad consultar(String codigo) throws CooperativaException {
        Lote lote = loteServicio.obtener(codigo);
        Despacho despacho = null;
        if (lote.getEstado() == EstadoLote.DESPACHADO) {
            despacho = despachoServicio.obtener(lote.getIdDespacho());
        }
        return new Trazabilidad(lote, despacho);
    }
}
