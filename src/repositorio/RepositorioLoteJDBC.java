package repositorio;

import excepciones.DatoInvalidoException;
import excepciones.ErrorPersistenciaException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import modelo.Lote;

/**
 * Almacena los lotes (mango, limón y banano) en la tabla lote de MySQL mediante
 * JDBC (clave: código). Al leer un lote se obtiene también su productor.
 */
public class RepositorioLoteJDBC implements Repositorio<Lote, String> {

    @Override
    public void guardar(Lote lote) throws ErrorPersistenciaException {
        boolean existe = existe(lote.getCodigo());
        String sql = existe
                ? "UPDATE lote SET dni_productor = ?, producto = ?, fecha_cosecha = ?, peso_kg = ?, organico = ?, "
                  + "estado = ?, variedad = ?, calibre = ?, grado_maduracion = ?, id_despacho = ? WHERE codigo = ?"
                : "INSERT INTO lote (dni_productor, producto, fecha_cosecha, peso_kg, organico, "
                  + "estado, variedad, calibre, grado_maduracion, id_despacho, codigo) "
                  + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = ConexionBD.obtener().prepareStatement(sql)) {
            MapeadorLote.asignarValores(ps, lote);
            ps.setString(11, lote.getCodigo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ErrorPersistenciaException("No se pudo guardar el lote: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Lote> buscarPorId(String codigo) throws ErrorPersistenciaException {
        try (PreparedStatement ps = ConexionBD.obtener()
                .prepareStatement(MapeadorLote.SELECT_LOTE + " WHERE l.codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(MapeadorLote.desdeFila(rs)) : Optional.empty();
            }
        } catch (SQLException | DatoInvalidoException | IllegalArgumentException e) {
            throw new ErrorPersistenciaException("No se pudo leer el lote: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminar(String codigo) throws ErrorPersistenciaException {
        try (PreparedStatement ps = ConexionBD.obtener().prepareStatement("DELETE FROM lote WHERE codigo = ?")) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new ErrorPersistenciaException("No se pudo eliminar el lote: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Lote> listar() throws ErrorPersistenciaException {
        List<Lote> lotes = new ArrayList<>();
        try (PreparedStatement ps = ConexionBD.obtener()
                .prepareStatement(MapeadorLote.SELECT_LOTE + " ORDER BY l.fecha_cosecha, l.codigo");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lotes.add(MapeadorLote.desdeFila(rs));
            }
        } catch (SQLException | DatoInvalidoException | IllegalArgumentException e) {
            throw new ErrorPersistenciaException("No se pudo leer la lista de lotes: " + e.getMessage(), e);
        }
        return lotes;
    }

    @Override
    public boolean existe(String codigo) throws ErrorPersistenciaException {
        try (PreparedStatement ps = ConexionBD.obtener().prepareStatement("SELECT 1 FROM lote WHERE codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new ErrorPersistenciaException("No se pudo consultar el lote: " + e.getMessage(), e);
        }
    }
}
