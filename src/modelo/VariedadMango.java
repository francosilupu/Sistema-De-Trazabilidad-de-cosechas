package modelo;

/** Variedades de mango que acopia la cooperativa, con su precio referencial por kilogramo. */
public enum VariedadMango {
    KENT("Kent", 2.20),
    TOMMY_ATKINS("Tommy Atkins", 1.80),
    EDWARD("Edward", 1.90),
    HADEN("Haden", 1.70);

    private final String nombre;
    private final double precioKg;

    VariedadMango(String nombre, double precioKg) {
        this.nombre = nombre;
        this.precioKg = precioKg;
    }

    /** @return nombre comercial de la variedad */
    public String getNombre() {
        return nombre;
    }

    /** @return precio referencial en soles por kilogramo */
    public double getPrecioKg() {
        return precioKg;
    }
}
