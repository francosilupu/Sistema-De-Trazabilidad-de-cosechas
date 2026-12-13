package modelo;

import excepciones.DatoInvalidoException;
import java.time.LocalDate;

/** Lote de limón sutil. El precio depende del calibre y la merma estimada es de 5 %. */
public class LoteLimon extends Lote {

    private static final double MERMA = 0.05;

    private final CalibreLimon calibre;

    /**
     * @param codigo       código del lote
     * @param productor    productor que entrega el lote
     * @param fechaCosecha fecha de cosecha
     * @param pesoKg       peso bruto en kilogramos
     * @param organico     true si el lote es orgánico
     * @param calibre      calibre del limón del lote
     * @throws DatoInvalidoException si el calibre es nulo o fallan las reglas de {@link Lote}
     */
    public LoteLimon(String codigo, Productor productor, LocalDate fechaCosecha,
                     double pesoKg, boolean organico, CalibreLimon calibre) throws DatoInvalidoException {
        super(codigo, productor, fechaCosecha, pesoKg, organico);
        if (calibre == null) {
            throw new DatoInvalidoException("Debe indicarse el calibre del limón.");
        }
        this.calibre = calibre;
    }

    /** @return calibre del lote */
    public CalibreLimon getCalibre() {
        return calibre;
    }

    @Override
    public String getProducto() {
        return "Limón";
    }

    @Override
    public String getDetalle() {
        return "Calibre " + calibre.getNombre().toLowerCase();
    }

    @Override
    public double precioPorKg() {
        return calibre.getPrecioKg();
    }

    @Override
    public double mermaEstimada() {
        return MERMA;
    }
}
