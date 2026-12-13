package repositorio;

import excepciones.DatoInvalidoException;
import excepciones.ErrorPersistenciaException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import modelo.Productor;

/** Almacena los productores en la tabla productor de MySQL mediante JDBC (clave: DNI). */
public class RepositorioProductorJDBC implements Repositorio<Productor, String> {

    private static final String SELECT = "SELECT dni, nombre, distrito FROM productor";

    @Override
    public void guardar(Productor productor) throws ErrorPersistenciaException {
        boolean existe = existe(productor.getDni());
        String sql = existe
                ? "UPDATE productor SET nombre = ?, distrito = ? WHERE dni = ?"
                : "INSERT INTO productor (nombre, distrito, dni) VALUES (?, ?, ?)";
        try (PreparedStatement ps = ConexionBD.obtener().prepareStatement(sql)) {
            ps.setString(1, productor.getNombre());
            ps.setString(2, productor.getDistrito());
            ps.setString(3, productor.getDni());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ErrorPersistenciaException("No se pudo guardar el productor: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Productor> buscarPorId(String dni) throws ErrorPersistenciaException {
        try (PreparedStatement ps = ConexionBD.obtener().prepareStatement(SELECT + " WHERE dni = ?")) {
            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(desdeFila(rs)) : Optional.empty();
            }
        } catch (SQLException | DatoInvalidoException e) {
            throw new ErrorPersistenciaException("No se pudo leer el productor: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminar(String dni) throws ErrorPersistenciaException {
        try (PreparedStatement ps = ConexionBD.obtener().prepareStatement("DELETE FROM productor WHERE dni = ?")) {
            ps.setString(1, dni);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new ErrorPersistenciaException("No se pudo eliminar el productor: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Productor> listar() throws ErrorPersistenciaException {
        List<Productor> productores = new ArrayList<>();
        try (PreparedStatement ps = ConexionBD.obtener().prepareStatement(SELECT + " ORDER BY dni");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                productores.add(desdeFila(rs));
            }
        } catch (SQLException | DatoInvalidoException e) {
            throw new ErrorPersistenciaException("No se pudo leer la lista de productores: " + e.getMessage(), e);
        }
        return productores;
    }

    @Override
    public boolean existe(String dni) throws ErrorPersistenciaException {
        Connection c = ConexionBD.obtener();
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM productor WHERE dni = ?")) {
            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new ErrorPersistenciaException("No se pudo consultar el productor: " + e.getMessage(), e);
        }
    }

    private static Productor desdeFila(ResultSet rs) throws SQLException, DatoInvalidoException {
        return new Productor(rs.getString("dni"), rs.getString("nombre"), rs.getString("distrito"));
    }
}
