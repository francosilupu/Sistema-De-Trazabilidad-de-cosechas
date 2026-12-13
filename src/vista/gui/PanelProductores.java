package vista.gui;

import app.Contexto;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.Map;
import java.util.stream.Collectors;
import javax.swing.BoxLayout;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import modelo.Lote;
import modelo.Productor;

/** Panel para registrar productores y ver los ya registrados (opciones 1 y 2 del menú). */
final class PanelProductores extends PanelBase {

    private final JTextField txtDni = Estilos.campo(10);
    private final JTextField txtNombre = Estilos.campo(10);
    private final JTextField txtDistrito = Estilos.campo(10);
    private final DefaultTableModel modelo = Estilos.modelo("DNI", "Nombre", "Distrito", "Lotes");

    PanelProductores(Contexto ctx, Notificador nota) {
        super(ctx, nota);
        Estilos.limitar(txtDni, 8, true, false);
        Estilos.limitar(txtNombre, 60, false, false);
        Estilos.limitar(txtDistrito, 40, false, false);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(Estilos.campoForm("DNI (8 dígitos)", txtDni));
        form.add(Box.createVerticalStrut(14));
        form.add(Estilos.campoForm("Nombre completo", txtNombre));
        form.add(Box.createVerticalStrut(14));
        form.add(Estilos.campoForm("Distrito", txtDistrito));
        form.add(Box.createVerticalStrut(22));
        JButton registrar = Estilos.boton("Registrar productor", true);
        JButton limpiar = Estilos.boton("Limpiar", false);
        registrar.addActionListener(e -> registrar());
        limpiar.addActionListener(e -> limpiar());
        txtDistrito.addActionListener(e -> registrar());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        botones.setOpaque(false);
        botones.add(registrar);
        botones.add(Box.createHorizontalStrut(10));
        botones.add(limpiar);
        botones.setAlignmentX(0f);
        form.add(botones);

        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.setOpaque(false);
        envoltorio.add(form, BorderLayout.NORTH);
        JPanel izquierda = Estilos.tarjeta("Nuevo productor", envoltorio);
        izquierda.setPreferredSize(new Dimension(350, 10));

        JPanel derecha = Estilos.tarjeta("Productores registrados", Estilos.desplazable(Estilos.tabla(modelo, 3)));

        JPanel centro = new JPanel(new BorderLayout(18, 0));
        centro.setOpaque(false);
        centro.add(izquierda, BorderLayout.WEST);
        centro.add(derecha, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);
        actualizar();
    }

    private void registrar() {
        ejecutar(() -> {
            Productor p = ctx.productorServicio.registrar(txtDni.getText(), txtNombre.getText(), txtDistrito.getText());
            limpiar();
            nota.exito("Productor registrado: " + p.getNombre() + " - " + p.getDistrito());
            nota.datosCambiaron();
        });
    }

    private void limpiar() {
        txtDni.setText("");
        txtNombre.setText("");
        txtDistrito.setText("");
        txtDni.requestFocusInWindow();
    }

    @Override
    void actualizar() {
        ejecutar(() -> {
            Map<String, Long> cuenta = ctx.loteServicio.listarPorFecha().stream()
                    .collect(Collectors.groupingBy((Lote l) -> l.getProductor().getDni(), Collectors.counting()));
            modelo.setRowCount(0);
            for (Productor p : ctx.productorServicio.listarPorNombre()) {
                modelo.addRow(new Object[]{p.getDni(), p.getNombre(), p.getDistrito(), cuenta.getOrDefault(p.getDni(), 0L)});
            }
        });
    }
}
