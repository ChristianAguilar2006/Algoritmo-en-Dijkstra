package laboratorio.dijkstra;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class VistaGrafo extends JPanel {

    private static final int RADIO_NODO = 28;
    private static final int DELAY_MS = 1400;
    private static final int ALTURA_MAPA = 520;

    private final Grafo grafo;
    private final List<PasoDijkstra> pasos;
    private final String origen;
    private final String destino;
    private final Map<String, Point> posiciones;

    private final JLabel lblPaso;
    private final JLabel lblCola;
    private final JSlider slider;
    private final JButton btnPlay;

    private int indicePaso;
    private Timer timer;
    private boolean reproduciendo;

    public static void mostrar(Grafo grafo, ResultadoAnimacion animacion,
                               String origen, String destino) {
        SwingUtilities.invokeLater(() -> {
            JFrame ventana = new JFrame("Laboratorio Dijkstra");
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.add(new VistaGrafo(grafo, animacion, origen, destino));
            ventana.pack();
            ventana.setLocationRelativeTo(null);
            ventana.setVisible(true);
        });
    }

    public VistaGrafo(Grafo grafo, ResultadoAnimacion animacion,
                      String origen, String destino) {
        this.grafo = grafo;
        this.pasos = animacion.pasos();
        this.origen = origen;
        this.destino = destino;
        this.posiciones = crearPosiciones();

        setLayout(new BorderLayout(0, 8));
        setPreferredSize(new Dimension(980, 680));
        setBackground(Color.WHITE);

        lblPaso = new JLabel();
        lblPaso.setFont(new Font("SansSerif", Font.PLAIN, 13));

        lblCola = new JLabel();
        lblCola.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lblCola.setForeground(new Color(60, 60, 60));

        slider = new JSlider(0, Math.max(0, pasos.size() - 1), 0);
        slider.setMajorTickSpacing(1);
        slider.setPaintTicks(true);

        btnPlay = new JButton("Reproducir");
        JButton btnAnterior = new JButton("< Anterior");
        JButton btnSiguiente = new JButton("Siguiente >");
        JButton btnReiniciar = new JButton("Reiniciar");

        JPanel controles = new JPanel(new BorderLayout(8, 6));
        controles.setBackground(Color.WHITE);
        controles.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 12, 12, 12));
        controles.add(lblPaso, BorderLayout.NORTH);
        controles.add(lblCola, BorderLayout.CENTER);
        controles.add(slider, BorderLayout.SOUTH);

        JPanel botones = new JPanel();
        botones.setBackground(Color.WHITE);
        botones.add(btnAnterior);
        botones.add(btnPlay);
        botones.add(btnSiguiente);
        botones.add(btnReiniciar);

        JPanel sur = new JPanel(new BorderLayout());
        sur.setBackground(Color.WHITE);
        sur.add(controles, BorderLayout.CENTER);
        sur.add(botones, BorderLayout.SOUTH);

        add(sur, BorderLayout.SOUTH);

        btnAnterior.addActionListener(e -> {
            pausar();
            actualizarPaso(indicePaso - 1);
        });

        btnSiguiente.addActionListener(e -> {
            if (indicePaso < pasos.size() - 1) {
                actualizarPaso(indicePaso + 1);
            } else {
                pausar();
            }
        });

        btnPlay.addActionListener(e -> {
            if (reproduciendo) {
                pausar();
            } else {
                reproducir();
            }
        });

        btnReiniciar.addActionListener(e -> {
            pausar();
            actualizarPaso(0);
            reproducir();
        });

        slider.addChangeListener(e -> {
            if (!slider.getValueIsAdjusting()) {
                pausar();
                actualizarPaso(slider.getValue());
            }
        });

        timer = new Timer(DELAY_MS, e -> {
            if (indicePaso < pasos.size() - 1) {
                actualizarPaso(indicePaso + 1);
            } else {
                pausar();
            }
        });

        actualizarPaso(0);
        SwingUtilities.invokeLater(this::reproducir);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        PasoDijkstra paso = pasos.get(indicePaso);
        Set<String> aristasDibujadas = new HashSet<>();
        Set<String> aristasRuta = aristasDeLaRuta(paso);

        for (String vertice : grafo.getVertices()) {
            for (Arista arista : grafo.getAristas(vertice)) {
                String clave = claveArista(vertice, arista.getDestino());
                if (!aristasDibujadas.add(clave)) {
                    continue;
                }

                Point p1 = posiciones.get(vertice);
                Point p2 = posiciones.get(arista.getDestino());
                boolean enRuta = aristasRuta.contains(clave);
                boolean activa = paso.getTipo() == PasoDijkstra.Tipo.ACTUALIZAR_VECINO
                        && clave.equals(claveArista(paso.getNodoActual(), paso.getVecino()));

                dibujarArista(g2, p1, p2, arista.getConsumo(), enRuta, activa);
            }
        }

        for (String nombre : grafo.getVertices()) {
            dibujarNodo(g2, nombre, posiciones.get(nombre), paso);
        }

        dibujarLeyenda(g2);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(980, ALTURA_MAPA + 160);
    }

    private void reproducir() {
        if (indicePaso >= pasos.size() - 1) {
            actualizarPaso(0);
        }
        reproduciendo = true;
        btnPlay.setText("Pausar");
        timer.start();
    }

    private void pausar() {
        reproduciendo = false;
        btnPlay.setText("Reproducir");
        timer.stop();
    }

    private void actualizarPaso(int nuevoIndice) {
        indicePaso = Math.max(0, Math.min(nuevoIndice, pasos.size() - 1));
        slider.setValue(indicePaso);

        PasoDijkstra paso = pasos.get(indicePaso);
        lblPaso.setText(String.format("Paso %d/%d  |  %s",
                indicePaso + 1, pasos.size(), paso.getMensaje()));
        lblCola.setText(paso.getColaPrioridad().isEmpty()
                ? "PriorityQueue: (vacia)"
                : "PriorityQueue: " + paso.getColaPrioridad());

        repaint();
    }

    private Map<String, Point> crearPosiciones() {
        Map<String, Point> mapa = new HashMap<>();
        mapa.put("Valle de los Chillos", new Point(90, 380));
        mapa.put("El Trébol", new Point(240, 270));
        mapa.put("La Marín", new Point(400, 130));
        mapa.put("La Carolina", new Point(580, 110));
        mapa.put("Granados", new Point(370, 380));
        mapa.put("UDLA Park", new Point(720, 240));
        return mapa;
    }

    private Set<String> aristasDeLaRuta(PasoDijkstra paso) {
        Set<String> aristas = new HashSet<>();
        if (paso.getTipo() != PasoDijkstra.Tipo.FINALIZAR) {
            return aristas;
        }
        List<String> ruta = paso.getRutaFinal();
        for (int i = 0; i < ruta.size() - 1; i++) {
            aristas.add(claveArista(ruta.get(i), ruta.get(i + 1)));
        }
        return aristas;
    }

    private String claveArista(String a, String b) {
        return a.compareTo(b) < 0 ? a + "|" + b : b + "|" + a;
    }

    private void dibujarArista(Graphics2D g2, Point p1, Point p2,
                               int consumo, boolean enRuta, boolean activa) {
        double angulo = Math.atan2(p2.y - p1.y, p2.x - p1.x);
        int x1 = p1.x + (int) (Math.cos(angulo) * RADIO_NODO);
        int y1 = p1.y + (int) (Math.sin(angulo) * RADIO_NODO);
        int x2 = p2.x - (int) (Math.cos(angulo) * RADIO_NODO);
        int y2 = p2.y - (int) (Math.sin(angulo) * RADIO_NODO);

        g2.setColor(enRuta ? new Color(34, 139, 34)
                : activa ? new Color(255, 140, 0) : new Color(190, 190, 190));
        g2.setStroke(new BasicStroke(enRuta ? 5 : activa ? 4 : 2));
        g2.drawLine(x1, y1, x2, y2);

        String texto = consumo + " Wh";
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        FontMetrics fm = g2.getFontMetrics();
        int mx = (x1 + x2) / 2;
        int my = (y1 + y2) / 2;
        int ancho = fm.stringWidth(texto) + 8;
        int alto = fm.getHeight();

        g2.setColor(enRuta ? new Color(220, 255, 220)
                : activa ? new Color(255, 235, 200) : new Color(245, 245, 245));
        g2.fillRoundRect(mx - ancho / 2, my - alto / 2 - 2, ancho, alto, 8, 8);
        g2.setColor(enRuta ? new Color(0, 100, 0)
                : activa ? new Color(180, 90, 0) : Color.DARK_GRAY);
        g2.drawString(texto, mx - fm.stringWidth(texto) / 2, my + fm.getAscent() / 2 - 2);
    }

    private void dibujarNodo(Graphics2D g2, String nombre, Point centro, PasoDijkstra paso) {
        int distancia = paso.getDistancias().getOrDefault(nombre, Integer.MAX_VALUE);
        boolean visitado = paso.getVisitados().contains(nombre);
        boolean esActual = nombre.equals(paso.getNodoActual())
                && paso.getTipo() != PasoDijkstra.Tipo.FINALIZAR;
        boolean esVecino = nombre.equals(paso.getVecino())
                && paso.getTipo() == PasoDijkstra.Tipo.ACTUALIZAR_VECINO;
        boolean enCola = !visitado && distancia < Integer.MAX_VALUE;

        Color fondo;
        Color borde;
        Color texto;

        if (nombre.equals(origen)) {
            fondo = new Color(66, 133, 244);
            borde = new Color(25, 80, 180);
            texto = Color.WHITE;
        } else if (nombre.equals(destino)) {
            fondo = new Color(234, 67, 53);
            borde = new Color(180, 30, 20);
            texto = Color.WHITE;
        } else if (paso.getTipo() == PasoDijkstra.Tipo.FINALIZAR
                && paso.getRutaFinal().contains(nombre)) {
            fondo = new Color(52, 168, 83);
            borde = new Color(30, 120, 50);
            texto = Color.WHITE;
        } else if (esActual) {
            fondo = new Color(255, 193, 7);
            borde = new Color(200, 130, 0);
            texto = Color.BLACK;
        } else if (esVecino) {
            fondo = new Color(255, 224, 130);
            borde = new Color(230, 140, 0);
            texto = Color.BLACK;
        } else if (visitado) {
            fondo = new Color(129, 199, 132);
            borde = new Color(46, 125, 50);
            texto = Color.WHITE;
        } else if (enCola) {
            fondo = new Color(187, 222, 251);
            borde = new Color(30, 136, 229);
            texto = Color.BLACK;
        } else {
            fondo = new Color(240, 240, 240);
            borde = new Color(150, 150, 150);
            texto = Color.BLACK;
        }

        if (esActual) {
            g2.setColor(new Color(255, 152, 0, 80));
            g2.fillOval(centro.x - RADIO_NODO - 8, centro.y - RADIO_NODO - 8,
                    (RADIO_NODO + 8) * 2, (RADIO_NODO + 8) * 2);
        }

        g2.setColor(fondo);
        g2.fillOval(centro.x - RADIO_NODO, centro.y - RADIO_NODO,
                RADIO_NODO * 2, RADIO_NODO * 2);
        g2.setColor(borde);
        g2.setStroke(new BasicStroke(esActual ? 3 : 2));
        g2.drawOval(centro.x - RADIO_NODO, centro.y - RADIO_NODO,
                RADIO_NODO * 2, RADIO_NODO * 2);

        g2.setColor(texto);
        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        dibujarEtiquetaNodo(g2, nombre, centro);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        String distTexto = distancia >= Integer.MAX_VALUE ? "INF Wh" : distancia + " Wh";
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Color.DARK_GRAY);
        g2.drawString(distTexto, centro.x - fm.stringWidth(distTexto) / 2,
                centro.y + RADIO_NODO + 16);
    }

    private void dibujarEtiquetaNodo(Graphics2D g2, String nombre, Point centro) {
        String[] lineas = switch (nombre) {
            case "Valle de los Chillos" -> new String[]{"Valle", "Chillos"};
            case "El Trébol" -> new String[]{"El", "Trébol"};
            case "La Marín" -> new String[]{"La", "Marín"};
            case "La Carolina" -> new String[]{"La", "Carolina"};
            case "UDLA Park" -> new String[]{"UDLA", "Park"};
            default -> new String[]{nombre};
        };

        FontMetrics fm = g2.getFontMetrics();
        int y = centro.y - (lineas.length * fm.getHeight()) / 2 + fm.getAscent();
        for (String linea : lineas) {
            g2.drawString(linea, centro.x - fm.stringWidth(linea) / 2, y);
            y += fm.getHeight();
        }
    }

    private void dibujarLeyenda(Graphics2D g2) {
        int y = ALTURA_MAPA - 20;
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        dibujarItemLeyenda(g2, 20, y, new Color(66, 133, 244), "Origen");
        dibujarItemLeyenda(g2, 100, y, new Color(234, 67, 53), "Destino");
        dibujarItemLeyenda(g2, 190, y, new Color(255, 193, 7), "Procesando");
        dibujarItemLeyenda(g2, 300, y, new Color(129, 199, 132), "Visitado");
        dibujarItemLeyenda(g2, 400, y, new Color(187, 222, 251), "En cola");
        dibujarItemLeyenda(g2, 490, y, new Color(52, 168, 83), "Ruta final");
    }

    private void dibujarItemLeyenda(Graphics2D g2, int x, int y, Color color, String texto) {
        g2.setColor(color);
        g2.fillOval(x, y - 9, 12, 12);
        g2.setColor(Color.BLACK);
        g2.drawString(texto, x + 16, y + 1);
    }
}
