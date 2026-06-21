package controllers;

import java.util.List;
import java.util.Map;

/**
 * Interfaz utilizada para transmitir los eventos de la carrera en tiempo real
 * desde el backend (Controller) hacia la interfaz gráfica (Vista).
 */
public interface CarreraPasoListener {

    // Se dispara cada vez que los caballos avanzan un "paso"
    void onPasoCalculado(Map<String, Integer> progresoPorJugador);

    // Se dispara cuando todos los caballos cruzan la meta
    void onCarreraTerminada(List<String> ordenLlegada);
}