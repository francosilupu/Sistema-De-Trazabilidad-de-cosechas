package modelo;

import excepciones.DatoInvalidoException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Salida de uno o más lotes hacia un destino (planta de empaque, mercado, etc.).
 * Un despacho agrupa lotes; cada lote pertenece como máximo a un despacho.
 */
public class Despacho {

    private final int id;
    private final LocalDate fecha;
    private final String destino;
    private final List<Lote> lotes = new ArrayList<>();

    /**
     * @param id      número correlativo del despacho (mayor que 0)
     * @param fecha   fecha de salida (no puede ser futura)
     * @param destino lugar de destino (entre 3 y 60 caracteres)
     * @throws DatoInvalidoException si algún dato no cumple las reglas
     */
    public Despacho(int id, LocalDate fecha, String destino) throws DatoInvalidoException {
        if (id <= 0) {
            throw new DatoInvalidoException("El número de despacho debe ser mayor que 0.");
        }
        if (fecha == null || fecha.isAfter(LocalDate.now())) {
            throw new DatoInvalidoException("La fecha del despacho no puede ser posterior a hoy.");
        }
        if (destino == null || destino.trim().length() < 3 || destino.trim().length() > 60) {
            throw new DatoInvalidoException("El destino debe tener entre 3 y 60 caracteres.");
        }
        this.id = id;
        this.fecha = fecha;
        this.destino = destino.trim();
    }

    /**
     * Agrega un lote al despacho. Si el lote estaba RECIBIDO, pasa a DESPACHADO
     * y queda asociado a este despacho. Un lote que ya pertenece a este mismo
     * despacho (por ejemplo, al reconstruirlo desde la base de datos) se acepta
     * sin cambiar su estado.
     *
     * @param lote lote que sale en este despacho
     * @throws DatoInvalidoException si el lote es nulo, ya está en la lista o ya fue despachado en otro despacho
     */
    public void agregarLote(Lote lote) throws DatoInvalidoException {
        if (lote == null) {
            throw new DatoInvalidoException("No se puede despachar un lote nulo.");
        }
        if (lotes.contains(lote)) {
            throw new DatoInvalidoException("El lote " + lote.getCodigo() + " ya está incluido en este despacho.");
        }
        if (lote.getEstado() == EstadoLote.RECIBIDO) {
            lote.marcarDespachado(id);
        } else if (!Integer.valueOf(id).equals(lote.getIdDespacho())) {
            throw new DatoInvalidoException("El lote " + lote.getCodigo() + " ya fue despachado.");
        }
        lotes.add(lote);
    }

    /** @return suma del peso neto de los lotes del despacho, en kilogramos */
    public double pesoNetoTotal() {
        return lotes.stream().mapToDouble(Lote::pesoNeto).sum();
    }

    /** @return suma del valor estimado de los lotes del despacho, en soles */
    public double valorTotal() {
        return Math.round(lotes.stream().mapToDouble(Lote::valorEstimado).sum() * 100) / 100.0;
    }

    /** @return número del despacho */
    public int getId() {
        return id;
    }

    /** @return fecha de salida */
    public LocalDate getFecha() {
        return fecha;
    }

    /** @return destino del despacho */
    public String getDestino() {
        return destino;
    }

    /** @return lista de solo lectura con los lotes del despacho */
    public List<Lote> getLotes() {
        return Collections.unmodifiableList(lotes);
    }
}
