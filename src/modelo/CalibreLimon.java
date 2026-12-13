package modelo;

/** Calibres del limón sutil, con su precio referencial por kilogramo. */
public enum CalibreLimon {
    PEQUENO("Pequeño", 1.40),
    MEDIANO("Mediano", 2.00),
    GRANDE("Grande", 2.40);

    private final String nombre;
    private final double precioKg;

    CalibreLimon(String nombre, double precioKg) {
        this.nombre = nombre;
        this.precioKg = precioKg;
    }

    /** @return nombre del calibre */
    public String getNombre() {
        return nombre;
    }

    /** @return precio referencial en soles por kilogramo */
    public double getPrecioKg() {
        return precioKg;
    }
}
