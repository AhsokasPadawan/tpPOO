package models;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;


@Entity
@DiscriminatorValue("resistente")
public class CaballoResistente extends Caballo {


    protected CaballoResistente() {
        super();
        this.penalidadCansancio = 0.60;
    }


    public CaballoResistente(String nombre, String emoji, double velocidadBase, double resistencia) {
        super(nombre, emoji, velocidadBase, resistencia);
        this.penalidadCansancio = 0.60;
    }

    @Override
    public void avanzar() {


        double factorEnergia = 0.8 + (getEnergiaActual() / getResistencia()) * 0.2;
        double avance = getVelocidadBase() * factorEnergia * this.motivacion;
        this.distanciaRecorrida += avance;
        reducirEnergia();
    }

    @Override
    public void reducirEnergia() {

        setEnergiaActual(getEnergiaActual() - (getVelocidadBase() * 0.05));
        this.energiaActual -= (10 / getResistencia());


        if (this.energiaActual < 15) {
            this.energiaActual = 15;
        }
    }

    @Override
    public Caballo crearCopia() {
        CaballoResistente copia = new CaballoResistente(getNombre(), getEmoji(), getVelocidadBase(), getResistencia());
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
