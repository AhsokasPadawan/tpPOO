import controllers.CarreraPasoListener;
import controllers.ControllerJugador;
import controllers.ControllerCarrera;
import models.Jugador;
import java.util.List;
import java.util.Map;

public class TestSim {
    public static void main(String[] args) {
        try {
            System.out.println("--- START TEST DATABASE ---");
            System.out.flush();

            List<Jugador> jugadores = ControllerJugador.getJugadoresModelo();
            System.out.println("Loaded " + jugadores.size() + " players from DB.");
            System.out.flush();

            for (Jugador j : jugadores) {
                System.out.println("Player: " + j.getNombre() + " (ID: " + j.getId() + ")");
                if (j.getCaballo() == null) {
                    System.out.println("  WARNING: Caballo is NULL!");
                } else {
                    System.out.println("  Caballo: " + j.getCaballo().getNombre() + " (ID: " + j.getCaballo().getId() + ", type: " + j.getCaballo().getClass().getSimpleName() + ")");
                }
                System.out.flush();
            }

            if (jugadores.isEmpty()) {
                System.out.println("No players in DB. Cannot simulate.");
                System.out.flush();
                return;
            }

            System.out.println("Simulating race with DB players in real time...");
            System.out.flush();

            ControllerCarrera.simularCarreraTiempoReal(jugadores, "Carrera Test", 1200, new CarreraPasoListener() {
                @Override
                public void onPasoCalculado(Map<String, Integer> progresoPorJugador) {
                    System.out.println("Update: " + progresoPorJugador);
                }

                @Override
                public void onCarreraTerminada(List<String> ordenLlegada) {
                    System.out.println("Simulation finished!");
                    System.out.println("Arrival order: " + ordenLlegada);
                    System.exit(0); // Detenemos la consola cuando termina el hilo en segundo plano
                }
            });

        } catch (Throwable t) {
            t.printStackTrace();
            System.out.flush();
        }
    }
}