package servicio;

import excepciones.CooperativaException;
import excepciones.DatoInvalidoException;
import excepciones.ElementoDuplicadoException;
import excepciones.ElementoNoEncontradoException;
import excepciones.ErrorPersistenciaException;
import java.util.Comparator;
import java.util.List;
import modelo.Productor;
import repositorio.Repositorio;

/** Reglas de negocio de los productores: registro, búsqueda y listado. */
public class ProductorServicio {

    private final Repositorio<Productor, String> repositorio;

    /**
     * @param repositorio almacén donde se guardan los productores (clave: DNI)
     */
    public ProductorServicio(Repositorio<Productor, String> repositorio) {
        this.repositorio = repositorio;
    }

    /**
     * Registra un nuevo productor.
     *
     * @param dni      DNI de 8 dígitos
     * @param nombre   nombre completo
     * @param distrito distrito de la parcela
     * @return el productor registrado
     * @throws CooperativaException si los datos son inválidos o el DNI ya está registrado
     */
    public Productor registrar(String dni, String nombre, String distrito) throws CooperativaException {
        Productor productor = new Productor(dni, nombre, distrito);
        if (repositorio.existe(productor.getDni())) {
            throw new ElementoDuplicadoException("Ya existe un productor con DNI " + productor.getDni() + ".");
        }
        repositorio.guardar(productor);
        return productor;
    }

    /**
     * Busca un productor por su DNI.
     *
     * @param dni DNI buscado
     * @return el productor encontrado
     * @throws CooperativaException si el DNI está vacío o no existe un productor con ese DNI
     */
    public Productor obtener(String dni) throws CooperativaException {
        if (dni == null || dni.trim().isEmpty()) {
            throw new DatoInvalidoException("Debe ingresar un DNI.");
        }
        String clave = dni.trim();
        return repositorio.buscarPorId(clave)
                .orElseThrow(() -> new ElementoNoEncontradoException("No existe un productor con DNI " + clave + "."));
    }

    /**
     * @return los productores ordenados alfabéticamente por nombre
     * @throws ErrorPersistenciaException si falla la lectura del almacén
     */
    public List<Productor> listarPorNombre() throws ErrorPersistenciaException {
        return repositorio.listar().stream()
                .sorted(Comparator.comparing(Productor::getNombre, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }
}
