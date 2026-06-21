package controllers;

import dao.JugadorRepository;
import models.Caballo;
import models.Jugador;
import models.MomentoCarrera;
import models.ProgresoCarrera;

import dao.PartidaRepository;
import models.Partida;
import models.ResultadoPartida;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class ControllerCarrera {

    private static final JugadorRepository jugadorRepo = JugadorRepository.getInstance();


    public static void asignarPuntaje(List<String> ordenLlegada) {
        List<Jugador> jugadores = jugadorRepo.listarJugadores();

        for (int i = 0; i < ordenLlegada.size(); i++) {
            String nombreJugador = ordenLlegada.get(i);
            Jugador jugador = jugadores.stream()
                    .filter(j -> j.getNombre().equals(nombreJugador))
                    .findFirst()
                    .orElse(null);

            if (jugador != null) {
                if (i == 0) {
                    jugador.setPuntaje(jugador.getPuntaje() + 100);
                } else if (i == 1) {
                    jugador.setPuntaje(jugador.getPuntaje() + 50);
                } else {
                    jugador.setPuntaje(jugador.getPuntaje() + 10);
                }
                jugadorRepo.guardarJugador(jugador);
            }
        }
    }


    public static ProgresoCarrera simularCarrera(List<Jugador> jugadores, String nombreCarrera, double distanciaMeta) {
        if (distanciaMeta <= 0) {
            throw new IllegalArgumentException("La distancia de la carrera debe ser mayor a 0 metros.");
        }



        List<Jugador> jugadoresSim = new ArrayList<>();
        for (Jugador j : jugadores) {
            jugadoresSim.add(new Jugador(j.getNombre(), j.getCaballo().crearCopia()));
        }

        List<MomentoCarrera> momentos = new ArrayList<>();
        List<String> ordenLlegada = new ArrayList<>();


        for (Jugador jugador : jugadoresSim) {
            jugador.getCaballo().prepararParaCarrera();
        }


        while (ordenLlegada.size() < jugadoresSim.size()) {
            Map<String, Integer> progresoTurno = new LinkedHashMap<>();
            List<Jugador> recienLlegados = new ArrayList<>();

            for (Jugador jugador : jugadoresSim) {
                Caballo caballo = jugador.getCaballo();


                if (caballo.getDistanciaRecorrida() < distanciaMeta) {
                    caballo.avanzar();
                    if (caballo.getDistanciaRecorrida() >= distanciaMeta) {
                        recienLlegados.add(jugador);
                    }
                }


                double distancia = caballo.getDistanciaRecorrida();
                int porcentaje = (int) Math.min(100, (distancia / distanciaMeta) * 100);
                progresoTurno.put(jugador.getNombre(), porcentaje);
            }


            if (!recienLlegados.isEmpty()) {
                recienLlegados.sort((j1, j2) -> Double.compare(
                        j2.getCaballo().getDistanciaRecorrida(),
                        j1.getCaballo().getDistanciaRecorrida()
                ));
                for (Jugador j : recienLlegados) {
                    ordenLlegada.add(j.getNombre());
                }
            }


            momentos.add(new MomentoCarrera(progresoTurno));
        }


        Partida partida = new Partida(nombreCarrera, distanciaMeta, java.time.LocalDateTime.now());
        for (int i = 0; i < ordenLlegada.size(); i++) {
            String nombreJugador = ordenLlegada.get(i);


            Jugador jugadorOriginal = jugadores.stream()
                    .filter(j -> j.getNombre().equals(nombreJugador))
                    .findFirst()
                    .orElse(null);

            String nombreCaballo = "Desconocido";
            String emojiCaballo = "rayo";
            if (jugadorOriginal != null && jugadorOriginal.getCaballo() != null) {
                nombreCaballo = jugadorOriginal.getCaballo().getNombre();
                emojiCaballo = jugadorOriginal.getCaballo().getEmoji();
            }

            int puntos = (i == 0) ? 100 : (i == 1) ? 50 : 10;

            ResultadoPartida resultado = new ResultadoPartida(i + 1, nombreJugador, nombreCaballo, emojiCaballo, puntos);
            partida.agregarResultado(resultado);
        }

        try {
            PartidaRepository.getInstance().guardar(partida);
        } catch (Exception e) {
            System.err.println("Error al guardar la partida en el historial: " + e.getMessage());
        }

        return new ProgresoCarrera(momentos, ordenLlegada);
    }


    public static List<Partida> obtenerHistorialPartidas() {
        List<Partida> partidas = PartidaRepository.getInstance().listarPartidas();
        partidas.sort((p1, p2) -> p2.getFecha().compareTo(p1.getFecha()));
        return partidas;
    }
}
