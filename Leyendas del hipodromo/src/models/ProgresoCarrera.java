package models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProgresoCarrera {
    private final List<MomentoCarrera> momentos;
    private final List<String> ordenLlegada;

    public ProgresoCarrera(List<MomentoCarrera> momentos, List<String> ordenLlegada) {
        this.momentos = Collections.unmodifiableList(new ArrayList<>(momentos));
        this.ordenLlegada = Collections.unmodifiableList(new ArrayList<>(ordenLlegada));
    }

    public List<MomentoCarrera> getMomentos() {
        return momentos;
    }

    public List<String> getOrdenLlegada() {
        return ordenLlegada;
    }

    public static ProgresoCarrera desdeListaDeMapas(List<Map<String, Integer>> mapasDeMomentos, List<String> ordenLlegada) {
        List<MomentoCarrera> listaMomentos = new ArrayList<>();
        for (Map<String, Integer> mapa : mapasDeMomentos) {
            listaMomentos.add(new MomentoCarrera(new LinkedHashMap<>(mapa)));
        }
        return new ProgresoCarrera(listaMomentos, ordenLlegada);
    }
}
