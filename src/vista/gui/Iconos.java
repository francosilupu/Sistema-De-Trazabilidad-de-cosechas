package vista.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

/** Íconos sencillos dibujados con formas de Java2D, para el menú lateral. */
final class Iconos {

    private Iconos() {
    }

    /**
     * @param tipo  inicio, productores, lotes, despachos, trazabilidad o reportes
     * @param color color del ícono
     * @return ícono de 22 x 22 píxeles
     */
    static Icon de(String tipo, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                switch (tipo) {
                    case "inicio" -> {
                        g2.drawPolyline(new int[]{2, 11, 20}, new int[]{11, 3, 11}, 3);
                        g2.drawRect(5, 11, 12, 8);
                    }
                    case "productores" -> {
                        g2.draw(new Ellipse2D.Double(7, 2, 8, 8));
                        g2.drawArc(3, 12, 16, 14, 0, 180);
                    }
                    case "lotes" -> {
                        g2.draw(new RoundRectangle2D.Double(2, 4, 18, 15, 4, 4));
                        g2.drawLine(2, 10, 20, 10);
                        g2.drawLine(9, 10, 9, 14);
                    }
                    case "despachos" -> {
                        g2.drawRect(1, 5, 12, 10);
                        g2.drawPolyline(new int[]{13, 18, 21, 21, 13}, new int[]{8, 8, 11, 15, 15}, 5);
                        g2.fill(new Ellipse2D.Double(4, 15, 4.5, 4.5));
                        g2.fill(new Ellipse2D.Double(15, 15, 4.5, 4.5));
                    }
                    case "trazabilidad" -> {
                        g2.draw(new Ellipse2D.Double(2, 2, 13, 13));
                        g2.drawLine(13, 13, 20, 20);
                    }
                    default -> {
                        g2.fillRect(3, 11, 4, 9);
                        g2.fillRect(9, 5, 4, 15);
                        g2.fillRect(15, 8, 4, 12);
                    }
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 22;
            }

            @Override
            public int getIconHeight() {
                return 22;
            }
        };
    }
}
