package gui;

import gui.views.PanelGestionJugadores;
import gui.views.PanelCrearCaballo;
import gui.views.PanelInicio;
import gui.views.PanelNavegacion;
import gui.views.PanelAnimacionCarrera;
import gui.views.PanelConfiguracionCarrera;
import gui.views.PanelPuntajes;
import gui.views.PanelPodio;
import gui.views.PanelPartidas;

import controllers.ControllerCarrera;
import controllers.ControllerJugador;
import models.ProgresoCarrera;
import models.Jugador;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class AppFrame extends JFrame implements PanelNavegacion.ListenerNavegacion {

    public static final String INICIO               = "inicio";
    public static final String JUGADORES            = "jugadores";
    public static final String CREAR_CABALLO        = "crearCaballo";
    public static final String CONFIGURACION_CARRERA = "configuracionCarrera";
    public static final String ANIMACION_CARRERA    = "animacionCarrera";
    public static final String PUNTAJES             = "puntajes";
    public static final String PODIO                = "podio";
    public static final String PARTIDAS             = "partidas";

    private final JPanel panelContenedor;
    private final CardLayout cardLayout;
    private final PanelNavegacion panelNavegacion;
    private final PanelInicio panelInicio;
    private final PanelGestionJugadores panelGestionJugadores;
    private final PanelCrearCaballo panelCrearCaballo;
    private final PanelConfiguracionCarrera panelConfiguracionCarrera;
    private final PanelAnimacionCarrera panelAnimacionCarrera;
    private final PanelPuntajes panelPuntajes;
    private final PanelPodio panelPodio;
    private final PanelPartidas panelPartidas;

    public AppFrame() {
        super("Leyendas del Hipódromo");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));

        // Sidebar siempre visible desde el inicio
        panelNavegacion = new PanelNavegacion(this);
        add(panelNavegacion, BorderLayout.WEST);

        // Contenedor central con CardLayout
        cardLayout       = new CardLayout();
        panelContenedor  = new JPanel(cardLayout);

        // Pantalla de inicio rediseñada
        panelInicio = new PanelInicio(this);
        panelContenedor.add(panelInicio, INICIO);

        // Gestion de jugadores (reemplaza crear + editar)
        panelGestionJugadores = new PanelGestionJugadores(this::alCambiarJugadores);
        panelContenedor.add(panelGestionJugadores, JUGADORES);

        // Caballos
        panelCrearCaballo = new PanelCrearCaballo(this::alCambiarCaballos);
        panelContenedor.add(panelCrearCaballo, CREAR_CABALLO);

        // Carrera
        panelConfiguracionCarrera = new PanelConfiguracionCarrera(this);
        panelContenedor.add(panelConfiguracionCarrera, CONFIGURACION_CARRERA);

        panelAnimacionCarrera = new PanelAnimacionCarrera(
                this::alCompletarCarrera,
                () -> mostrarPanel(CONFIGURACION_CARRERA)
        );
        panelContenedor.add(panelAnimacionCarrera, ANIMACION_CARRERA);

        // Clasificacion / historial
        panelPuntajes = new PanelPuntajes();
        panelContenedor.add(panelPuntajes, PUNTAJES);

        panelPodio = new PanelPodio(this);
        panelContenedor.add(panelPodio, PODIO);

        panelPartidas = new PanelPartidas(this);
        panelContenedor.add(panelPartidas, PARTIDAS);

        add(panelContenedor, BorderLayout.CENTER);

        // Arrancar en Inicio con sidebar activo
        mostrarPanel(INICIO);
    }

    public void mostrarPanel(String nombre) {
        panelNavegacion.setBotonActivo(nombre);
        if (INICIO.equals(nombre)) {
            panelInicio.refresh();
        }
        if (PARTIDAS.equals(nombre)) {
            panelPartidas.actualizarListaPartidas();
        }
        cardLayout.show(panelContenedor, nombre);
    }

    public void iniciarCarreraConJugadores(List<String> nombresSeleccionados,
                                            String nombreCarrera,
                                            double distanciaMeta) {
        List<Jugador> participantes = ControllerJugador.getJugadoresModelo().stream()
                .filter(j -> nombresSeleccionados.contains(j.getNombre()))
                .collect(Collectors.toList());

        if (participantes.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No se encontraron jugadores para la carrera.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        ProgresoCarrera progreso = ControllerCarrera.simularCarrera(
                participantes, nombreCarrera, distanciaMeta);

        panelAnimacionCarrera.iniciarAnimacion(progreso);
        mostrarPanel(ANIMACION_CARRERA);
    }

    private void alCambiarJugadores() {
        panelGestionJugadores.actualizarListaJugadores();
        panelConfiguracionCarrera.actualizarListaJugadores();
        panelPuntajes.actualizarPuntajes();
    }

    private void alCambiarCaballos() {
        panelGestionJugadores.cargarTarjetasCaballos();
        panelCrearCaballo.actualizarListaCaballos();
    }

    private void alCompletarCarrera(List<String> ordenLlegada) {
        panelPuntajes.actualizarPuntajes();
        mostrarPodio(ordenLlegada);
    }

    public void mostrarPodio(List<String> ordenLlegada) {
        panelPodio.cargarPodio(ordenLlegada);
        mostrarPanel(PODIO);
    }

    @Override
    public void alNavegar(String destino) {
        mostrarPanel(destino);
    }
}
