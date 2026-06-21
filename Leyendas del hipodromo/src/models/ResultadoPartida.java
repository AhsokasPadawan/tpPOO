package models;

import jakarta.persistence.*;

@Entity
@Table(name = "resultado_partida")
public class ResultadoPartida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int puesto;

    @Column(nullable = false)
    private String nombreJugador;

    @Column(nullable = false)
    private String nombreCaballo;

    @Column(nullable = false)
    private String emojiCaballo;

    @Column(nullable = false)
    private int puntosObtenidos;


    public ResultadoPartida() {
    }

    public ResultadoPartida(int puesto, String nombreJugador, String nombreCaballo, String emojiCaballo, int puntosObtenidos) {
        this.puesto = puesto;
        this.nombreJugador = nombreJugador;
        this.nombreCaballo = nombreCaballo;
        this.emojiCaballo = emojiCaballo;
        this.puntosObtenidos = puntosObtenidos;
    }

    public Long getId() {
        return id;
    }

    public int getPuesto() {
        return puesto;
    }

    public void setPuesto(int puesto) {
        this.puesto = puesto;
    }

    public String getNombreJugador() {
        return nombreJugador;
    }

    public void setNombreJugador(String nombreJugador) {
        this.nombreJugador = nombreJugador;
    }

    public String getNombreCaballo() {
        return nombreCaballo;
    }

    public void setNombreCaballo(String nombreCaballo) {
        this.nombreCaballo = nombreCaballo;
    }

    public String getEmojiCaballo() {
        return emojiCaballo;
    }

    public void setEmojiCaballo(String emojiCaballo) {
        this.emojiCaballo = emojiCaballo;
    }

    public int getPuntosObtenidos() {
        return puntosObtenidos;
    }

    public void setPuntosObtenidos(int puntosObtenidos) {
        this.puntosObtenidos = puntosObtenidos;
    }
}
