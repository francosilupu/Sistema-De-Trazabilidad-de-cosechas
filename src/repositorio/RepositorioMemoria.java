package repositorio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Implementación de {@link Repositorio} que guarda los elementos en un mapa en
 * memoria. Obtiene el identificador de cada elemento con una función recibida
 * en el constructor, por eso sirve para cualquier tipo de entidad.
 *
 * @param <T> tipo de elemento almacenado
 * @param <K> tipo del identificador del elemento
 */
public class RepositorioMemoria<T, K> implements Repositorio<T, K> {

    private final Map<K, T> datos = new LinkedHashMap<>();
    private final Function<T, K> extractorId;

    /**
     * @param extractorId función que devuelve el identificador de un elemento
     */
    public RepositorioMemoria(Function<T, K> extractorId) {
        this.extractorId = extractorId;
    }

    @Override
    public void guardar(T elemento) {
        datos.put(extractorId.apply(elemento), elemento);
    }

    @Override
    public Optional<T> buscarPorId(K id) {
        return Optional.ofNullable(datos.get(id));
    }

    @Override
    public boolean eliminar(K id) {
        return datos.remove(id) != null;
    }

    @Override
    public List<T> listar() {
        return new ArrayList<>(datos.values());
    }

    @Override
    public boolean existe(K id) {
        return datos.containsKey(id);
    }
}
