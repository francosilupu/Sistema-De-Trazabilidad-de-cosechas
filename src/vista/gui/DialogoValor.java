package vista.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import modelo.Lote;

/** Ventana que detalla cómo se calcula el valor estimado de un lote (opción 6 del menú de consola). */
final class DialogoValor {

    private DialogoValor() {
    }

    /**
     * Muestra el detalle del valor estimado de un lote.
     *
     * @param padre componente desde el que se abre (se usa para centrar la ventana)
     * @param lote  lote a detallar
     */
    static void mostrar(Component padre, Lote lote) {
        Window dueno = padre == null ? null : SwingUtilities.getWindowAncestor(padre);
        JDialog d = new JDialog(dueno, "Valor estimado", JDialog.ModalityType.APPLICATION_MODAL);
        JPanel raiz = contenido(lote, d::dispose);
        d.setContentPane(raiz);
        d.setPreferredSize(new Dimension(460, 440));
        d.pack();
        d.setLocationRelativeTo(dueno);
        d.setVisible(true);
    }

    /**
     * Arma el contenido de la ventana de valor estimado.
     *
     * @param lote     lote a detallar
     * @param alCerrar acción que se ejecuta al pulsar "Cerrar"
     * @return panel con la cabecera, el detalle del cálculo y el total
     */
    static JPanel contenido(Lote lote, Runnable alCerrar) {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Estilos.BLANCO);

        // Cabecera oscura con el lote y su productor
        JPanel cab = new JPanel(new GridBagLayout());
        cab.setBackground(Estilos.NEGRO);
        cab.setBorder(new EmptyBorder(18, 24, 18, 24));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        JLabel t = new JLabel("Lote " + lote.getCodigo() + " · " + lote.getProducto() + " (" + lote.getDetalle() + ")");
        t.setForeground(Color.WHITE);
        t.setFont(Estilos.fuente(Font.BOLD, 16));
        cab.add(t, c);
        JLabel s = new JLabel(lote.getProductor().getNombre() + " · DNI " + lote.getProductor().getDni()
                + " · " + lote.getProductor().getDistrito());
        s.setForeground(new Color(0xE8, 0xB4, 0xB4));
        s.setFont(Estilos.fuente(Font.PLAIN, 12));
        c.gridy = 1;
        c.insets = new Insets(4, 0, 0, 0);
        cab.add(s, c);
        raiz.add(cab, BorderLayout.NORTH);

        // Filas del cálculo
        JPanel filas = new JPanel(new GridBagLayout());
        filas.setOpaque(false);
        filas.setBorder(new EmptyBorder(14, 24, 6, 24));
        String[][] datos = {
            {"Peso bruto", Estilos.numero(lote.getPesoKg()) + " kg"},
            {"Merma estimada", String.format("%.0f %%  (%s kg)", lote.mermaEstimada() * 100, Estilos.numero(lote.mermaKg()))},
            {"Peso neto", Estilos.numero(lote.pesoNeto()) + " kg"},
            {"Precio por kg", Estilos.soles(lote.precioPorKg())},
            {"Bono orgánico", lote.isOrganico() ? String.format("Sí (+%.0f %%)", Lote.BONO_ORGANICO * 100) : "No"}};
        for (int i = 0; i < datos.length; i++) {
            GridBagConstraints g = new GridBagConstraints();
            g.gridy = i;
            g.insets = new Insets(9, 0, 9, 0);
            g.gridx = 0;
            g.weightx = 1;
            g.anchor = GridBagConstraints.WEST;
            JLabel l = new JLabel(datos[i][0]);
            l.setForeground(Estilos.TEXTO_SUAVE);
            l.setFont(Estilos.fuente(Font.PLAIN, 13));
            filas.add(l, g);
            g.gridx = 1;
            g.weightx = 0;
            g.anchor = GridBagConstraints.EAST;
            JLabel v = new JLabel(datos[i][1]);
            v.setForeground(Estilos.TEXTO);
            v.setFont(Estilos.fuente(Font.BOLD, 14));
            filas.add(v, g);
        }
        raiz.add(filas, BorderLayout.CENTER);

        // Total y botón
        JPanel pie = new JPanel(new BorderLayout(0, 12));
        pie.setBackground(Estilos.ROJO_SUAVE);
        pie.setBorder(new EmptyBorder(16, 24, 18, 24));
        JPanel total = new JPanel(new BorderLayout());
        total.setOpaque(false);
        JLabel et = new JLabel("VALOR ESTIMADO");
        et.setFont(Estilos.fuente(Font.BOLD, 12));
        et.setForeground(Estilos.ROJO_OSCURO);
        JLabel val = new JLabel(Estilos.soles(lote.valorEstimado()), SwingConstants.RIGHT);
        val.setFont(Estilos.fuente(Font.BOLD, 30));
        val.setForeground(Estilos.ROJO);
        total.add(et, BorderLayout.WEST);
        total.add(val, BorderLayout.EAST);
        pie.add(total, BorderLayout.CENTER);
        JButton cerrar = Estilos.boton("Cerrar", true);
        cerrar.addActionListener(e -> alCerrar.run());
        JPanel bot = new JPanel(new BorderLayout());
        bot.setOpaque(false);
        bot.add(cerrar, BorderLayout.EAST);
        pie.add(bot, BorderLayout.SOUTH);
        raiz.add(pie, BorderLayout.SOUTH);

        raiz.setPreferredSize(new Dimension(460, 440));
        return raiz;
    }
}
