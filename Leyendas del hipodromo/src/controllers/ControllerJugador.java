package controllers;

import dao.JugadorRepository;
import dao.CaballoRepository;
import dto.JugadorDTO;
import models.Jugador;
import models.Caballo;

import java.util.ArrayList;
import java.util.List;

public class ControllerJugador {

    private static final JugadorRepository jugadorRepo = JugadorRepository.getInstance();
    private static final CaballoRepository caballoRepo = CaballoRepository.getInstance();


    public static List<JugadorDTO> listarJugadoresParaUI() {
        List<JugadorDTO> lista = new ArrayList<>();
        List<Jugador> jugadoresDB = jugadorRepo.listarJugadores();

        for (Jugador j : jugadoresDB) {
            lista.add(new JugadorDTO(
                j.getId().toString(),
                j.getNombre(),
                j.getPuntaje(),
                j.getCaballoId() != null ? j.getCaballoId().toString() : ""
            ));
        }
        return lista;
    }


    public static void agregarJugador(String nombre, String caballoId) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del jugador no puede estar vacío.");
        }
        if (caballoId == null || caballoId.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar un caballo.");
        }

        String nombreNormalizado = nombre.trim();

        if (jugadorRepo.buscarPorNombre(nombreNormalizado) != null) {
            throw new IllegalArgumentException("El nombre '" + nombreNormalizado + "' ya está elegido. Seleccione otro o edite el jugador existente.");
        }

        try {
            Long cabId = Long.parseLong(caballoId);
            Caballo caballo = caballoRepo.buscarPorId(cabId);
            if (caballo == null) {
                throw new IllegalArgumentException("El caballo seleccionado no existe.");
            }

            Jugador nuevo = new Jugador(nombreNormalizado, caballo);
            jugadorRepo.guardarJugador(nuevo);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El ID del caballo no es un número válido.");
        } catch (Exception e) {
            throw new RuntimeException("Error al guardar el jugador en la base de datos: " + e.getMessage(), e);
        }
    }


    public static void actualizarJugador(int index, String nombre, String caballoId) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del jugador no puede estar vacío.");
        }
        if (caballoId == null || caballoId.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar un caballo.");
        }

        List<Jugador> jugadoresDB = jugadorRepo.listarJugadores();

        if (index >= 0 && index < jugadoresDB.size()) {
            Jugador jugador = jugadoresDB.get(index);
            String nuevoNombre = nombre.trim();


            if (!jugador.getNombre().equals(nuevoNombre)) {
                Jugador existente = jugadorRepo.buscarPorNombre(nuevoNombre);
                if (existente != null && !existente.getId().equals(jugador.getId())) {
                    throw new IllegalArgumentException("El nombre '" + nuevoNombre + "' ya está elegido. Seleccione otro.");
                }
            }

            jugador.setNombre(nuevoNombre);

            try {

                Caballo caballo = caballoRepo.buscarPorId(Long.parseLong(caballoId));
                if (caballo != null) {
                    jugador.setCaballo(caballo);
                }
                jugadorRepo.guardarJugador(jugador);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("El ID del caballo no es un número válido.");
            } catch (Exception e) {
                throw new RuntimeException("Error al actualizar el jugador en la base de datos: " + e.getMessage(), e);
            }
        } else {
            throw new IllegalArgumentException("El jugador seleccionado no es válido.");
        }
    }


    public static List<Jugador> getJugadoresModelo() {
        return jugadorRepo.listarJugadores();
    }


    public static void borrarJugador(int index) {
        List<Jugador> jugadoresDB = jugadorRepo.listarJugadores();

        if (index >= 0 && index < jugadoresDB.size()) {
            Jugador jugador = jugadoresDB.get(index);
            try {
                jugadorRepo.eliminar(jugador);
            } catch (Exception e) {
                throw new RuntimeException("Error al borrar el jugador en la base de datos: " + e.getMessage(), e);
            }
        } else {
            throw new IllegalArgumentException("El jugador seleccionado no es válido.");
        }
    }
}
