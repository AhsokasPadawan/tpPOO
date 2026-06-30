package models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProgresoCarrera {
    private final List<Map<String, Integer>> momentos;
    private final List<String> ordenLlegada;

    public ProgresoCarrera(List<Map<String, Integer>> momentos, List<String> ordenLlegada) {
        this.momentos = Collections.unmodifiableList(new ArrayList<>(momentos));
        this.ordenLlegada = Collections.unmodifiableList(new ArrayList<>(ordenLlegada));
    }

    public List<Map<String, Integer>> getMomentos() {
        return momentos;
    }

    public List<String> getOrdenLlegada() {
        return ordenLlegada;
    }

    public static ProgresoCarrera desdeListaDeMapas(List<Map<String, Integer>> mapasDeMomentos, List<String> ordenLlegada) {
        List<Map<String, Integer>> listaMomentos = new ArrayList<>();
        for (Map<String, Integer> mapa : mapasDeMomentos) {
            listaMomentos.add(Collections.unmodifiableMap(new LinkedHashMap<>(mapa)));
        }
        return new ProgresoCarrera(listaMomentos, ordenLlegada);
    }
}
