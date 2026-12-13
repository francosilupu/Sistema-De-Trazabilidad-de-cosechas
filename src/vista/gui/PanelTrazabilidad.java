package vista.gui;

import app.Contexto;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import modelo.Despacho;
import modelo.Lote;
import modelo.Productor;
import modelo.Trazabilidad;

/** Panel para consultar la trazabilidad de un lote: productor, cosecha, estado y despacho (opción 8 del menú). */
final class PanelTrazabilidad extends PanelBase {

    private final JTextField txtCodigo = Estilos.campo(16);
    private final JPanel resultado = new JPanel(new BorderLayout());

    PanelTrazabilidad(Contexto ctx, Notificador nota) {
        super(ctx, nota);
        Estilos.limitar(txtCodigo, 10, false, true);
        JButton consultar = Estilos.boton("Consultar trazabilidad", true);
        consultar.addActionListener(e -> consultar());
        txtCodigo.addActionListener(e -> consultar());

        JPanel barra = new JPanel(new BorderLayout(12, 0));
        barra.setOpaque(false);
        JPanel campo = Estilos.campoForm("Código del lote (por ejemplo MG001)", txtCodigo);
        barra.add(campo, BorderLayout.CENTER);
        JPanel bot = new JPanel(new BorderLayout());
        bot.setOpaque(false);
        bot.add(consultar, BorderLayout.SOUTH);
        barra.add(bot, BorderLayout.EAST);

        resultado.setOpaque(false);
        mostrarVacio();
        JPanel cuerpo = new JPanel(new BorderLayout(0, 16));
        cuerpo.setOpaque(false);
        cuerpo.add(Estilos.tarjeta("Buscar un lote", barra), BorderLayout.NORTH);
        cuerpo.add(resultado, BorderLayout.CENTER);
        add(cuerpo, BorderLayout.CENTER);
    }

    private void mostrarVacio() {
        JLabel l = new JLabel("<html><div style='text-align:center'>Escriba el código de un lote para ver quién lo entregó,<br>"
                + "cuándo se cosechó y si ya salió en un despacho.</div></html>", JLabel.CENTER);
        l.setFont(Estilos.fuente(Font.PLAIN, 14));
        l.setForeground(Estilos.TEXTO_SUAVE);
        resultado.removeAll();
        resultado.add(Estilos.tarjeta(null, l), BorderLayout.CENTER);
        resultado.revalidate();
        resultado.repaint();
    }

    private void consultar() {
        if (!ejecutar(() -> {
            Trazabilidad t = ctx.trazabilidadServicio.consultar(txtCodigo.getText());
            mostrar(t);
            nota.exito("Trazabilidad del lote " + t.lote().getCodigo() + " consultada.");
        })) {
            mostrarVacio();
        }
    }

    private void mostrar(Trazabilidad t) {
        Lote l = t.lote();
        Productor p = l.getProductor();

        JPanel cab = new JPanel(new BorderLayout());
        cab.setOpaque(false);
        JLabel titulo = new JLabel("Lote " + l.getCodigo() + " · " + l.getProducto() + " (" + l.getDetalle() + ")");
        titulo.setFont(Estilos.fuente(Font.BOLD, 20));
        cab.add(titulo, BorderLayout.WEST);
        cab.add(Estilos.chip(l.getEstado().name(), t.fueDespachado() ? Estilos.VERDE : Estilos.NARANJA), BorderLayout.EAST);

        JPanel info = new JPanel(new GridLayout(2, 3, 18, 14));
        info.setOpaque(false);
        info.add(dato("PRODUCTOR", p.getNombre()));
        info.add(dato("DNI", p.getDni()));
        info.add(dato("DISTRITO", p.getDistrito()));
        info.add(dato("FECHA DE COSECHA", l.getFechaCosecha().toString()));
        info.add(dato("PESO BRUTO", Estilos.numero(l.getPesoKg()) + " kg"));
        info.add(dato("TIPO", l.isOrganico() ? "Orgánico" : "No orgánico"));

        LineaTiempo linea = new LineaTiempo();
        Despacho d = t.despacho();
        linea.setPasos(List.of(
                new LineaTiempo.Paso("Cosecha", l.getFechaCosecha() + " · entregado por " + p.getNombre(), true),
                new LineaTiempo.Paso("Recibido en el centro de acopio", Estilos.numero(l.pesoNeto()) + " kg netos tras la merma", true),
                new LineaTiempo.Paso(t.fueDespachado() ? "Despachado" : "Pendiente de despacho",
                        t.fueDespachado() ? "Despacho #" + d.getId() + " · " + d.getFecha() + " · " + d.getDestino()
                                : "Aún no ha salido del centro de acopio", t.fueDespachado())));

        JPanel cuerpo = new JPanel(new BorderLayout(0, 18));
        cuerpo.setOpaque(false);
        cuerpo.add(cab, BorderLayout.NORTH);
        JPanel medio = new JPanel(new BorderLayout(0, 18));
        medio.setOpaque(false);
        medio.add(info, BorderLayout.NORTH);
        JPanel rec = new JPanel(new BorderLayout(0, 10));
        rec.setOpaque(false);
        JLabel lr = new JLabel("RECORRIDO DEL LOTE");
        lr.setFont(Estilos.fuente(Font.BOLD, 12));
        lr.setForeground(Estilos.TEXTO_SUAVE);
        rec.add(lr, BorderLayout.NORTH);
        rec.add(linea, BorderLayout.CENTER);
        medio.add(rec, BorderLayout.CENTER);
        cuerpo.add(medio, BorderLayout.CENTER);

        resultado.removeAll();
        resultado.add(Estilos.tarjeta(null, cuerpo), BorderLayout.CENTER);
        resultado.revalidate();
        resultado.repaint();
    }

    private static JPanel dato(String etiqueta, String valor) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 0, 0));
        JLabel e = new JLabel(etiqueta);
        e.setFont(Estilos.fuente(Font.BOLD, 11));
        e.setForeground(Estilos.TEXTO_SUAVE);
        JLabel v = new JLabel(valor);
        v.setFont(Estilos.fuente(Font.BOLD, 15));
        v.setForeground(Estilos.NEGRO);
        p.add(e, BorderLayout.NORTH);
        p.add(v, BorderLayout.CENTER);
        return p;
    }

    @Override
    void actualizar() {
        // La consulta se hace solo cuando el usuario la pide; si los datos cambian se vuelve a mostrar el estado vacío.
        if (!txtCodigo.getText().isBlank()) {
            consultar();
        }
    }
}
