package repositorio;

import excepciones.ErrorPersistenciaException;
import java.util.List;
import java.util.Optional;

/**
 * Contrato genérico de almacenamiento. Los servicios dependen de esta interfaz
 * y no de una clase concreta, por lo que la misma lógica del negocio funciona
 * con el almacén en memoria ({@link RepositorioMemoria}) o con MySQL mediante
 * JDBC, sin modificar los servicios.
 *
 * @param <T> tipo de elemento almacenado
 * @param <K> tipo del identificador del elemento
 */
public interface Repositorio<T, K> {

    /**
     * Guarda el elemento; si ya existe uno con el mismo identificador, lo reemplaza.
     *
     * @param elemento elemento a guardar
     * @throws ErrorPersistenciaException si el almacén rechaza la operación
     */
    void guardar(T elemento) throws ErrorPersistenciaException;

    /**
     * @param id identificador buscado
     * @return el elemento con ese identificador, o vacío si no existe
     * @throws ErrorPersistenciaException si el almacén rechaza la operación
     */
    Optional<T> buscarPorId(K id) throws ErrorPersistenciaException;

    /**
     * @param id identificador del elemento a eliminar
     * @return true si existía el elemento y fue eliminado
     * @throws ErrorPersistenciaException si el almacén rechaza la operación
     */
    boolean eliminar(K id) throws ErrorPersistenciaException;

    /**
     * @return copia de la lista de todos los elementos
     * @throws ErrorPersistenciaException si el almacén rechaza la operación
     */
    List<T> listar() throws ErrorPersistenciaException;

    /**
     * @param id identificador buscado
     * @return true si existe un elemento con ese identificador
     * @throws ErrorPersistenciaException si el almacén rechaza la operación
     */
    boolean existe(K id) throws ErrorPersistenciaException;
}
