package models;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;


@Entity
@Table(name = "caballo")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_caballo", discriminatorType = DiscriminatorType.STRING)
public abstract class Caballo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;



    @Column(nullable = false)
    private String nombre;

    @Column
    private String emoji;

    @Column(nullable = false)
    protected double velocidadBase;

    @Column(nullable = false)
    protected double resistencia;



    @Transient
    protected double energiaActual;

    @Transient
    protected double distanciaRecorrida;

    @Transient
    protected double motivacion;

    @Transient
    protected double penalidadCansancio;


    protected Caballo() {
    }


    public Caballo(String nombre, String emoji, double velocidadBase, double resistencia) {
        this.nombre = nombre;
        this.emoji = emoji;
        this.velocidadBase = velocidadBase;
        this.resistencia = resistencia;
    }


    public void prepararParaCarrera() {
        this.distanciaRecorrida = 0;
        this.energiaActual = this.resistencia;


        double suerte = Math.random();
        if (suerte < 0.05) {
            this.motivacion = 1.4 + (Math.random() * 0.2);
        } else if (suerte > 0.95) {
            this.motivacion = 0.7 + (Math.random() * 0.1);
        } else {
            this.motivacion = 0.95 + (Math.random() * 0.1);
        }
    }


    public abstract void avanzar();
    public abstract void reducirEnergia();



    public Long getId() { return id; }



    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmoji() { return emoji; }
    public void setEmoji(String emoji) { this.emoji = emoji; }

    public double getVelocidadBase() { return velocidadBase; }
    public void setVelocidadBase(double velocidadBase) { this.velocidadBase = velocidadBase; }

    public double getResistencia() { return resistencia; }
    public void setResistencia(double resistencia) { this.resistencia = resistencia; }


    public double getEnergiaActual() { return energiaActual; }
    public void setEnergiaActual(double energiaActual) { this.energiaActual = energiaActual; }

    public double getDistanciaRecorrida() { return distanciaRecorrida; }
    public void setDistanciaRecorrida(double distanciaRecorrida) { this.distanciaRecorrida = distanciaRecorrida; }

    public abstract Caballo crearCopia();
}
