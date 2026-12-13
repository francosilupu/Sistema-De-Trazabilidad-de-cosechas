package vista.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.JComponent;

/** Línea de tiempo vertical que muestra el recorrido de un lote: cosecha, recepción y despacho. */
final class LineaTiempo extends JComponent {

    /**
     * Un paso del recorrido.
     *
     * @param titulo  nombre del paso
     * @param detalle texto de apoyo
     * @param hecho   true si el paso ya ocurrió
     */
    record Paso(String titulo, String detalle, boolean hecho) {
    }

    private static final int ALTO_PASO = 76;

    private List<Paso> pasos = List.of();

    LineaTiempo() {
        setOpaque(false);
    }

    /** @param pasos pasos a dibujar, en orden cronológico */
    void setPasos(List<Paso> pasos) {
        this.pasos = pasos;
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(420, pasos.size() * ALTO_PASO + 10);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int d = 28;
        int cx = 16;
        for (int i = 0; i < pasos.size(); i++) {
            Paso p = pasos.get(i);
            int y = 8 + i * ALTO_PASO;
            if (i < pasos.size() - 1) {
                g2.setColor(pasos.get(i + 1).hecho() ? Estilos.VERDE : Estilos.BORDE);
                g2.setStroke(new BasicStroke(3f));
                g2.drawLine(cx, y + d, cx, y + ALTO_PASO);
            }
            if (p.hecho()) {
                g2.setColor(Estilos.VERDE);
                g2.fillOval(cx - d / 2, y, d, d);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(cx - 6, y + 14, cx - 2, y + 18);
                g2.drawLine(cx - 2, y + 18, cx + 6, y + 9);
            } else {
                g2.setColor(Color.WHITE);
                g2.fillOval(cx - d / 2, y, d, d);
                g2.setColor(Estilos.BORDE);
                g2.setStroke(new BasicStroke(3f));
                g2.drawOval(cx - d / 2 + 1, y + 1, d - 2, d - 2);
            }
            g2.setFont(Estilos.fuente(java.awt.Font.BOLD, 14));
            g2.setColor(p.hecho() ? Estilos.NEGRO : Estilos.TEXTO_SUAVE);
            g2.drawString(p.titulo(), 48, y + 12);
            g2.setFont(Estilos.fuente(java.awt.Font.PLAIN, 13));
            g2.setColor(Estilos.TEXTO_SUAVE);
            g2.drawString(p.detalle(), 48, y + 32);
        }
        g2.dispose();
    }
}
