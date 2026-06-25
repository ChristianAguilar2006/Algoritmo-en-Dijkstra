package laboratorio.dijkstra;

public class Main {

    private static final String ORIGEN = "Valle de los Chillos";
    private static final String DESTINO = "UDLA Park";

    public static void main(String[] args) {
        Grafo ciudad = new Grafo();

        ciudad.agregarVertice(ORIGEN);
        ciudad.agregarVertice("El Trébol");
        ciudad.agregarVertice("La Marín");
        ciudad.agregarVertice("La Carolina");
        ciudad.agregarVertice("Granados");
        ciudad.agregarVertice(DESTINO);

        ciudad.agregarArista(ORIGEN, "El Trébol", 120);
        ciudad.agregarArista("El Trébol", "La Marín", 80);
        ciudad.agregarArista("El Trébol", "Granados", 160);
        ciudad.agregarArista("La Marín", "La Carolina", 100);
        ciudad.agregarArista("La Carolina", DESTINO, 70);
        ciudad.agregarArista("Granados", DESTINO, 90);
        ciudad.agregarArista(ORIGEN, "Granados", 300);
        ciudad.agregarArista("La Marín", DESTINO, 150);

        ciudad.mostrarGrafo();

        System.out.println("\nCalculando la ruta de menor consumo...\n");

        ResultadoAnimacion animacion = ciudad.dijkstra(ORIGEN, DESTINO);
        System.out.println(animacion.resultado());

        VistaGrafo.mostrar(ciudad, animacion, ORIGEN, DESTINO);
    }
}
