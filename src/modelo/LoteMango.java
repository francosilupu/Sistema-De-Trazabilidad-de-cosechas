package modelo;

import excepciones.DatoInvalidoException;
import java.time.LocalDate;

/** Lote de mango. El precio depende de la variedad y la merma estimada es de 8 %. */
public class LoteMango extends Lote {

    private static final double MERMA = 0.08;

    private final VariedadMango variedad;

    /**
     * @param codigo       código del lote
     * @param productor    productor que entrega el lote
     * @param fechaCosecha fecha de cosecha
     * @param pesoKg       peso bruto en kilogramos
     * @param organico     true si el lote es orgánico
     * @param variedad     variedad de mango del lote
     * @throws DatoInvalidoException si la variedad es nula o fallan las reglas de {@link Lote}
     */
    public LoteMango(String codigo, Productor productor, LocalDate fechaCosecha,
                     double pesoKg, boolean organico, VariedadMango variedad) throws DatoInvalidoException {
        super(codigo, productor, fechaCosecha, pesoKg, organico);
        if (variedad == null) {
            throw new DatoInvalidoException("Debe indicarse la variedad de mango.");
        }
        this.variedad = variedad;
    }

    /** @return variedad del lote */
    public VariedadMango getVariedad() {
        return variedad;
    }

    @Override
    public String getProducto() {
        return "Mango";
    }

    @Override
    public String getDetalle() {
        return variedad.getNombre();
    }

    @Override
    public double precioPorKg() {
        return variedad.getPrecioKg();
    }

    @Override
    public double mermaEstimada() {
        return MERMA;
    }
}
