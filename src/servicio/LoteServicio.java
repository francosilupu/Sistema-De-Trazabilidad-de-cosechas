package servicio;

import excepciones.CooperativaException;
import excepciones.DatoInvalidoException;
import excepciones.ElementoDuplicadoException;
import excepciones.ElementoNoEncontradoException;
import excepciones.ErrorPersistenciaException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import modelo.CalibreLimon;
import modelo.Lote;
import modelo.LoteBanano;
import modelo.LoteLimon;
import modelo.LoteMango;
import modelo.Productor;
import modelo.VariedadMango;
import repositorio.Repositorio;

/** Reglas de negocio de los lotes de cosecha: registro, búsqueda y consulta de valor. */
public class LoteServicio {

    private final Repositorio<Lote, String> repositorio;
    private final ProductorServicio productorServicio;

    /**
     * @param repositorio       almacén donde se guardan los lotes (clave: código)
     * @param productorServicio servicio usado para comprobar que el productor existe
     */
    public LoteServicio(Repositorio<Lote, String> repositorio, ProductorServicio productorServicio) {
        this.repositorio = repositorio;
        this.productorServicio = productorServicio;
    }

    /**
     * Registra un lote de mango.
     *
     * @param codigo         código del lote
     * @param dniProductor   DNI del productor, que debe estar registrado
     * @param fechaCosecha   fecha de cosecha
     * @param pesoKg         peso bruto en kilogramos
     * @param organico       true si el lote es orgánico
     * @param variedad       variedad de mango
     * @return el lote registrado
     * @throws CooperativaException si hay datos inválidos, el productor no existe o el código está repetido
     */
    public Lote registrarMango(String codigo, String dniProductor, LocalDate fechaCosecha,
                               double pesoKg, boolean organico, VariedadMango variedad) throws CooperativaException {
        Productor productor = productorServicio.obtener(dniProductor);
        return guardarNuevo(new LoteMango(codigo, productor, fechaCosecha, pesoKg, organico, variedad));
    }

    /**
     * Registra un lote de limón.
     *
     * @param codigo         código del lote
     * @param dniProductor   DNI del productor, que debe estar registrado
     * @param fechaCosecha   fecha de cosecha
     * @param pesoKg         peso bruto en kilogramos
     * @param organico       true si el lote es orgánico
     * @param calibre        calibre del limón
     * @return el lote registrado
     * @throws CooperativaException si hay datos inválidos, el productor no existe o el código está repetido
     */
    public Lote registrarLimon(String codigo, String dniProductor, LocalDate fechaCosecha,
                               double pesoKg, boolean organico, CalibreLimon calibre) throws CooperativaException {
        Productor productor = productorServicio.obtener(dniProductor);
        return guardarNuevo(new LoteLimon(codigo, productor, fechaCosecha, pesoKg, organico, calibre));
    }

    /**
     * Registra un lote de banano.
     *
     * @param codigo          código del lote
     * @param dniProductor    DNI del productor, que debe estar registrado
     * @param fechaCosecha    fecha de cosecha
     * @param pesoKg          peso bruto en kilogramos
     * @param organico        true si el lote es orgánico
     * @param gradoMaduracion grado de maduración (1 a 7)
     * @return el lote registrado
     * @throws CooperativaException si hay datos inválidos, el productor no existe o el código está repetido
     */
    public Lote registrarBanano(String codigo, String dniProductor, LocalDate fechaCosecha,
                                double pesoKg, boolean organico, int gradoMaduracion) throws CooperativaException {
        Productor productor = productorServicio.obtener(dniProductor);
        return guardarNuevo(new LoteBanano(codigo, productor, fechaCosecha, pesoKg, organico, gradoMaduracion));
    }

    /**
     * Busca un lote por su código.
     *
     * @param codigo código buscado (no distingue mayúsculas)
     * @return el lote encontrado
     * @throws CooperativaException si el código está vacío o no existe
     */
    public Lote obtener(String codigo) throws CooperativaException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new DatoInvalidoException("Debe ingresar un código de lote.");
        }
        String clave = codigo.trim().toUpperCase();
        return repositorio.buscarPorId(clave)
                .orElseThrow(() -> new ElementoNoEncontradoException("No existe el lote " + clave + "."));
    }

    /**
     * @return todos los lotes ordenados por fecha de cosecha y, a igual fecha, por código
     * @throws ErrorPersistenciaException si falla la lectura del almacén
     */
    public List<Lote> listarPorFecha() throws ErrorPersistenciaException {
        return repositorio.listar().stream()
                .sorted(Comparator.comparing(Lote::getFechaCosecha).thenComparing(Lote::getCodigo))
                .toList();
    }

    /**
     * Busca lotes cuyo producto contenga el texto indicado.
     *
     * @param texto parte del nombre del producto (por ejemplo, "man")
     * @return lotes que coinciden, ordenados por fecha de cosecha
     * @throws CooperativaException si el texto está vacío o falla la lectura del almacén
     */
    public List<Lote> buscarPorProducto(String texto) throws CooperativaException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new DatoInvalidoException("Debe ingresar el producto a buscar.");
        }
        String criterio = texto.trim().toLowerCase();
        return listarPorFecha().stream()
                .filter(l -> l.getProducto().toLowerCase().contains(criterio))
                .toList();
    }

    private Lote guardarNuevo(Lote lote) throws CooperativaException {
        if (repositorio.existe(lote.getCodigo())) {
            throw new ElementoDuplicadoException("Ya existe un lote con código " + lote.getCodigo() + ".");
        }
        repositorio.guardar(lote);
        return lote;
    }
}
