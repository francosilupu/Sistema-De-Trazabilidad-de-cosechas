package vista.gui;

import app.Contexto;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import modelo.Lote;
import modelo.Productor;

/** Panel de reportes con tabla y gráfico (opción 9 del menú). */
final class PanelReportes extends PanelBase {

    private static final int PRODUCTORES_EN_REPORTE = 5;

    private final JComboBox<String> cmbReporte = Estilos.combo(new JComboBox<>(new String[]{
        "Peso neto total por producto", "Productores con más peso entregado",
        "Valor estimado por distrito", "Lotes orgánicos sin despachar"}));
    private final JScrollPane scroll = new JScrollPane();
    private final GraficoBarras grafico = new GraficoBarras();
    private final JPanel tarjetaGrafico = Estilos.tarjeta("Gráfico", grafico);
    private final JPanel tarjetaTabla;

    PanelReportes(Contexto ctx, Notificador nota) {
        super(ctx, nota);
        scroll.setBorder(new javax.swing.border.LineBorder(Estilos.BORDE, 1));
        scroll.getViewport().setBackground(Estilos.BLANCO);
        tarjetaTabla = Estilos.tarjeta("Resultado", scroll);

        JButton generar = Estilos.boton("Generar reporte", true);
        generar.addActionListener(e -> actualizar());
        cmbReporte.addActionListener(e -> actualizar());
        JPanel barra = new JPanel(new BorderLayout(12, 0));
        barra.setOpaque(false);
        barra.add(Estilos.campoForm("Reporte", cmbReporte), BorderLayout.CENTER);
        JPanel bot = new JPanel(new BorderLayout());
        bot.setOpaque(false);
        bot.add(generar, BorderLayout.SOUTH);
        barra.add(bot, BorderLayout.EAST);

        JPanel centro = new JPanel(new BorderLayout(18, 0));
        centro.setOpaque(false);
        centro.add(tarjetaTabla, BorderLayout.CENTER);
        tarjetaGrafico.setPreferredSize(new Dimension(470, 10));
        centro.add(tarjetaGrafico, BorderLayout.EAST);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 16));
        cuerpo.setOpaque(false);
        cuerpo.add(Estilos.tarjeta(null, barra), BorderLayout.NORTH);
        cuerpo.add(centro, BorderLayout.CENTER);
        add(cuerpo, BorderLayout.CENTER);
        actualizar();
    }

    private void mostrarTabla(String[] columnas, List<Object[]> filas, int... derecha) {
        DefaultTableModel m = Estilos.modelo(columnas);
        filas.forEach(m::addRow);
        JTable t = Estilos.tabla(m, derecha);
        if (columnas[0].equals("N°")) {
            t.getColumnModel().getColumn(0).setMaxWidth(60);
        }
        scroll.setViewportView(t);
    }

    @Override
    void actualizar() {
        ejecutar(() -> {
            List<Object[]> filas = new ArrayList<>();
            switch (cmbReporte.getSelectedIndex()) {
                case 0 -> {
                    List<Map.Entry<String, Double>> r = ctx.reporteServicio.pesoNetoPorProducto();
                    r.forEach(e -> filas.add(new Object[]{e.getKey(), Estilos.numero(e.getValue())}));
                    mostrarTabla(new String[]{"Producto", "Peso neto (kg)"}, filas, 1);
                    grafico.setDatos(r, "", " kg");
                    tarjetaGrafico.setVisible(true);
                }
                case 1 -> {
                    List<Map.Entry<Productor, Double>> r = ctx.reporteServicio.productoresConMasPeso(PRODUCTORES_EN_REPORTE);
                    int puesto = 1;
                    List<Map.Entry<String, Double>> datos = new ArrayList<>();
                    for (Map.Entry<Productor, Double> e : r) {
                        filas.add(new Object[]{puesto++, e.getKey().getNombre(), e.getKey().getDistrito(), Estilos.numero(e.getValue())});
                        datos.add(Map.entry(e.getKey().getNombre(), e.getValue()));
                    }
                    mostrarTabla(new String[]{"N°", "Productor", "Distrito", "Peso entregado (kg)"}, filas, 3);
                    grafico.setDatos(datos, "", " kg");
                    tarjetaGrafico.setVisible(true);
                }
                case 2 -> {
                    List<Map.Entry<String, Double>> r = ctx.reporteServicio.valorEstimadoPorDistrito();
                    r.forEach(e -> filas.add(new Object[]{e.getKey(), Estilos.soles(e.getValue())}));
                    mostrarTabla(new String[]{"Distrito", "Valor estimado"}, filas, 1);
                    grafico.setDatos(r, "S/ ", "");
                    tarjetaGrafico.setVisible(true);
                }
                default -> {
                    for (Lote l : ctx.reporteServicio.organicosSinDespachar()) {
                        filas.add(new Object[]{l.getCodigo(), l.getProducto(), l.getDetalle(), l.getProductor().getNombre(),
                            l.getFechaCosecha(), Estilos.numero(l.getPesoKg()), l.getEstado().name()});
                    }
                    mostrarTabla(new String[]{"Código", "Producto", "Detalle", "Productor", "Cosecha", "Peso (kg)", "Estado"}, filas, 5);
                    tarjetaGrafico.setVisible(false);
                }
            }
            tarjetaTabla.revalidate();
            revalidate();
            repaint();
        });
    }
}
