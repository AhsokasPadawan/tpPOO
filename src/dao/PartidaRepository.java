package dao;

import models.Partida;
import java.util.List;

public class PartidaRepository extends GenericJpaRepository<Partida, Long> {

    private static PartidaRepository instance;

    private PartidaRepository() {
        super(Partida.class);
    }

    public static PartidaRepository getInstance() {
        if (instance == null) {
            instance = new PartidaRepository();
        }
        return instance;
    }

    public List<Partida> listarPartidas() {
        return listarTodos();
    }
}
