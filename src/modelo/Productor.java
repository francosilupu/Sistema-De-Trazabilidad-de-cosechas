package modelo;

import excepciones.DatoInvalidoException;
import java.util.Objects;

/**
 * Agricultor socio de la cooperativa. Se identifica por su DNI.
 * La clase es inmutable: sus datos se validan una sola vez, al construirla.
 */
public class Productor {

    private final String dni;
    private final String nombre;
    private final String distrito;

    /**
     * @param dni      documento de identidad de 8 dígitos
     * @param nombre   nombre completo (entre 3 y 60 caracteres)
     * @param distrito distrito donde se ubica su parcela (entre 3 y 40 caracteres)
     * @throws DatoInvalidoException si algún dato no cumple las reglas
     */
    public Productor(String dni, String nombre, String distrito) throws DatoInvalidoException {
        if (dni == null || !dni.trim().matches("\\d{8}")) {
            throw new DatoInvalidoException("El DNI debe tener exactamente 8 dígitos.");
        }
        if (nombre == null || nombre.trim().length() < 3 || nombre.trim().length() > 60) {
            throw new DatoInvalidoException("El nombre debe tener entre 3 y 60 caracteres.");
        }
        if (distrito == null || distrito.trim().length() < 3 || distrito.trim().length() > 40) {
            throw new DatoInvalidoException("El distrito debe tener entre 3 y 40 caracteres.");
        }
        this.dni = dni.trim();
        this.nombre = nombre.trim();
        this.distrito = distrito.trim();
    }

    /** @return DNI del productor */
    public String getDni() {
        return dni;
    }

    /** @return nombre completo del productor */
    public String getNombre() {
        return nombre;
    }

    /** @return distrito de la parcela */
    public String getDistrito() {
        return distrito;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Productor)) {
            return false;
        }
        return dni.equals(((Productor) otro).dni);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dni);
    }

    @Override
    public String toString() {
        return nombre + " (DNI " + dni + ")";
    }
}
