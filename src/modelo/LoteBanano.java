package modelo;

import excepciones.DatoInvalidoException;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Lote de banano. Se registra el grado de maduración (escala de 1 a 7). Si el
 * grado es mayor que 4 el precio baja 30 %, porque la fruta ya no cumple
 * condiciones de envío. La merma estimada es de 10 %.
 */
public class LoteBanano extends Lote {

    private static final double PRECIO_BASE_KG = 1.30;
    private static final double MERMA = 0.10;
    private static final int GRADO_MAXIMO_ENVIO = 4;
    private static final double FACTOR_MADURO = 0.70;

    private final int gradoMaduracion;

    /**
     * @param codigo          código del lote
     * @param productor       productor que entrega el lote
     * @param fechaCosecha    fecha de cosecha
     * @param pesoKg          peso bruto en kilogramos
     * @param organico        true si el lote es orgánico
     * @param gradoMaduracion grado de maduración, de 1 (verde) a 7 (muy maduro)
     * @throws DatoInvalidoException si el grado está fuera de rango o fallan las reglas de {@link Lote}
     */
    public LoteBanano(String codigo, Productor productor, LocalDate fechaCosecha,
                      double pesoKg, boolean organico, int gradoMaduracion) throws DatoInvalidoException {
        super(codigo, productor, fechaCosecha, pesoKg, organico);
        if (gradoMaduracion < 1 || gradoMaduracion > 7) {
            throw new DatoInvalidoException("El grado de maduración debe estar entre 1 y 7.");
        }
        this.gradoMaduracion = gradoMaduracion;
    }

    /** @return grado de maduración del lote */
    public int getGradoMaduracion() {
        return gradoMaduracion;
    }

    @Override
    public String getProducto() {
        return "Banano";
    }

    @Override
    public String getDetalle() {
        return "Grado " + gradoMaduracion;
    }

    @Override
    public double precioPorKg() {
        if (gradoMaduracion > GRADO_MAXIMO_ENVIO) {
            return BigDecimal.valueOf(PRECIO_BASE_KG).multiply(BigDecimal.valueOf(FACTOR_MADURO)).doubleValue();
        }
        return PRECIO_BASE_KG;
    }

    @Override
    public double mermaEstimada() {
        return MERMA;
    }
}
