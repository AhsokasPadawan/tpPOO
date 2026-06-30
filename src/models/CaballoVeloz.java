package models;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;


@Entity
@DiscriminatorValue("veloz")
public class CaballoVeloz extends Caballo {


    private final double aumentoVelocidad = 1.5;


    protected CaballoVeloz() {
        super();
        this.penalidadCansancio = 0.25;
    }


    public CaballoVeloz(String nombre, String emoji, double velocidadBase, double resistencia) {
        super(nombre, emoji, velocidadBase, resistencia);
        this.penalidadCansancio = 0.25;
    }

    @Override
    public void avanzar() {
        double factor = Math.max(this.penalidadCansancio, getEnergiaActual() / 100.0);
        double avance = getVelocidadBase() * factor * this.aumentoVelocidad * this.motivacion;
        this.distanciaRecorrida += avance;
        reducirEnergia();
    }

    @Override
    public void reducirEnergia() {

        setEnergiaActual(getEnergiaActual() - (getVelocidadBase() * 0.15));

        this.energiaActual -= 10;


        if (this.energiaActual < 15) {
            this.energiaActual = 15;
        }
    }

    @Override
    public Caballo crearCopia() {
        CaballoVeloz copia = new CaballoVeloz(getNombre(), getEmoji(), getVelocidadBase(), getResistencia());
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
