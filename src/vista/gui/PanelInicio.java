package vista.gui;

import app.Contexto;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import modelo.EstadoLote;
import modelo.Lote;

/** Panel de inicio: indicadores generales, gráfico de peso por producto y lotes recientes. */
final class PanelInicio extends PanelBase {

    /** Tarjeta con un indicador numérico. */
    private static final class Indicador extends JPanel {
        private final JLabel valor = new JLabel("0");
        private final Color acento;

        Indicador(String titulo, Color acento) {
            super(new BorderLayout(0, 4));
            this.acento = acento;
            setBackground(Estilos.BLANCO);
            setBorder(new EmptyBorder(14, 20, 14, 14));
            JLabel t = new JLabel(titulo);
            t.setFont(Estilos.fuente(Font.BOLD, 12));
            t.setForeground(Estilos.TEXTO_SUAVE);
            valor.setFont(Estilos.fuente(Font.BOLD, 22));
            valor.setForeground(Estilos.NEGRO);
            add(t, BorderLayout.NORTH);
            add(valor, BorderLayout.CENTER);
            setPreferredSize(new Dimension(90, 82));
        }

        void setValor(String texto) {
            valor.setText(texto);
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Estilos.BLANCO);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.setColor(Estilos.BORDE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.setColor(acento);
            g2.fillRoundRect(0, 12, 5, getHeight() - 24, 5, 5);
            g2.dispose();
        }
    }

    private final Indicador kProductores = new Indicador("PRODUCTORES", Estilos.NEGRO);
    private final Indicador kLotes = new Indicador("LOTES", Estilos.ROJO);
    private final Indicador kRecibidos = new Indicador("RECIBIDOS", Estilos.NARANJA);
    private final Indicador kDespachados = new Indicador("DESPACHADOS", Estilos.VERDE);
    private final Indicador kPeso = new Indicador("PESO NETO (KG)", Estilos.TEXTO_SUAVE);
    private final Indicador kValor = new Indicador("VALOR ESTIMADO", Estilos.ROJO_OSCURO);
    private final GraficoBarras grafico = new GraficoBarras();
    private final DefaultTableModel recientes = Estilos.modelo("Código", "Producto", "Peso (kg)", "Estado");

    PanelInicio(Contexto ctx, Notificador nota) {
        super(ctx, nota);
        JPanel fila = new JPanel(new java.awt.GridBagLayout());
        fila.setOpaque(false);
        Indicador[] ks = {kProductores, kLotes, kRecibidos, kDespachados, kPeso, kValor};
        double[] pesos = {1, 1, 1, 1, 1.1, 2.0};
        for (int i = 0; i < ks.length; i++) {
            java.awt.GridBagConstraints g = new java.awt.GridBagConstraints();
            g.gridx = i;
            g.weightx = pesos[i];
            g.fill = java.awt.GridBagConstraints.BOTH;
            g.insets = new java.awt.Insets(0, i == 0 ? 0 : 7, 0, i == ks.length - 1 ? 0 : 7);
            fila.add(ks[i], g);
        }
        JPanel centro = new JPanel(new java.awt.GridBagLayout());
        centro.setOpaque(false);
        java.awt.GridBagConstraints g1 = new java.awt.GridBagConstraints();
        g1.weightx = 0.42;
        g1.weighty = 1;
        g1.fill = java.awt.GridBagConstraints.BOTH;
        g1.insets = new java.awt.Insets(0, 0, 0, 9);
        centro.add(Estilos.tarjeta("Peso neto por producto", grafico), g1);
        JTable tabla = Estilos.tabla(recientes, 2);
        int[] anchos = {90, 260, 100, 130};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        java.awt.GridBagConstraints g2 = new java.awt.GridBagConstraints();
        g2.gridx = 1;
        g2.weightx = 0.58;
        g2.weighty = 1;
        g2.fill = java.awt.GridBagConstraints.BOTH;
        g2.insets = new java.awt.Insets(0, 9, 0, 0);
        centro.add(Estilos.tarjeta("Lotes recientes", Estilos.desplazable(tabla)), g2);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 18));
        cuerpo.setOpaque(false);
        cuerpo.add(fila, BorderLayout.NORTH);
        cuerpo.add(centro, BorderLayout.CENTER);
        add(cuerpo, BorderLayout.CENTER);
        actualizar();
    }

    @Override
    void actualizar() {
        ejecutar(() -> {
            List<Lote> lotes = ctx.loteServicio.listarPorFecha();
            long despachados = lotes.stream().filter(l -> l.getEstado() == EstadoLote.DESPACHADO).count();
            kProductores.setValor(String.valueOf(ctx.productorServicio.listarPorNombre().size()));
            kLotes.setValor(String.valueOf(lotes.size()));
            kRecibidos.setValor(String.valueOf(lotes.size() - despachados));
            kDespachados.setValor(String.valueOf(despachados));
            kPeso.setValor(String.format(java.util.Locale.US, "%,.0f", lotes.stream().mapToDouble(Lote::pesoNeto).sum()));
            kValor.setValor(Estilos.soles(lotes.stream().mapToDouble(Lote::valorEstimado).sum()));

            List<Map.Entry<String, Double>> porProducto = ctx.reporteServicio.pesoNetoPorProducto();
            grafico.setDatos(porProducto, "", " kg");

            recientes.setRowCount(0);
            lotes.stream().sorted(Comparator.comparing(Lote::getFechaCosecha).reversed().thenComparing(Lote::getCodigo))
                    .limit(7)
                    .forEach(l -> recientes.addRow(new Object[]{l.getCodigo(), l.getProducto() + " · " + l.getDetalle(),
                        Estilos.numero(l.getPesoKg()), l.getEstado().name()}));
        });
    }
}
