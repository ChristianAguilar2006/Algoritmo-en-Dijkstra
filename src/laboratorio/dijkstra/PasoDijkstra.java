package laboratorio.dijkstra;

import java.util.Set;
import java.util.List;
import java.util.Map;

public class PasoDijkstra {

    public enum Tipo {
        INICIO,
        CONFIRMAR_NODO,
        ACTUALIZAR_VECINO,
        FINALIZAR
    }

    private final Tipo tipo;
    private final String mensaje;
    private final String nodoActual;
    private final String vecino;
    private final Set<String> visitados;
    private final Map<String, Integer> distancias;
    private final List<String> colaPrioridad;
    private final List<String> rutaFinal;

    public PasoDijkstra(Tipo tipo, String mensaje, String nodoActual, String vecino,
                        Set<String> visitados, Map<String, Integer> distancias,
                        List<String> colaPrioridad, List<String> rutaFinal) {
        this.tipo = tipo;
        this.mensaje = mensaje;
        this.nodoActual = nodoActual;
        this.vecino = vecino;
        this.visitados = Set.copyOf(visitados);
        this.distancias = Map.copyOf(distancias);
        this.colaPrioridad = List.copyOf(colaPrioridad);
        this.rutaFinal = rutaFinal == null ? List.of() : List.copyOf(rutaFinal);
    }

    public Tipo getTipo() {
        return tipo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public String getNodoActual() {
        return nodoActual;
    }

    public String getVecino() {
        return vecino;
    }

    public Set<String> getVisitados() {
        return visitados;
    }

    public Map<String, Integer> getDistancias() {
        return distancias;
    }

    public List<String> getColaPrioridad() {
        return colaPrioridad;
    }

    public List<String> getRutaFinal() {
        return rutaFinal;
    }
}
