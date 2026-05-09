package gui;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import logica.Paso;

public class PanelVisual extends JPanel {
    private int[] datos;
    private int indiceMinimo = -1;       // posición del mínimo actual
    private int indiceComparacion = -1;  // posición que se está comparando
    private int indiceIntercambioA = -1; // índices del último intercambio
    private int indiceIntercambioB = -1;

    private Color colorNormal = new Color(70, 130, 180);
    private Color colorBuscarMin = new Color(255, 200, 100); // naranja suave para búsqueda
    private Color colorComparacion = Color.ORANGE;
    private Color colorIntercambio = Color.GREEN;
    private Color colorMinEncontrado = Color.YELLOW;

    public void setDatos(int[] datos) {
        this.datos = datos.clone();
        limpiarResaltados();
        repaint();
    }

    private void limpiarResaltados() {
        indiceMinimo = -1;
        indiceComparacion = -1;
        indiceIntercambioA = -1;
        indiceIntercambioB = -1;
    }

    public void actualizarPaso(Paso paso) {
        if (paso != null) {
            this.datos = paso.estadoArreglo.clone();
            // Limpiamos resaltados anteriores y aplicamos el nuevo
            limpiarResaltados();
            switch (paso.tipo) {
                case BUSCAR_MIN:
                    // Se inicia la búsqueda, el índice i es indiceA
                    indiceBuscarMin = paso.indiceA; // opcional, podríamos resaltar el límite
                    break;
                case COMPARAR:
                    indiceMinimo = paso.indiceA;    // mínimo actual
                    indiceComparacion = paso.indiceB; // posición comparando
                    break;
                case MIN_ENCONTRADO:
                    indiceMinimo = paso.indiceA; // nuevo mínimo
                    // desaparece comparación
                    indiceComparacion = -1;
                    break;
                case INTERCAMBIO:
                    indiceIntercambioA = paso.indiceA;
                    indiceIntercambioB = paso.indiceB;
                    // (si fueron iguales, fue un "no intercambio")
                    break;
            }
        }
        repaint();
    }

    // Variable extra para resaltar el inicio de búsqueda (puede usarse para pintar el límite)
    private int indiceBuscarMin = -1;

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (datos == null) return;
        int ancho = getWidth();
        int alto = getHeight();
        int maxValor = 1;
        for (int v : datos) if (v > maxValor) maxValor = v;
        int barWidth = Math.max(10, ancho / datos.length);

        for (int i = 0; i < datos.length; i++) {
            int barHeight = (int)((double)datos[i] / maxValor * (alto - 20));
            int x = i * (ancho / datos.length);
            int y = alto - barHeight;

            // Color por defecto
            g.setColor(colorNormal);

            // Resaltados especiales
            if (i == indiceIntercambioA || i == indiceIntercambioB) {
                g.setColor(colorIntercambio);
            } else if (i == indiceMinimo) {
                g.setColor(colorMinEncontrado);
            } else if (i == indiceComparacion) {
                g.setColor(colorComparacion);
            } else if (i == indiceBuscarMin) {
                g.setColor(colorBuscarMin);
            }

            g.fillRect(x, y, barWidth - 2, barHeight);
            g.setColor(Color.BLACK);
            g.drawString(String.valueOf(datos[i]), x + barWidth/4, y - 5);
        }

        // Línea indicando el límite de la zona ordenada (si hay búsqueda activa)
        if (indiceBuscarMin >= 0 && indiceBuscarMin < datos.length) {
            g.setColor(Color.RED);
            int x = indiceBuscarMin * (ancho / datos.length);
            g.drawLine(x, 0, x, alto);
        }
    }
}