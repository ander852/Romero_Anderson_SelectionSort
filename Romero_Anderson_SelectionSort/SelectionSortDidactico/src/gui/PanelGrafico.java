package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.util.List;
import logica.AnalizadorComplejidad.Resultado;

public class PanelGrafico extends JPanel {

    private List<Resultado> resultados;
    private long maxTiempo = 1;

    // Márgenes del área de trazado
    private static final int MAR_IZQ = 72;  // espacio para valores del eje Y
    private static final int MAR_DER = 20;
    private static final int MAR_SUP = 28;
    private static final int MAR_INF = 58;  // espacio para etiquetas X rotadas

    private static final int TICKS_Y = 5;   // número de divisiones en el eje Y

    public void setResultados(List<Resultado> resultados) {
        this.resultados = resultados;
        maxTiempo = Math.max(1,
            resultados.stream().mapToLong(r -> r.tiempoMs).max().orElse(1));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (resultados == null || resultados.isEmpty()) return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,     RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int plotW = w - MAR_IZQ - MAR_DER;   // ancho del área útil
        int plotH = h - MAR_SUP - MAR_INF;   // alto del área útil

        // ── Fondo ──────────────────────────────────────────────────────────
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, w, h);

        Font fontSmall  = new Font("SansSerif", Font.PLAIN,  10);
        Font fontLabel  = new Font("SansSerif", Font.BOLD,   11);
        FontMetrics fmS = g2.getFontMetrics(fontSmall);

        int maxN = resultados.get(resultados.size() - 1).n;

        // ── Rejilla horizontal + ticks + valores eje Y ─────────────────────
        g2.setFont(fontSmall);
        for (int i = 0; i <= TICKS_Y; i++) {
            long val = maxTiempo * i / TICKS_Y;
            int  y   = MAR_SUP + plotH - (int)((double) i / TICKS_Y * plotH);

            // línea de rejilla suave
            g2.setColor(new Color(220, 220, 220));
            g2.setStroke(new BasicStroke(0.8f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL,
                                         0, new float[]{4f, 3f}, 0));
            g2.drawLine(MAR_IZQ, y, MAR_IZQ + plotW, y);

            // tick sobre el eje Y
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(MAR_IZQ - 4, y, MAR_IZQ, y);

            // valor numérico alineado a la derecha del margen
            String lbl = String.valueOf(val);
            int lw = fmS.stringWidth(lbl);
            g2.drawString(lbl, MAR_IZQ - 7 - lw, y + fmS.getAscent() / 2 - 1);
        }

        // ── Ejes principales ───────────────────────────────────────────────
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(1.8f));
        g2.drawLine(MAR_IZQ, MAR_SUP,          MAR_IZQ, MAR_SUP + plotH);           // eje Y
        g2.drawLine(MAR_IZQ, MAR_SUP + plotH,  MAR_IZQ + plotW, MAR_SUP + plotH);   // eje X

        // ── Etiqueta eje Y (rotada 90°) ────────────────────────────────────
        g2.setFont(fontLabel);
        String yLabel = "Tiempo (\u00b5s)";
        FontMetrics fmL = g2.getFontMetrics(fontLabel);
        AffineTransform origTransform = g2.getTransform();
        int yLabelX = 13;
        int yLabelY = MAR_SUP + plotH / 2 + fmL.stringWidth(yLabel) / 2;
        g2.rotate(-Math.PI / 2, yLabelX, yLabelY);
        g2.drawString(yLabel, yLabelX, yLabelY);
        g2.setTransform(origTransform);

        // ── Etiqueta eje X ─────────────────────────────────────────────────
        g2.setFont(fontLabel);
        String xLabel = "Tama\u00f1o (n)";
        int xLabelW = fmL.stringWidth(xLabel);
        g2.drawString(xLabel, MAR_IZQ + plotW / 2 - xLabelW / 2, h - 3);

        // ── Curva teórica O(n²) en rojo ────────────────────────────────────
        g2.setColor(new Color(210, 40, 40));
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int puntos = 60;
        for (int i = 0; i < puntos - 1; i++) {
            double n1 = (double) maxN * i / puntos;
            double n2 = (double) maxN * (i + 1) / puntos;
            double t1 = (n1 * n1) / ((double) maxN * maxN) * maxTiempo;
            double t2 = (n2 * n2) / ((double) maxN * maxN) * maxTiempo;
            int x1 = MAR_IZQ + (int)(n1 / maxN * plotW);
            int y1 = MAR_SUP + plotH - (int)(t1 / maxTiempo * plotH);
            int x2 = MAR_IZQ + (int)(n2 / maxN * plotW);
            int y2 = MAR_SUP + plotH - (int)(t2 / maxTiempo * plotH);
            g2.drawLine(x1, y1, x2, y2);
        }

        // ── Líneas de conexión entre puntos reales (azul) ──────────────────
        g2.setColor(new Color(25, 100, 200));
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int xPrev = -1, yPrev = -1;
        for (Resultado r : resultados) {
            int x = MAR_IZQ + (int)((double) r.n / maxN * plotW);
            int y = MAR_SUP + plotH - (int)((double) r.tiempoMs / maxTiempo * plotH);
            if (xPrev >= 0) g2.drawLine(xPrev, yPrev, x, y);
            xPrev = x; yPrev = y;
        }

        // ── Puntos (círculo azul + anillo blanco) y etiquetas X rotadas ────
        g2.setFont(fontSmall);
        for (Resultado r : resultados) {
            int x = MAR_IZQ + (int)((double) r.n / maxN * plotW);
            int y = MAR_SUP + plotH - (int)((double) r.tiempoMs / maxTiempo * plotH);

            // punto con anillo blanco
            g2.setColor(new Color(25, 100, 200));
            g2.setStroke(new BasicStroke(1f));
            g2.fillOval(x - 5, y - 5, 10, 10);
            g2.setColor(Color.WHITE);
            g2.fillOval(x - 3, y - 3, 6, 6);

            // tick bajo el eje X
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(x, MAR_SUP + plotH, x, MAR_SUP + plotH + 4);

            // etiqueta "n=XXX" rotada -45° para evitar solapamiento
            AffineTransform at = g2.getTransform();
            g2.translate(x, MAR_SUP + plotH + 6);
            g2.rotate(-Math.PI / 4);
            g2.setColor(Color.BLACK);
            g2.drawString("n=" + r.n, 0, fmS.getAscent());
            g2.setTransform(at);
        }

        // ── Leyenda (esquina superior derecha del área de trazado) ─────────
        int lx = MAR_IZQ + plotW - 75;
        int ly = MAR_SUP + 8;
        g2.setFont(fontSmall);

        g2.setColor(new Color(25, 100, 200));
        g2.setStroke(new BasicStroke(2f));
        g2.drawLine(lx, ly + 4, lx + 16, ly + 4);
        g2.fillOval(lx + 5, ly, 6, 6);
        g2.setColor(Color.BLACK);
        g2.drawString("Real", lx + 20, ly + 8);

        g2.setColor(new Color(210, 40, 40));
        g2.setStroke(new BasicStroke(2f));
        g2.drawLine(lx, ly + 19, lx + 16, ly + 19);
        g2.setColor(Color.BLACK);
        g2.drawString("O(n\u00b2)", lx + 20, ly + 23);
    }
}