package vista.gui;

import app.Contexto;
import excepciones.DatoInvalidoException;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import modelo.CalibreLimon;
import modelo.Lote;
import modelo.Productor;
import modelo.VariedadMango;

/** Panel para registrar, listar y buscar lotes, y ver su valor estimado (opciones 3 a 6 del menú). */
final class PanelLotes extends PanelBase {

    private final JComboBox<String> cmbProducto = Estilos.combo(new JComboBox<>(new String[]{"Mango", "Limón", "Banano"}));
    private final JComboBox<Productor> cmbProductor = Estilos.combo(new JComboBox<>());
    private final JTextField txtCodigo = Estilos.campo(8);
    private final JSpinner spFecha = new JSpinner(new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH));
    private final JTextField txtPeso = Estilos.campo(8);
    private final JComboBox<Object> cmbDetalle = Estilos.combo(new JComboBox<>());
    private final JLabel lblDetalle = new JLabel("Variedad");
    private final JCheckBox chkOrganico = new JCheckBox("Lote orgánico (+15 %)");
    private final JTextField txtBuscar = Estilos.campo(16);
    private final DefaultTableModel modelo = Estilos.modelo("Código", "Producto", "Detalle", "Productor", "Cosecha",
            "Peso (kg)", "Orgánico", "Estado");
    private final JTable tabla = Estilos.tabla(modelo, 5);
    private final JButton btnValor = Estilos.boton("Ver valor estimado", true);
    private List<Lote> mostrados = new ArrayList<>();

    PanelLotes(Contexto ctx, Notificador nota) {
        super(ctx, nota);
        Estilos.limitar(txtCodigo, 10, false, true);
        spFecha.setEditor(new JSpinner.DateEditor(spFecha, "yyyy-MM-dd"));
        Estilos.fecha(spFecha);
        chkOrganico.setOpaque(false);
        chkOrganico.setFont(Estilos.fuente(java.awt.Font.PLAIN, 13));
        lblDetalle.setFont(Estilos.fuente(java.awt.Font.BOLD, 12));
        cmbProductor.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof Productor p) {
                    setText(p.getDni() + " - " + p.getNombre());
                } else {
                    setText("(registre un productor primero)");
                }
                setBorder(new EmptyBorder(7, 8, 7, 8));
                return this;
            }
        });
        cmbDetalle.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof VariedadMango m) {
                    setText(m.getNombre());
                } else if (v instanceof CalibreLimon c) {
                    setText(c.getNombre());
                } else if (v instanceof Integer g) {
                    setText("Grado " + g + (g > 4 ? " (precio -30 %)" : ""));
                }
                setBorder(new EmptyBorder(7, 8, 7, 8));
                return this;
            }
        });
        cmbProducto.addActionListener(e -> cargarDetalle());
        cargarDetalle();

        // ---- formulario
        JPanel campos = new JPanel(new GridLayout(2, 4, 14, 12));
        campos.setOpaque(false);
        campos.add(Estilos.campoForm("Producto", cmbProducto));
        campos.add(Estilos.campoForm("Productor", cmbProductor));
        campos.add(Estilos.campoForm("Código del lote", txtCodigo));
        campos.add(Estilos.campoForm("Fecha de cosecha", spFecha));
        campos.add(Estilos.campoForm("Peso bruto (kg)", txtPeso));
        JPanel det = Estilos.campoForm("Detalle", cmbDetalle);
        det.remove(0);
        det.add(lblDetalle, 0);
        lblDetalle.setForeground(Estilos.TEXTO_SUAVE);
        lblDetalle.setBorder(new EmptyBorder(0, 0, 5, 0));
        lblDetalle.setAlignmentX(Component.LEFT_ALIGNMENT);
        campos.add(det);
        JPanel org = new JPanel(new BorderLayout());
        org.setOpaque(false);
        org.add(chkOrganico, BorderLayout.SOUTH);
        org.setBorder(new EmptyBorder(0, 0, 8, 0));
        campos.add(org);
        JButton registrar = Estilos.boton("Registrar lote", true);
        JButton limpiar = Estilos.boton("Limpiar", false);
        registrar.addActionListener(e -> registrar());
        limpiar.addActionListener(e -> limpiar());
        txtPeso.addActionListener(e -> registrar());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botones.setOpaque(false);
        botones.add(registrar);
        botones.add(limpiar);
        JPanel celdaBotones = new JPanel(new BorderLayout());
        celdaBotones.setOpaque(false);
        celdaBotones.add(botones, BorderLayout.SOUTH);
        campos.add(celdaBotones);
        JPanel arriba = Estilos.tarjeta("Registrar lote de cosecha", campos);

        // ---- listado
        JButton buscar = Estilos.boton("Buscar", false);
        JButton todos = Estilos.boton("Ver todos", false);
        buscar.addActionListener(e -> actualizar());
        todos.addActionListener(e -> {
            txtBuscar.setText("");
            actualizar();
        });
        txtBuscar.addActionListener(e -> actualizar());
        btnValor.setEnabled(false);
        btnValor.addActionListener(e -> verValor());
        JPanel barra = new JPanel(new BorderLayout(10, 0));
        barra.setOpaque(false);
        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        izq.setOpaque(false);
        JLabel lb = new JLabel("Producto:");
        lb.setFont(Estilos.fuente(java.awt.Font.BOLD, 12));
        lb.setForeground(Estilos.TEXTO_SUAVE);
        izq.add(lb);
        izq.add(txtBuscar);
        izq.add(buscar);
        izq.add(todos);
        barra.add(izq, BorderLayout.WEST);
        barra.add(btnValor, BorderLayout.EAST);

        tabla.getSelectionModel().addListSelectionListener(e -> btnValor.setEnabled(tabla.getSelectedRow() >= 0));
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    verValor();
                }
            }
        });
        JPanel listado = new JPanel(new BorderLayout(0, 10));
        listado.setOpaque(false);
        listado.add(barra, BorderLayout.NORTH);
        listado.add(Estilos.desplazable(tabla), BorderLayout.CENTER);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 16));
        cuerpo.setOpaque(false);
        cuerpo.add(arriba, BorderLayout.NORTH);
        cuerpo.add(Estilos.tarjeta("Lotes registrados", listado), BorderLayout.CENTER);
        add(cuerpo, BorderLayout.CENTER);
        actualizar();
    }

    private void cargarDetalle() {
        DefaultComboBoxModel<Object> m = new DefaultComboBoxModel<>();
        switch ((String) cmbProducto.getSelectedItem()) {
            case "Mango" -> {
                lblDetalle.setText("Variedad");
                for (VariedadMango v : VariedadMango.values()) {
                    m.addElement(v);
                }
            }
            case "Limón" -> {
                lblDetalle.setText("Calibre");
                for (CalibreLimon c : CalibreLimon.values()) {
                    m.addElement(c);
                }
            }
            default -> {
                lblDetalle.setText("Grado de maduración (1 a 7)");
                for (int g = 1; g <= 7; g++) {
                    m.addElement(g);
                }
            }
        }
        cmbDetalle.setModel(m);
    }

    private void registrar() {
        ejecutar(() -> {
            Productor productor = (Productor) cmbProductor.getSelectedItem();
            if (productor == null) {
                throw new DatoInvalidoException("Debe registrar y seleccionar un productor.");
            }
            double peso;
            try {
                peso = Double.parseDouble(txtPeso.getText().trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                throw new DatoInvalidoException("El peso debe ser un número (por ejemplo 1850).");
            }
            LocalDate fecha = ((Date) spFecha.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            String codigo = txtCodigo.getText();
            boolean organico = chkOrganico.isSelected();
            Object detalle = cmbDetalle.getSelectedItem();
            Lote lote;
            switch ((String) cmbProducto.getSelectedItem()) {
                case "Mango" -> lote = ctx.loteServicio.registrarMango(codigo, productor.getDni(), fecha, peso, organico, (VariedadMango) detalle);
                case "Limón" -> lote = ctx.loteServicio.registrarLimon(codigo, productor.getDni(), fecha, peso, organico, (CalibreLimon) detalle);
                default -> lote = ctx.loteServicio.registrarBanano(codigo, productor.getDni(), fecha, peso, organico, (Integer) detalle);
            }
            txtCodigo.setText("");
            txtPeso.setText("");
            nota.exito("Lote registrado: " + lote.getCodigo() + " - " + lote.getProducto() + " (" + lote.getDetalle() + ")");
            nota.datosCambiaron();
        });
    }

    private void limpiar() {
        txtCodigo.setText("");
        txtPeso.setText("");
        chkOrganico.setSelected(false);
        spFecha.setValue(new Date());
    }

    private void verValor() {
        int fila = tabla.getSelectedRow();
        if (fila >= 0 && fila < mostrados.size()) {
            DialogoValor.mostrar(this, mostrados.get(fila));
        }
    }

    @Override
    void actualizar() {
        ejecutar(() -> {
            // Productores del combo (se conserva el seleccionado)
            Productor actual = (Productor) cmbProductor.getSelectedItem();
            DefaultComboBoxModel<Productor> pm = new DefaultComboBoxModel<>();
            Productor seleccionar = null;
            for (Productor p : ctx.productorServicio.listarPorNombre()) {
                pm.addElement(p);
                if (actual != null && p.getDni().equals(actual.getDni())) {
                    seleccionar = p;
                }
            }
            cmbProductor.setModel(pm);
            if (seleccionar != null) {
                cmbProductor.setSelectedItem(seleccionar);
            }
            // Tabla de lotes (con el filtro de búsqueda si lo hay)
            String texto = txtBuscar.getText().trim();
            mostrados = texto.isEmpty() ? ctx.loteServicio.listarPorFecha() : ctx.loteServicio.buscarPorProducto(texto);
            modelo.setRowCount(0);
            for (Lote l : mostrados) {
                modelo.addRow(new Object[]{l.getCodigo(), l.getProducto(), l.getDetalle(), l.getProductor().getNombre(),
                    l.getFechaCosecha(), Estilos.numero(l.getPesoKg()), l.isOrganico() ? "Sí" : "No", l.getEstado().name()});
            }
        });
    }
}
