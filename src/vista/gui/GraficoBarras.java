package vista.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import java.util.Map;
import javax.swing.JComponent;

/** Gráfico de barras horizontales dibujado con Java2D, sin librerías externas. */
final class GraficoBarras extends JComponent {

    private static final Color[] COLORES = {Estilos.ROJO, new Color(0xD9, 0x4A, 0x4A), new Color(0xE8, 0x8C, 0x8C),
        new Color(0x55, 0x55, 0x55), new Color(0x99, 0x99, 0x99)};

    private List<Map.Entry<String, Double>> datos = List.of();
    private String prefijo = "";
    private String sufijo = "";

    GraficoBarras() {
        setOpaque(false);
        setPreferredSize(new Dimension(380, 240));
    }

    /**
     * @param datos   pares etiqueta-valor, en el orden en que se dibujan
     * @param prefijo texto antes del valor (por ejemplo "S/ ")
     * @param sufijo  texto después del valor (por ejemplo " kg")
     */
    void setDatos(List<Map.Entry<String, Double>> datos, String prefijo, String sufijo) {
        this.datos = datos;
        this.prefijo = prefijo;
        this.sufijo = sufijo;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (datos.isEmpty()) {
            g2.setFont(Estilos.fuente(java.awt.Font.PLAIN, 13));
            g2.setColor(Estilos.TEXTO_SUAVE);
            g2.drawString("Sin datos para mostrar", 10, 24);
            g2.dispose();
            return;
        }
        double max = datos.stream().mapToDouble(Map.Entry::getValue).max().orElse(1);
        FontMetrics fm;
        g2.setFont(Estilos.fuente(java.awt.Font.PLAIN, 13));
        fm = g2.getFontMetrics();
        int anchoEtiqueta = 0;
        for (Map.Entry<String, Double> d : datos) {
            anchoEtiqueta = Math.max(anchoEtiqueta, fm.stringWidth(d.getKey()));
        }
        anchoEtiqueta = Math.min(anchoEtiqueta + 12, getWidth() / 2);
        int anchoValor = 110;
        int inicio = anchoEtiqueta;
        int disponible = Math.max(40, getWidth() - anchoEtiqueta - anchoValor);
        int alto = Math.min(40, Math.max(18, (getHeight() - 10) / datos.size() - 20));
        int paso = alto + 22;
        int y = 8;
        int i = 0;
        for (Map.Entry<String, Double> d : datos) {
            g2.setColor(Estilos.TEXTO);
            g2.setFont(Estilos.fuente(java.awt.Font.PLAIN, 13));
            String etiqueta = d.getKey();
            while (fm.stringWidth(etiqueta) > anchoEtiqueta - 12 && etiqueta.length() > 3) {
                etiqueta = etiqueta.substring(0, etiqueta.length() - 2) + "…";
            }
            g2.drawString(etiqueta, 0, y + (alto + fm.getAscent() - fm.getDescent()) / 2);
            g2.setColor(new Color(0xF1, 0xEE, 0xEA));
            g2.fillRoundRect(inicio, y, disponible, alto, 8, 8);
            int largo = (int) Math.max(4, disponible * (d.getValue() / max));
            g2.setColor(COLORES[i % COLORES.length]);
            g2.fillRoundRect(inicio, y, largo, alto, 8, 8);
            g2.setColor(Estilos.NEGRO);
            g2.setFont(Estilos.fuente(java.awt.Font.BOLD, 12));
            g2.drawString(prefijo + Estilos.numero(d.getValue()) + sufijo, inicio + disponible + 8,
                    y + (alto + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2);
            y += paso;
            i++;
        }
        g2.dispose();
    }
}
