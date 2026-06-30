import controllers.ControllerJugador;
import controllers.ControllerCarrera;
import models.Jugador;
import models.ProgresoCarrera;
import java.util.List;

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

            System.out.println("Simulating race with DB players...");
            System.out.flush();
            ProgresoCarrera progreso = ControllerCarrera.simularCarrera(jugadores, "Carrera Test", 1200);
            System.out.println("Simulation finished! Moments: " + progreso.getMomentos().size());
            System.out.println("Arrival order: " + progreso.getOrdenLlegada());
            System.out.flush();
        } catch (Throwable t) {
            t.printStackTrace();
            System.out.flush();
        }
    }
}
