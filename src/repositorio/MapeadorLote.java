package repositorio;

import excepciones.DatoInvalidoException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import modelo.CalibreLimon;
import modelo.EstadoLote;
import modelo.Lote;
import modelo.LoteBanano;
import modelo.LoteLimon;
import modelo.LoteMango;
import modelo.Productor;
import modelo.VariedadMango;

/**
 * Convierte entre un {@link Lote} y una fila de la tabla lote. Los tres tipos de
 * lote se guardan en una sola tabla; la columna producto indica el tipo y solo
 * se llena la columna de detalle que corresponde (variedad, calibre o grado).
 */
final class MapeadorLote {

    /** Consulta base: cada lote con los datos de su productor. */
    static final String SELECT_LOTE =
            "SELECT l.codigo, l.dni_productor, l.producto, l.fecha_cosecha, l.peso_kg, l.organico, "
            + "l.estado, l.variedad, l.calibre, l.grado_maduracion, l.id_despacho, p.nombre, p.distrito "
            + "FROM lote l JOIN productor p ON p.dni = l.dni_productor";

    private MapeadorLote() {
    }

    /**
     * Reconstruye un lote a partir de la fila actual del ResultSet (consulta {@link #SELECT_LOTE}).
     *
     * @param rs resultado posicionado en una fila
     * @return el lote del tipo que indica la columna producto
     * @throws SQLException          si falla la lectura de alguna columna
     * @throws DatoInvalidoException si los datos guardados no cumplen las reglas del modelo
     */
    static Lote desdeFila(ResultSet rs) throws SQLException, DatoInvalidoException {
        String codigo = rs.getString("codigo");
        Productor productor = new Productor(rs.getString("dni_productor"),
                rs.getString("nombre"), rs.getString("distrito"));
        LocalDate fecha = rs.getDate("fecha_cosecha").toLocalDate();
        double peso = rs.getBigDecimal("peso_kg").doubleValue();
        boolean organico = rs.getBoolean("organico");
        String producto = rs.getString("producto");

        Lote lote;
        switch (producto) {
            case "MANGO" -> lote = new LoteMango(codigo, productor, fecha, peso, organico,
                    VariedadMango.valueOf(rs.getString("variedad")));
            case "LIMON" -> lote = new LoteLimon(codigo, productor, fecha, peso, organico,
                    CalibreLimon.valueOf(rs.getString("calibre")));
            case "BANANO" -> lote = new LoteBanano(codigo, productor, fecha, peso, organico,
                    rs.getInt("grado_maduracion"));
            default -> throw new DatoInvalidoException("Producto desconocido en la base de datos: " + producto);
        }

        if (EstadoLote.DESPACHADO.name().equals(rs.getString("estado"))) {
            int idDespacho = rs.getInt("id_despacho");
            if (rs.wasNull()) {
                throw new DatoInvalidoException("El lote " + codigo + " figura como despachado pero no tiene despacho.");
            }
            lote.marcarDespachado(idDespacho);
        }
        return lote;
    }

    /**
     * Asigna a la sentencia los diez valores de un lote, en este orden:
     * dni_productor, producto, fecha_cosecha, peso_kg, organico, estado,
     * variedad, calibre, grado_maduracion e id_despacho. El parámetro 11 (el
     * código del lote) lo asigna quien llama.
     *
     * @param ps   sentencia preparada (INSERT o UPDATE)
     * @param lote lote que se guarda
     * @throws SQLException si falla la asignación de algún parámetro
     */
    static void asignarValores(PreparedStatement ps, Lote lote) throws SQLException {
        String producto;
        String variedad = null;
        String calibre = null;
        Integer grado = null;
        if (lote instanceof LoteMango mango) {
            producto = "MANGO";
            variedad = mango.getVariedad().name();
        } else if (lote instanceof LoteLimon limon) {
            producto = "LIMON";
            calibre = limon.getCalibre().name();
        } else if (lote instanceof LoteBanano banano) {
            producto = "BANANO";
            grado = banano.getGradoMaduracion();
        } else {
            throw new IllegalArgumentException("Tipo de lote no soportado: " + lote.getClass().getSimpleName());
        }

        ps.setString(1, lote.getProductor().getDni());
        ps.setString(2, producto);
        ps.setDate(3, java.sql.Date.valueOf(lote.getFechaCosecha()));
        ps.setBigDecimal(4, BigDecimal.valueOf(lote.getPesoKg()).setScale(2, RoundingMode.HALF_UP));
        ps.setBoolean(5, lote.isOrganico());
        ps.setString(6, lote.getEstado().name());
        asignarTextoONulo(ps, 7, variedad);
        asignarTextoONulo(ps, 8, calibre);
        if (grado == null) {
            ps.setNull(9, Types.TINYINT);
        } else {
            ps.setInt(9, grado);
        }
        if (lote.getIdDespacho() == null) {
            ps.setNull(10, Types.INTEGER);
        } else {
            ps.setInt(10, lote.getIdDespacho());
        }
    }

    private static void asignarTextoONulo(PreparedStatement ps, int indice, String valor) throws SQLException {
        if (valor == null) {
            ps.setNull(indice, Types.VARCHAR);
        } else {
            ps.setString(indice, valor);
        }
    }
}
