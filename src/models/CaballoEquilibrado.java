package models;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;


@Entity
@DiscriminatorValue("equilibrado")
public class CaballoEquilibrado extends Caballo {


    protected CaballoEquilibrado() {
        super();
        this.penalidadCansancio = 0.40;
    }


    public CaballoEquilibrado(String nombre, String emoji, double velocidadBase, double resistencia) {
        super(nombre, emoji, velocidadBase, resistencia);
        this.penalidadCansancio = 0.40;
    }

    @Override
    public void avanzar() {
        double factor = Math.max(this.penalidadCansancio, getEnergiaActual() / 100.0);
        double avance = getVelocidadBase() * factor * this.motivacion;
        this.distanciaRecorrida += avance;
        reducirEnergia();
    }

    @Override
    public void reducirEnergia() {

        setEnergiaActual(getEnergiaActual() - (getVelocidadBase() * 0.10));

        this.energiaActual -= 5;


        if (this.energiaActual < 15) {
            this.energiaActual = 15;
        }
    }

    @Override
    public Caballo crearCopia() {
        CaballoEquilibrado copia = new CaballoEquilibrado(getNombre(), getEmoji(), getVelocidadBase(), getResistencia());
        if (getId() != null) {
            try {
                java.lang.reflect.Field idField = Caballo.class.getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(copia, getId());
            } catch (Exception e) {

            }
        }
        return copia;
    }
}
