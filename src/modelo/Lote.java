package modelo;

import excepciones.DatoInvalidoException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Lote de cosecha entregado por un productor. Es una clase abstracta: cada
 * producto (mango, limón, banano) define su propio precio por kilogramo y su
 * merma estimada, y el cálculo del valor del lote se implementa aquí una sola
 * vez (patrón Template Method).
 */
public abstract class Lote {

    /** Porcentaje adicional que se reconoce a los lotes orgánicos (15 %). */
    public static final double BONO_ORGANICO = 0.15;

    private static final double PESO_MAXIMO_KG = 100000;

    private final String codigo;
    private final Productor productor;
    private final LocalDate fechaCosecha;
    private final double pesoKg;
    private final boolean organico;
    private EstadoLote estado;
    private Integer idDespacho;

    /**
     * @param codigo       código del lote (3 a 10 letras o dígitos); se guarda en mayúsculas
     * @param productor    productor que entrega el lote
     * @param fechaCosecha fecha de cosecha (no puede ser futura)
     * @param pesoKg       peso bruto en kilogramos (mayor que 0)
     * @param organico     indica si el lote cuenta con certificación orgánica
     * @throws DatoInvalidoException si algún dato no cumple las reglas
     */
    protected Lote(String codigo, Productor productor, LocalDate fechaCosecha,
                   double pesoKg, boolean organico) throws DatoInvalidoException {
        if (codigo == null || !codigo.trim().toUpperCase().matches("[A-Z0-9]{3,10}")) {
            throw new DatoInvalidoException("El código del lote debe tener de 3 a 10 letras o dígitos.");
        }
        if (productor == null) {
            throw new DatoInvalidoException("El lote debe pertenecer a un productor.");
        }
        if (fechaCosecha == null || fechaCosecha.isAfter(LocalDate.now())) {
            throw new DatoInvalidoException("La fecha de cosecha no puede ser posterior a hoy.");
        }
        if (Double.isNaN(pesoKg) || pesoKg <= 0 || pesoKg > PESO_MAXIMO_KG) {
            throw new DatoInvalidoException("El peso debe ser mayor que 0 y no superar 100000 kg.");
        }
        this.codigo = codigo.trim().toUpperCase();
        this.productor = productor;
        this.fechaCosecha = fechaCosecha;
        this.pesoKg = pesoKg;
        this.organico = organico;
        this.estado = EstadoLote.RECIBIDO;
    }

    /** @return nombre del producto (por ejemplo, "Mango") */
    public abstract String getProducto();

    /** @return descripción de la característica propia del producto (variedad, calibre o grado) */
    public abstract String getDetalle();

    /** @return precio referencial por kilogramo, en soles, antes del bono orgánico */
    public abstract double precioPorKg();

    /** @return merma estimada como fracción del peso bruto (0.08 equivale a 8 %) */
    public abstract double mermaEstimada();

    /** @return peso bruto menos la merma estimada, en kilogramos */
    public double pesoNeto() {
        return pesoKg * (1 - mermaEstimada());
    }

    /** @return kilogramos que se pierden por la merma estimada */
    public double mermaKg() {
        return pesoKg - pesoNeto();
    }

    /**
     * Calcula el valor estimado del lote: peso neto por precio por kilogramo,
     * más el bono orgánico cuando corresponde. El cálculo usa BigDecimal para
     * evitar errores de redondeo en dinero y el resultado se redondea a
     * 2 decimales.
     *
     * @return valor estimado en soles
     */
    public double valorEstimado() {
        BigDecimal neto = BigDecimal.valueOf(pesoKg)
                .multiply(BigDecimal.ONE.subtract(BigDecimal.valueOf(mermaEstimada())));
        BigDecimal valor = neto.multiply(BigDecimal.valueOf(precioPorKg()));
        if (organico) {
            valor = valor.multiply(BigDecimal.ONE.add(BigDecimal.valueOf(BONO_ORGANICO)));
        }
        return valor.setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    /**
     * Cambia el estado del lote a DESPACHADO y lo asocia al despacho indicado.
     *
     * @param idDespacho número del despacho en el que sale el lote (mayor que 0)
     * @throws DatoInvalidoException si el lote ya había sido despachado o el número no es válido
     */
    public void marcarDespachado(int idDespacho) throws DatoInvalidoException {
        if (estado == EstadoLote.DESPACHADO) {
            throw new DatoInvalidoException("El lote " + codigo + " ya fue despachado.");
        }
        if (idDespacho <= 0) {
            throw new DatoInvalidoException("El número de despacho debe ser mayor que 0.");
        }
        estado = EstadoLote.DESPACHADO;
        this.idDespacho = idDespacho;
    }

    /** @return código del lote */
    public String getCodigo() {
        return codigo;
    }

    /** @return productor que entregó el lote */
    public Productor getProductor() {
        return productor;
    }

    /** @return fecha de cosecha */
    public LocalDate getFechaCosecha() {
        return fechaCosecha;
    }

    /** @return peso bruto en kilogramos */
    public double getPesoKg() {
        return pesoKg;
    }

    /** @return true si el lote es orgánico */
    public boolean isOrganico() {
        return organico;
    }

    /** @return estado actual del lote */
    public EstadoLote getEstado() {
        return estado;
    }

    /** @return número del despacho en el que salió el lote, o null si aún no se despacha */
    public Integer getIdDespacho() {
        return idDespacho;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Lote)) {
            return false;
        }
        return codigo.equals(((Lote) otro).codigo);
    }

    @Override
    public int hashCode() {
        return codigo.hashCode();
    }
}
