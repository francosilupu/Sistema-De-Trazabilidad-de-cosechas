package repositorio;

import excepciones.DatoInvalidoException;
import excepciones.ErrorPersistenciaException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import modelo.Despacho;
import modelo.EstadoLote;
import modelo.Lote;

/**
 * Almacena los despachos en la tabla despacho de MySQL mediante JDBC (clave:
 * número de despacho). Al guardar un despacho también se actualiza el estado
 * y el despacho de sus lotes, todo en una sola transacción: o se guarda todo
 * o no se guarda nada.
 */
public class RepositorioDespachoJDBC implements Repositorio<Despacho, Integer> {

    @Override
    public void guardar(Despacho despacho) throws ErrorPersistenciaException {
        Connection c = ConexionBD.obtener();
        boolean autoCommitAnterior = true;
        try {
            autoCommitAnterior = c.getAutoCommit();
            c.setAutoCommit(false);

            String sql = existeEn(c, despacho.getId())
                    ? "UPDATE despacho SET fecha = ?, destino = ? WHERE id_despacho = ?"
                    : "INSERT INTO despacho (fecha, destino, id_despacho) VALUES (?, ?, ?)";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setDate(1, java.sql.Date.valueOf(despacho.getFecha()));
                ps.setString(2, despacho.getDestino());
                ps.setInt(3, despacho.getId());
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE lote SET estado = ?, id_despacho = ? WHERE codigo = ?")) {
                for (Lote lote : despacho.getLotes()) {
                    ps.setString(1, lote.getEstado().name());
                    ps.setInt(2, despacho.getId());
                    ps.setString(3, lote.getCodigo());
                    ps.executeUpdate();
                }
            }
            c.commit();
        } catch (SQLException e) {
            try {
                c.rollback();
            } catch (SQLException ignorada) {
                // Si el rollback falla, la conexión ya está inutilizable; se informa el error original.
            }
            throw new ErrorPersistenciaException("No se pudo guardar el despacho: " + e.getMessage(), e);
        } finally {
            try {
                c.setAutoCommit(autoCommitAnterior);
            } catch (SQLException ignorada) {
                // Sin acción: la siguiente operación abrirá la conexión de nuevo si hace falta.
            }
        }
    }

    @Override
    public Optional<Despacho> buscarPorId(Integer id) throws ErrorPersistenciaException {
        Connection c = ConexionBD.obtener();
        LocalDate fecha;
        String destino;
        try (PreparedStatement ps = c.prepareStatement("SELECT fecha, destino FROM despacho WHERE id_despacho = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                fecha = rs.getDate("fecha").toLocalDate();
                destino = rs.getString("destino");
            }
        } catch (SQLException e) {
            throw new ErrorPersistenciaException("No se pudo leer el despacho: " + e.getMessage(), e);
        }
        return Optional.of(cargar(c, id, fecha, destino));
    }

    @Override
    public boolean eliminar(Integer id) throws ErrorPersistenciaException {
        Connection c = ConexionBD.obtener();
        boolean autoCommitAnterior = true;
        try {
            autoCommitAnterior = c.getAutoCommit();
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE lote SET estado = ?, id_despacho = NULL WHERE id_despacho = ?")) {
                ps.setString(1, EstadoLote.RECIBIDO.name());
                ps.setInt(2, id);
                ps.executeUpdate();
            }
            int borrados;
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM despacho WHERE id_despacho = ?")) {
                ps.setInt(1, id);
                borrados = ps.executeUpdate();
            }
            c.commit();
            return borrados > 0;
        } catch (SQLException e) {
            try {
                c.rollback();
            } catch (SQLException ignorada) {
                // Se informa el error original.
            }
            throw new ErrorPersistenciaException("No se pudo eliminar el despacho: " + e.getMessage(), e);
        } finally {
            try {
                c.setAutoCommit(autoCommitAnterior);
            } catch (SQLException ignorada) {
                // Sin acción.
            }
        }
    }

    @Override
    public List<Despacho> listar() throws ErrorPersistenciaException {
        Connection c = ConexionBD.obtener();
        List<Integer> ids = new ArrayList<>();
        List<LocalDate> fechas = new ArrayList<>();
        List<String> destinos = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id_despacho, fecha, destino FROM despacho ORDER BY id_despacho");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ids.add(rs.getInt("id_despacho"));
                fechas.add(rs.getDate("fecha").toLocalDate());
                destinos.add(rs.getString("destino"));
            }
        } catch (SQLException e) {
            throw new ErrorPersistenciaException("No se pudo leer la lista de despachos: " + e.getMessage(), e);
        }
        List<Despacho> despachos = new ArrayList<>();
        for (int i = 0; i < ids.size(); i++) {
            despachos.add(cargar(c, ids.get(i), fechas.get(i), destinos.get(i)));
        }
        return despachos;
    }

    @Override
    public boolean existe(Integer id) throws ErrorPersistenciaException {
        try {
            return existeEn(ConexionBD.obtener(), id);
        } catch (SQLException e) {
            throw new ErrorPersistenciaException("No se pudo consultar el despacho: " + e.getMessage(), e);
        }
    }

    private static boolean existeEn(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM despacho WHERE id_despacho = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Arma el despacho con los lotes que tiene asociados en la tabla lote. */
    private static Despacho cargar(Connection c, int id, LocalDate fecha, String destino)
            throws ErrorPersistenciaException {
        try (PreparedStatement ps = c.prepareStatement(
                MapeadorLote.SELECT_LOTE + " WHERE l.id_despacho = ? ORDER BY l.codigo")) {
            ps.setInt(1, id);
            Despacho despacho = new Despacho(id, fecha, destino);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    despacho.agregarLote(MapeadorLote.desdeFila(rs));
                }
            }
            return despacho;
        } catch (SQLException | DatoInvalidoException | IllegalArgumentException e) {
            throw new ErrorPersistenciaException("No se pudo leer el despacho " + id + ": " + e.getMessage(), e);
        }
    }
}
