package laboratorio.dijkstra;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

public class Grafo {

    private final Map<String, List<Arista>> adyacencias = new HashMap<>();

    public void agregarVertice(String nombre) {
        adyacencias.putIfAbsent(nombre, new ArrayList<>());
    }

    public void agregarArista(String origen, String destino, int consumo) {
        adyacencias.get(origen).add(new Arista(destino, consumo));
        adyacencias.get(destino).add(new Arista(origen, consumo));
    }

    public Set<String> getVertices() {
        return adyacencias.keySet();
    }

    public List<Arista> getAristas(String vertice) {
        return adyacencias.get(vertice);
    }

    public void mostrarGrafo() {
        System.out.println("\n=== RED VIAL ===");
        for (String nodo : adyacencias.keySet()) {
            System.out.println(nodo + " -> " + adyacencias.get(nodo));
        }
    }

    public ResultadoAnimacion dijkstra(String origen, String destino) {
        List<PasoDijkstra> pasos = new ArrayList<>();
        Map<String, Integer> distancia = new HashMap<>();
        Map<String, String> anterior = new HashMap<>();
        PriorityQueue<NodoPrioridad> cola = new PriorityQueue<>();
        Set<String> visitados = new HashSet<>();

        for (String nodo : adyacencias.keySet()) {
            distancia.put(nodo, Integer.MAX_VALUE);
        }

        distancia.put(origen, 0);
        cola.add(new NodoPrioridad(origen, 0));

        pasos.add(new PasoDijkstra(
                PasoDijkstra.Tipo.INICIO,
                "Inicio desde " + origen + " con costo 0 Wh.",
                origen, null, visitados, distancia, snapshotCola(cola), null));

        while (!cola.isEmpty()) {
            NodoPrioridad actual = cola.poll();
            String nombreActual = actual.getNombre();

            if (visitados.contains(nombreActual)) {
                continue;
            }

            visitados.add(nombreActual);

            pasos.add(new PasoDijkstra(
                    PasoDijkstra.Tipo.CONFIRMAR_NODO,
                    "Se visita " + nombreActual + " con costo "
                            + actual.getCostoAcumulado() + " Wh.",
                    nombreActual, null, visitados, distancia, snapshotCola(cola), null));

            for (Arista arista : adyacencias.get(nombreActual)) {
                String vecino = arista.getDestino();
                int nuevoCosto = distancia.get(nombreActual) + arista.getConsumo();

                if (nuevoCosto < distancia.get(vecino)) {
                    distancia.put(vecino, nuevoCosto);
                    anterior.put(vecino, nombreActual);
                    cola.add(new NodoPrioridad(vecino, nuevoCosto));

                    pasos.add(new PasoDijkstra(
                            PasoDijkstra.Tipo.ACTUALIZAR_VECINO,
                            "Mejor ruta a " + vecino + ": " + nuevoCosto + " Wh.",
                            nombreActual, vecino, visitados, distancia, snapshotCola(cola), null));
                }
            }
        }

        LinkedList<String> ruta = new LinkedList<>();
        String nodo = destino;
        while (nodo != null) {
            ruta.addFirst(nodo);
            nodo = anterior.get(nodo);
        }

        ResultadoRuta resultado = new ResultadoRuta(ruta, distancia.get(destino));

        pasos.add(new PasoDijkstra(
                PasoDijkstra.Tipo.FINALIZAR,
                "Ruta optima: " + resultado.getConsumoTotal() + " Wh.",
                destino, null, visitados, distancia, List.of(), ruta));

        return new ResultadoAnimacion(resultado, pasos);
    }

    private List<String> snapshotCola(PriorityQueue<NodoPrioridad> cola) {
        List<NodoPrioridad> copia = new ArrayList<>(cola);
        copia.sort(Comparator.comparingInt(NodoPrioridad::getCostoAcumulado));
        List<String> descripcion = new ArrayList<>();
        for (NodoPrioridad nodo : copia) {
            descripcion.add(nodo.getNombre() + " (" + nodo.getCostoAcumulado() + " Wh)");
        }
        return descripcion;
    }
}
