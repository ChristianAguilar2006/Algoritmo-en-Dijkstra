package laboratorio.dijkstra;

import java.util.List;

public class ResultadoRuta {

    private final List<String> ruta;
    private final int consumoTotal;

    public ResultadoRuta(List<String> ruta, int consumoTotal) {
        this.ruta = ruta;
        this.consumoTotal = consumoTotal;
    }

    public List<String> getRuta() {
        return ruta;
    }

    public int getConsumoTotal() {
        return consumoTotal;
    }

    @Override
    public String toString() {
        return "Ruta: " + ruta + "\nConsumo total: " + consumoTotal + " Wh";
    }
}
