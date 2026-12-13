package vista.gui;

import app.Contexto;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BoxLayout;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/**
 * Contenido de la ventana principal: menú lateral, cabecera, secciones y barra de estado.
 * Cada sección es un panel que usa los mismos servicios que el menú de consola. Está separado
 * de la ventana para poder dibujarlo y probarlo sin necesidad de una pantalla.
 */
class PanelPrincipal extends JPanel implements Notificador {

    /** Botón del menú lateral con ícono y marca de sección activa. */
    private static final class ItemMenu extends JButton {
        private final String tipo;
        private boolean activo;
        private boolean sobre;

        ItemMenu(String texto, String tipo) {
            super(texto);
            this.tipo = tipo;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setHorizontalAlignment(SwingConstants.LEFT);
            setIconTextGap(14);
            setFont(Estilos.fuente(Font.PLAIN, 14));
            setBorder(new EmptyBorder(0, 26, 0, 10));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setPreferredSize(new Dimension(240, 46));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    sobre = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    sobre = false;
                    repaint();
                }
            });
            marcar(false);
        }

        void marcar(boolean activo) {
            this.activo = activo;
            Color c = activo ? Color.WHITE : new Color(0xBD, 0xB8, 0xB2);
            setForeground(c);
            setFont(Estilos.fuente(activo ? Font.BOLD : Font.PLAIN, 14));
            setIcon(Iconos.de(tipo, activo ? Color.WHITE : new Color(0xBD, 0xB8, 0xB2)));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (activo || sobre) {
                g2.setColor(activo ? new Color(0x2E, 0x2E, 0x2E) : new Color(0x26, 0x26, 0x26));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
            if (activo) {
                g2.setColor(Estilos.ROJO);
                g2.fillRect(0, 0, 5, getHeight());
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private final Contexto ctx;
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel centro = new JPanel(tarjetas);
    private final Map<String, PanelBase> paneles = new LinkedHashMap<>();
    private final Map<String, ItemMenu> items = new LinkedHashMap<>();
    private final JLabel lblTitulo = new JLabel();
    private final JLabel lblSubtitulo = new JLabel();
    private final JLabel lblEstado = new JLabel(" ");
    private final Timer temporizador = new Timer(6000, e -> mostrarEstado(" ", Estilos.TEXTO_SUAVE));

    /**
     * @param ctx servicios de la aplicación, conectados a MySQL o a memoria
     */
    PanelPrincipal(Contexto ctx) {
        super(new BorderLayout());
        this.ctx = ctx;
        temporizador.setRepeats(false);

        agregarPanel("inicio", "Inicio", "Resumen general de la cooperativa", "inicio", new PanelInicio(ctx, this));
        agregarPanel("productores", "Productores", "Registro y consulta de socios productores", "productores", new PanelProductores(ctx, this));
        agregarPanel("lotes", "Lotes", "Registro, búsqueda y valor estimado de los lotes de cosecha", "lotes", new PanelLotes(ctx, this));
        agregarPanel("despachos", "Despachos", "Salida de lotes del centro de acopio", "despachos", new PanelDespachos(ctx, this));
        agregarPanel("trazabilidad", "Trazabilidad", "Recorrido de un lote, desde la cosecha hasta el despacho", "trazabilidad", new PanelTrazabilidad(ctx, this));
        agregarPanel("reportes", "Reportes", "Indicadores de peso y valor", "reportes", new PanelReportes(ctx, this));

        add(construirMenu(), BorderLayout.WEST);
        JPanel derecha = new JPanel(new BorderLayout());
        derecha.setBackground(Estilos.FONDO);
        derecha.add(construirCabecera(), BorderLayout.NORTH);
        centro.setOpaque(false);
        derecha.add(centro, BorderLayout.CENTER);
        derecha.add(construirBarraEstado(), BorderLayout.SOUTH);
        add(derecha, BorderLayout.CENTER);
        mostrar("inicio");
    }

    private final Map<String, String[]> textos = new LinkedHashMap<>();

    private void agregarPanel(String clave, String titulo, String subtitulo, String icono, PanelBase panel) {
        textos.put(clave, new String[]{titulo, subtitulo});
        paneles.put(clave, panel);
        centro.add(panel, clave);
        ItemMenu item = new ItemMenu(titulo, icono);
        item.addActionListener(e -> mostrar(clave));
        items.put(clave, item);
    }

    private JPanel construirMenu() {
        JPanel menu = new JPanel();
        menu.setBackground(Estilos.NEGRO);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setPreferredSize(new Dimension(240, 10));

        JPanel marca = new JPanel(new BorderLayout(12, 0));
        marca.setOpaque(false);
        marca.setBorder(new EmptyBorder(26, 24, 26, 16));
        marca.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        marca.setAlignmentX(0f);
        JLabel logo = new JLabel("C", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Estilos.ROJO);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        logo.setForeground(Color.WHITE);
        logo.setFont(Estilos.fuente(Font.BOLD, 22));
        logo.setPreferredSize(new Dimension(42, 42));
        JPanel nombre = new JPanel();
        nombre.setOpaque(false);
        nombre.setLayout(new BoxLayout(nombre, BoxLayout.Y_AXIS));
        JLabel n1 = new JLabel("Cooperativa Agraria");
        n1.setForeground(Color.WHITE);
        n1.setFont(Estilos.fuente(Font.BOLD, 14));
        JLabel n2 = new JLabel("Trazabilidad de cosechas");
        n2.setForeground(new Color(0x9A, 0x95, 0x8F));
        n2.setFont(Estilos.fuente(Font.PLAIN, 11));
        nombre.add(n1);
        nombre.add(n2);
        marca.add(logo, BorderLayout.WEST);
        marca.add(nombre, BorderLayout.CENTER);
        menu.add(marca);

        JLabel seccion = new JLabel("MENÚ");
        seccion.setForeground(new Color(0x77, 0x72, 0x6C));
        seccion.setFont(Estilos.fuente(Font.BOLD, 11));
        seccion.setBorder(new EmptyBorder(8, 26, 8, 0));
        seccion.setAlignmentX(0f);
        menu.add(seccion);
        for (ItemMenu i : items.values()) {
            i.setAlignmentX(0f);
            menu.add(i);
        }
        menu.add(Box.createVerticalGlue());

        // Estado de la conexión con la base de datos
        JPanel estado = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ctx.enMemoria ? Estilos.NARANJA : new Color(0x4C, 0xAF, 0x50));
                g2.fillOval(24, getHeight() / 2 - 5, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        estado.setOpaque(false);
        estado.setBorder(new EmptyBorder(16, 46, 22, 10));
        estado.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        JPanel textos2 = new JPanel();
        textos2.setOpaque(false);
        textos2.setLayout(new BoxLayout(textos2, BoxLayout.Y_AXIS));
        JLabel e1 = new JLabel(ctx.enMemoria ? "Modo memoria" : "MySQL conectado");
        e1.setForeground(Color.WHITE);
        e1.setFont(Estilos.fuente(Font.BOLD, 12));
        JLabel e2 = new JLabel(ctx.enMemoria ? "Datos temporales" : "cooperativa_agraria");
        e2.setForeground(new Color(0x9A, 0x95, 0x8F));
        e2.setFont(Estilos.fuente(Font.PLAIN, 11));
        textos2.add(e1);
        textos2.add(e2);
        estado.add(textos2, BorderLayout.CENTER);
        estado.setAlignmentX(0f);
        menu.add(estado);
        return menu;
    }

    private JPanel construirCabecera() {
        JPanel cab = new JPanel(new BorderLayout());
        cab.setBackground(Estilos.BLANCO);
        cab.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, Estilos.BORDE), new EmptyBorder(16, 28, 16, 28)));
        JPanel izq = new JPanel();
        izq.setOpaque(false);
        izq.setLayout(new BoxLayout(izq, BoxLayout.Y_AXIS));
        lblTitulo.setFont(Estilos.fuente(Font.BOLD, 24));
        lblTitulo.setForeground(Estilos.NEGRO);
        lblSubtitulo.setFont(Estilos.fuente(Font.PLAIN, 13));
        lblSubtitulo.setForeground(Estilos.TEXTO_SUAVE);
        izq.add(lblTitulo);
        izq.add(Box.createVerticalStrut(2));
        izq.add(lblSubtitulo);
        cab.add(izq, BorderLayout.WEST);
        JLabel fecha = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM yyyy", Locale.forLanguageTag("es-PE"))));
        fecha.setFont(Estilos.fuente(Font.PLAIN, 13));
        fecha.setForeground(Estilos.TEXTO_SUAVE);
        cab.add(fecha, BorderLayout.EAST);
        return cab;
    }

    private JPanel construirBarraEstado() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Estilos.BLANCO);
        barra.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, Estilos.BORDE), new EmptyBorder(8, 28, 8, 28)));
        lblEstado.setFont(Estilos.fuente(Font.PLAIN, 12));
        lblEstado.setForeground(Estilos.TEXTO_SUAVE);
        barra.add(lblEstado, BorderLayout.CENTER);
        return barra;
    }

    void mostrar(String clave) {
        tarjetas.show(centro, clave);
        items.forEach((k, v) -> v.marcar(k.equals(clave)));
        String[] t = textos.get(clave);
        lblTitulo.setText(t[0]);
        lblSubtitulo.setText(t[1]);
        paneles.get(clave).actualizar();
    }

    private void mostrarEstado(String texto, Color color) {
        lblEstado.setText(texto);
        lblEstado.setForeground(color);
    }

    // ------------------------------------------------------------------ Notificador

    @Override
    public void exito(String mensaje) {
        mostrarEstado("●  " + mensaje, Estilos.VERDE);
        temporizador.restart();
    }

    @Override
    public void error(String mensaje) {
        mostrarEstado("●  " + mensaje, Estilos.ROJO);
        temporizador.restart();
        mostrarError(mensaje);
    }

    /**
     * Muestra el mensaje de error en un cuadro de diálogo.
     *
     * @param mensaje descripción del error
     */
    void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "No se pudo completar la operación", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void datosCambiaron() {
        List<PanelBase> todos = new ArrayList<>(paneles.values());
        todos.forEach(PanelBase::actualizar);
    }
}
