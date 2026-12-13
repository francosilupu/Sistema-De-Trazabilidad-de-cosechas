package vista.gui;

import app.Contexto;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import modelo.Despacho;
import modelo.EstadoLote;
import modelo.Lote;

/** Panel para registrar despachos con los lotes recibidos y consultar el historial (opción 7 del menú). */
final class PanelDespachos extends PanelBase {

    private final JTextField txtDestino = Estilos.campo(12);
    private final JSpinner spFecha = new JSpinner(new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH));
    private final DefaultTableModel modeloDisp = Estilos.modelo("Código", "Producto", "Detalle", "Productor", "Neto (kg)", "Valor (S/)");
    private final JTable tablaDisp = Estilos.tabla(modeloDisp, 4, 5);
    private final JLabel lblResumen = new JLabel("<html><b>Resumen</b><br>Seleccione uno o más lotes en la tabla</html>");
    private final DefaultTableModel modeloHist = Estilos.modelo("N°", "Fecha", "Destino", "Lotes", "Neto (kg)", "Valor (S/)");
    private final JTable tablaHist = Estilos.tabla(modeloHist, 3, 4, 5);
    private final DefaultTableModel modeloDet = Estilos.modelo("Código", "Producto", "Detalle", "Neto (kg)", "Valor (S/)");
    private List<Lote> disponibles = new ArrayList<>();
    private List<Despacho> historial = new ArrayList<>();

    PanelDespachos(Contexto ctx, Notificador nota) {
        super(ctx, nota);
        spFecha.setEditor(new JSpinner.DateEditor(spFecha, "yyyy-MM-dd"));
        Estilos.fecha(spFecha);
        int[] anchosHist = {55, 105, 190, 60, 105, 110};
        for (int i = 0; i < anchosHist.length; i++) {
            tablaHist.getColumnModel().getColumn(i).setPreferredWidth(anchosHist[i]);
        }
        tablaDisp.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        tablaDisp.getSelectionModel().addListSelectionListener(e -> actualizarResumen());
        tablaHist.getSelectionModel().addListSelectionListener(e -> mostrarDetalle());
        lblResumen.setFont(Estilos.fuente(Font.PLAIN, 13));
        lblResumen.setForeground(Estilos.TEXTO);

        // ---- nuevo despacho: formulario a la izquierda y lotes disponibles a la derecha
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new javax.swing.BoxLayout(form, javax.swing.BoxLayout.Y_AXIS));
        form.add(Estilos.campoForm("Destino", txtDestino));
        form.add(javax.swing.Box.createVerticalStrut(12));
        form.add(Estilos.campoForm("Fecha del despacho", spFecha));
        form.add(javax.swing.Box.createVerticalStrut(16));
        JPanel resumen = new JPanel(new BorderLayout());
        resumen.setBackground(Estilos.ROJO_SUAVE);
        resumen.setBorder(new EmptyBorder(12, 14, 12, 14));
        resumen.add(lblResumen, BorderLayout.CENTER);
        resumen.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(resumen);
        form.add(javax.swing.Box.createVerticalStrut(16));
        JButton registrar = Estilos.boton("Registrar despacho", true);
        JButton quitar = Estilos.boton("Quitar selección", false);
        registrar.addActionListener(e -> registrar());
        quitar.addActionListener(e -> tablaDisp.clearSelection());
        registrar.setAlignmentX(Component.LEFT_ALIGNMENT);
        quitar.setAlignmentX(Component.LEFT_ALIGNMENT);
        registrar.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 42));
        quitar.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 42));
        form.add(registrar);
        form.add(javax.swing.Box.createVerticalStrut(8));
        form.add(quitar);
        JPanel formEnv = new JPanel(new BorderLayout());
        formEnv.setOpaque(false);
        formEnv.add(form, BorderLayout.NORTH);
        formEnv.setPreferredSize(new java.awt.Dimension(300, 10));

        JPanel nuevo = new JPanel(new BorderLayout(18, 0));
        nuevo.setOpaque(false);
        nuevo.add(formEnv, BorderLayout.WEST);
        nuevo.add(conTitulo("Lotes RECIBIDOS disponibles (Ctrl o Mayús para elegir varios)", Estilos.desplazable(tablaDisp)), BorderLayout.CENTER);

        // ---- historial: despachos a la izquierda y sus lotes a la derecha
        JPanel hist = new JPanel(new GridLayout(1, 2, 18, 0));
        hist.setOpaque(false);
        hist.add(conTitulo("Despachos registrados (elija uno para ver sus lotes)", Estilos.desplazable(tablaHist)));
        hist.add(conTitulo("Lotes del despacho seleccionado", Estilos.desplazable(Estilos.tabla(modeloDet, 3, 4))));

        JPanel centro = new JPanel(new java.awt.GridBagLayout());
        centro.setOpaque(false);
        java.awt.GridBagConstraints g1 = new java.awt.GridBagConstraints();
        g1.gridx = 0;
        g1.weightx = 1;
        g1.weighty = 0.56;
        g1.fill = java.awt.GridBagConstraints.BOTH;
        g1.insets = new java.awt.Insets(0, 0, 8, 0);
        centro.add(Estilos.tarjeta("Nuevo despacho", nuevo), g1);
        java.awt.GridBagConstraints g2 = new java.awt.GridBagConstraints();
        g2.gridx = 0;
        g2.gridy = 1;
        g2.weightx = 1;
        g2.weighty = 0.44;
        g2.fill = java.awt.GridBagConstraints.BOTH;
        g2.insets = new java.awt.Insets(8, 0, 0, 0);
        centro.add(Estilos.tarjeta("Historial de despachos", hist), g2);
        add(centro, BorderLayout.CENTER);
        actualizar();
    }

    private static JPanel conTitulo(String titulo, Component contenido) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        JLabel l = new JLabel(titulo);
        l.setFont(Estilos.fuente(Font.BOLD, 12));
        l.setForeground(Estilos.TEXTO_SUAVE);
        p.add(l, BorderLayout.NORTH);
        p.add(contenido, BorderLayout.CENTER);
        return p;
    }

    private void registrar() {
        ejecutar(() -> {
            List<String> codigos = new ArrayList<>();
            for (int fila : tablaDisp.getSelectedRows()) {
                codigos.add(disponibles.get(fila).getCodigo());
            }
            LocalDate fecha = ((Date) spFecha.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            Despacho d = ctx.despachoServicio.registrar(fecha, txtDestino.getText(), codigos);
            txtDestino.setText("");
            nota.exito(String.format(java.util.Locale.US, "Despacho #%d registrado: %d lote(s), %s kg netos, %s",
                    d.getId(), d.getLotes().size(), Estilos.numero(d.pesoNetoTotal()), Estilos.soles(d.valorTotal())));
            nota.datosCambiaron();
        });
    }

    private void actualizarResumen() {
        int[] filas = tablaDisp.getSelectedRows();
        if (filas.length == 0) {
            lblResumen.setText("<html><b>Resumen</b><br>Seleccione uno o más lotes en la tabla</html>");
            return;
        }
        double neto = 0;
        double valor = 0;
        for (int f : filas) {
            neto += disponibles.get(f).pesoNeto();
            valor += disponibles.get(f).valorEstimado();
        }
        lblResumen.setText("<html><b>" + filas.length + " lote(s) seleccionado(s)</b><br>" + Estilos.numero(neto) + " kg netos<br>" + Estilos.soles(valor) + "</html>");
    }

    private void mostrarDetalle() {
        modeloDet.setRowCount(0);
        int fila = tablaHist.getSelectedRow();
        if (fila < 0 || fila >= historial.size()) {
            return;
        }
        for (Lote l : historial.get(fila).getLotes()) {
            modeloDet.addRow(new Object[]{l.getCodigo(), l.getProducto(), l.getDetalle(),
                Estilos.numero(l.pesoNeto()), Estilos.numero(l.valorEstimado())});
        }
    }

    @Override
    void actualizar() {
        ejecutar(() -> {
            disponibles = ctx.loteServicio.listarPorFecha().stream()
                    .filter(l -> l.getEstado() == EstadoLote.RECIBIDO).toList();
            modeloDisp.setRowCount(0);
            for (Lote l : disponibles) {
                modeloDisp.addRow(new Object[]{l.getCodigo(), l.getProducto(), l.getDetalle(), l.getProductor().getNombre(),
                    Estilos.numero(l.pesoNeto()), Estilos.numero(l.valorEstimado())});
            }
            historial = ctx.despachoServicio.listar();
            modeloHist.setRowCount(0);
            for (Despacho d : historial) {
                modeloHist.addRow(new Object[]{"#" + d.getId(), d.getFecha(), d.getDestino(), d.getLotes().size(),
                    Estilos.numero(d.pesoNetoTotal()), Estilos.numero(d.valorTotal())});
            }
            actualizarResumen();
            mostrarDetalle();
        });
    }
}
