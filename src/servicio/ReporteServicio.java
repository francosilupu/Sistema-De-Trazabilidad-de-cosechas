package servicio;

import excepciones.ErrorPersistenciaException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import modelo.EstadoLote;
import modelo.Lote;
import modelo.Productor;

/**
 * Reportes de gestión sobre los lotes registrados. Todos se calculan con
 * expresiones lambda y Stream API: se agrupa, se suma y se ordena.
 */
public class ReporteServicio {

    private final LoteServicio loteServicio;

    /**
     * @param loteServicio servicio del que se obtienen los lotes
     */
    public ReporteServicio(LoteServicio loteServicio) {
        this.loteServicio = loteServicio;
    }

    /**
     * @return peso neto total por producto, de mayor a menor
     * @throws ErrorPersistenciaException si falla la lectura del almacén
     */
    public List<Map.Entry<String, Double>> pesoNetoPorProducto() throws ErrorPersistenciaException {
        Map<String, Double> totales = loteServicio.listarPorFecha().stream()
                .collect(Collectors.groupingBy(Lote::getProducto, Collectors.summingDouble(Lote::pesoNeto)));
        return ranking(totales, Comparator.naturalOrder());
    }

    /**
     * @param limite cantidad máxima de productores a devolver
     * @return los productores con más peso bruto entregado, de mayor a menor
     * @throws ErrorPersistenciaException si falla la lectura del almacén
     */
    public List<Map.Entry<Productor, Double>> productoresConMasPeso(int limite) throws ErrorPersistenciaException {
        Map<Productor, Double> totales = loteServicio.listarPorFecha().stream()
                .collect(Collectors.groupingBy(Lote::getProductor, Collectors.summingDouble(Lote::getPesoKg)));
        return ranking(totales, Comparator.comparing(Productor::getNombre)).stream()
                .limit(limite)
                .toList();
    }

    /**
     * @return valor estimado total por distrito del productor, de mayor a menor
     * @throws ErrorPersistenciaException si falla la lectura del almacén
     */
    public List<Map.Entry<String, Double>> valorEstimadoPorDistrito() throws ErrorPersistenciaException {
        Map<String, Double> totales = loteServicio.listarPorFecha().stream()
                .collect(Collectors.groupingBy(l -> l.getProductor().getDistrito(),
                        Collectors.summingDouble(Lote::valorEstimado)));
        return ranking(totales, Comparator.naturalOrder());
    }

    /**
     * @return los lotes orgánicos que aún no han salido en un despacho, por fecha de cosecha
     * @throws ErrorPersistenciaException si falla la lectura del almacén
     */
    public List<Lote> organicosSinDespachar() throws ErrorPersistenciaException {
        return loteServicio.listarPorFecha().stream()
                .filter(Lote::isOrganico)
                .filter(l -> l.getEstado() == EstadoLote.RECIBIDO)
                .toList();
    }

    /** Ordena los totales de mayor a menor y, si empatan, por la clave. */
    private static <K> List<Map.Entry<K, Double>> ranking(Map<K, Double> totales, Comparator<K> desempate) {
        return totales.entrySet().stream()
                .sorted((a, b) -> {
                    int porValor = Double.compare(b.getValue(), a.getValue());
                    return porValor != 0 ? porValor : desempate.compare(a.getKey(), b.getKey());
                })
                .toList();
    }
}
