package servicio;

import excepciones.CooperativaException;
import excepciones.DatoInvalidoException;
import excepciones.ElementoNoEncontradoException;
import excepciones.ErrorPersistenciaException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import modelo.Despacho;
import modelo.EstadoLote;
import modelo.Lote;
import repositorio.Repositorio;

/** Reglas de negocio de los despachos: agrupar lotes recibidos y consultarlos. */
public class DespachoServicio {

    private final Repositorio<Despacho, Integer> repositorio;
    private final LoteServicio loteServicio;

    /**
     * @param repositorio  almacén donde se guardan los despachos (clave: número de despacho)
     * @param loteServicio servicio usado para buscar los lotes que se despachan
     */
    public DespachoServicio(Repositorio<Despacho, Integer> repositorio, LoteServicio loteServicio) {
        this.repositorio = repositorio;
        this.loteServicio = loteServicio;
    }

    /**
     * Registra un despacho con los lotes indicados. Primero se comprueba que todos
     * los lotes existan, no se repitan y estén en estado RECIBIDO; solo entonces
     * se marcan como DESPACHADO y se guarda el despacho, de modo que un error no
     * deja el despacho a medias.
     *
     * @param fecha   fecha de salida (no puede ser futura)
     * @param destino lugar de destino (3 a 60 caracteres)
     * @param codigos códigos de los lotes que salen (al menos uno)
     * @return el despacho registrado, con su número asignado
     * @throws CooperativaException si algún dato es inválido, un lote no existe, se repite o ya fue despachado
     */
    public Despacho registrar(LocalDate fecha, String destino, List<String> codigos) throws CooperativaException {
        if (codigos == null || codigos.isEmpty()) {
            throw new DatoInvalidoException("Debe incluir al menos un lote en el despacho.");
        }
        Despacho despacho = new Despacho(siguienteNumero(), fecha, destino);

        List<Lote> lotes = new ArrayList<>();
        Set<String> vistos = new HashSet<>();
        for (String codigo : codigos) {
            Lote lote = loteServicio.obtener(codigo);
            if (!vistos.add(lote.getCodigo())) {
                throw new DatoInvalidoException("El lote " + lote.getCodigo() + " está repetido en el despacho.");
            }
            if (lote.getEstado() == EstadoLote.DESPACHADO) {
                throw new DatoInvalidoException("El lote " + lote.getCodigo() + " ya fue despachado.");
            }
            lotes.add(lote);
        }
        for (Lote lote : lotes) {
            despacho.agregarLote(lote);
        }
        repositorio.guardar(despacho);
        return despacho;
    }

    /**
     * Busca un despacho por su número.
     *
     * @param id número del despacho
     * @return el despacho encontrado, con sus lotes
     * @throws CooperativaException si no existe o falla la lectura del almacén
     */
    public Despacho obtener(int id) throws CooperativaException {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new ElementoNoEncontradoException("No existe el despacho #" + id + "."));
    }

    /**
     * @return todos los despachos ordenados por número
     * @throws ErrorPersistenciaException si falla la lectura del almacén
     */
    public List<Despacho> listar() throws ErrorPersistenciaException {
        return repositorio.listar().stream()
                .sorted(Comparator.comparingInt(Despacho::getId))
                .toList();
    }

    private int siguienteNumero() throws ErrorPersistenciaException {
        return repositorio.listar().stream().mapToInt(Despacho::getId).max().orElse(0) + 1;
    }
}
