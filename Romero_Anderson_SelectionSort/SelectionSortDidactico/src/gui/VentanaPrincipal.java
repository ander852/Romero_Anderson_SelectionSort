package gui;

import datos.GeneradorDatos;
import logica.*;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class VentanaPrincipal extends JFrame {
    private PanelVisual panelVisual;
    private PanelGrafico panelGrafico;
    private JTextArea areaExplicacion;
    private JButton btnCargarAleatorio, btnCargarArchivo, btnVisualizar, btnAnalizar;
    private int[] datosActuales;
    private List<Paso> pasos;
    private int pasoActual = 0;

    public VentanaPrincipal() {
        setTitle("Selection Sort - Explicación Didáctica");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 700);
        setLayout(new BorderLayout());

        // Panel superior: explicación
        areaExplicacion = new JTextArea(5, 40);
        areaExplicacion.setEditable(false);
        areaExplicacion.setText("""
                SELECTION SORT: ¿Cómo funciona?
                Divide el arreglo en dos partes: sublista ordenada (izquierda) y desordenada (derecha).
                En cada iteración, busca el elemento mínimo de la parte desordenada y lo intercambia
                con el primer elemento de esa parte. Luego expande la sublista ordenada un lugar.
                Complejidad: O(n²) comparaciones en todos los casos. Intercambios: O(n).
                """);
        add(new JScrollPane(areaExplicacion), BorderLayout.NORTH);

        // Panel central: visualización
        panelVisual = new PanelVisual();
        panelVisual.setPreferredSize(new Dimension(800, 300));
        panelVisual.setBorder(BorderFactory.createTitledBorder("Visualización del arreglo"));
        add(panelVisual, BorderLayout.CENTER);

        // Panel inferior: controles y gráfica
        JPanel panelInferior = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);

        btnCargarAleatorio = new JButton("Cargar Aleatorio (20)");
        btnCargarArchivo = new JButton("Cargar desde Archivo");
        btnVisualizar = new JButton("Iniciar Visualización");
        btnAnalizar = new JButton("Analizar Complejidad");

        gbc.gridx=0; gbc.gridy=0; panelInferior.add(btnCargarAleatorio, gbc);
        gbc.gridx=1; panelInferior.add(btnCargarArchivo, gbc);
        gbc.gridx=2; panelInferior.add(btnVisualizar, gbc);
        gbc.gridx=0; gbc.gridy=1; gbc.gridwidth=3;
        panelGrafico = new PanelGrafico();
        panelGrafico.setPreferredSize(new Dimension(400, 200));
        panelGrafico.setBorder(BorderFactory.createTitledBorder("Gráfica T(n)"));
        panelInferior.add(panelGrafico, gbc);
        gbc.gridx=2; gbc.gridy=2; panelInferior.add(btnAnalizar, gbc);

        add(panelInferior, BorderLayout.SOUTH);

        // Listeners
        btnCargarAleatorio.addActionListener(e -> {
            datosActuales = GeneradorDatos.generarAleatorio(20, 50);
            panelVisual.setDatos(datosActuales);
            pasos = null;
            pasoActual = 0;
        });

        btnCargarArchivo.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    datosActuales = GeneradorDatos.cargarDesdeArchivo(fc.getSelectedFile().getAbsolutePath());
                    panelVisual.setDatos(datosActuales);
                    pasos = null;
                    pasoActual = 0;
                } catch (IOException | NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Error al leer archivo: " + ex.getMessage());
                }
            }
        });

        btnVisualizar.addActionListener(e -> {
            if (datosActuales == null) {
                JOptionPane.showMessageDialog(this, "Cargue primero los datos.");
                return;
            }
            pasos = Ordenador.selectionSortConPasos(datosActuales);
            pasoActual = 0;
            areaExplicacion.append("Iniciando visualización paso a paso...\n");
            // Ejecutar pasos cada 500 ms
            Executors.newSingleThreadScheduledExecutor().scheduleAtFixedRate(() -> {
                if (pasoActual < pasos.size()) {
                    Paso p = pasos.get(pasoActual);
                    SwingUtilities.invokeLater(() -> {
                        panelVisual.actualizarPaso(p);
                        areaExplicacion.append(String.format("Paso %d: %s (índices %d, %d)\n",
                                pasoActual+1, p.tipo, p.indiceA, p.indiceB));
                    });
                    pasoActual++;
                } else {
                    areaExplicacion.append("¡Ordenación completada!\n");
                    throw new RuntimeException("Finalizado"); // detener scheduler
                }
            }, 0, 600, TimeUnit.MILLISECONDS);
        });

        btnAnalizar.addActionListener(e -> {
            int[] tamanos = {100, 200, 400, 800, 1600};
            List<AnalizadorComplejidad.Resultado> res = AnalizadorComplejidad.analizar(tamanos, 5);
            panelGrafico.setResultados(res);
            areaExplicacion.append("Análisis de complejidad terminado. Comparación con O(n²).\n");
        });

        // Datos iniciales
        datosActuales = GeneradorDatos.generarAleatorio(20, 50);
        panelVisual.setDatos(datosActuales);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}