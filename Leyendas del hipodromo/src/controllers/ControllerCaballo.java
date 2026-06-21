package controllers;

import dao.CaballoRepository;
import dto.CaballoDTO;
import models.Caballo;
import models.CaballoVeloz;
import models.CaballoResistente;
import models.CaballoEquilibrado;

import java.util.ArrayList;
import java.util.List;

public class ControllerCaballo {

    private static final CaballoRepository repository = CaballoRepository.getInstance();


    public static List<CaballoDTO> listarCaballosParaUI() {
        List<CaballoDTO> listaParaVista = new ArrayList<>();
        List<Caballo> caballosDB = repository.listarCaballos();

        for (Caballo c : caballosDB) {
            listaParaVista.add(new CaballoDTO(
                c.getId().toString(),
                c.getNombre(),
                c.getEmoji(),
                c.getVelocidadBase(),
                c.getResistencia(),
                c.getResistencia(),
                0.0
            ));
        }
        return listaParaVista;
    }


    public static void agregarCaballo(String nombre, String tipo, double velocidadBase, double resistencia, String emojiKey) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del caballo no puede estar vacío.");
        }
        if (velocidadBase <= 0 || resistencia <= 0) {
            throw new IllegalArgumentException("La velocidad base y la resistencia deben ser mayores a 0.");
        }
        if ((velocidadBase + resistencia) > 150) {
            throw new IllegalArgumentException("La suma de la velocidad base (" + (int)velocidadBase + ") y la resistencia (" + (int)resistencia + ") no puede superar 150.");
        }

        String nombreNormalizado = nombre.trim();
        if (repository.buscarPorNombre(nombreNormalizado) != null) {
            throw new IllegalArgumentException("Ya existe un caballo con el nombre '" + nombreNormalizado + "'.");
        }

        Caballo nuevoCaballo;

        switch (tipo.toLowerCase()) {
            case "veloz":
                nuevoCaballo = new CaballoVeloz(nombreNormalizado, emojiKey, velocidadBase, resistencia);
                break;
            case "resistente":
                nuevoCaballo = new CaballoResistente(nombreNormalizado, emojiKey, velocidadBase, resistencia);
                break;
            case "equilibrado":
            default:
                nuevoCaballo = new CaballoEquilibrado(nombreNormalizado, emojiKey, velocidadBase, resistencia);
                break;
        }

        try {
            repository.guardar(nuevoCaballo);
        } catch (Exception e) {
            throw new RuntimeException("Error al guardar el caballo en la base de datos: " + e.getMessage(), e);
        }
    }

    public static void borrarCaballo(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID de caballo inválido.");
        }
        
        Long idLong;
        try {
            idLong = Long.parseLong(id);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El ID del caballo no es válido.");
        }

        Caballo caballo = repository.buscarPorId(idLong);
        if (caballo == null) {
            throw new IllegalArgumentException("El caballo seleccionado no existe.");
        }

        List<models.Jugador> jugadores = dao.JugadorRepository.getInstance().listarJugadores();
        boolean estaAsignado = jugadores.stream()
                .anyMatch(j -> j.getCaballo() != null && j.getCaballo().getId().equals(idLong));
        
        if (estaAsignado) {
            throw new IllegalArgumentException("No se puede borrar el caballo '" + caballo.getNombre() + "' porque está asignado a uno o más jugadores.");
        }

        try {
            repository.eliminar(caballo);
        } catch (Exception e) {
            throw new RuntimeException("Error al borrar el caballo de la base de datos: " + e.getMessage(), e);
        }
    }
}
