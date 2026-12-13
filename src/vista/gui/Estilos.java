package vista.gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.BorderLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicSpinnerUI;
import javax.swing.JSpinner;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import java.awt.BasicStroke;
import java.awt.Rectangle;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/** Colores, fuentes y fábricas de componentes que dan a toda la interfaz un mismo estilo. */
public final class Estilos {

    public static final Color ROJO = new Color(0xC0, 0x00, 0x00);
    public static final Color ROJO_OSCURO = new Color(0x8B, 0x00, 0x00);
    public static final Color ROJO_SUAVE = new Color(0xFD, 0xEE, 0xEE);
    public static final Color NEGRO = new Color(0x1A, 0x1A, 0x1A);
    public static final Color FONDO = new Color(0xF4, 0xF1, 0xEE);
    public static final Color BLANCO = Color.WHITE;
    public static final Color BORDE = new Color(0xDD, 0xD8, 0xD2);
    public static final Color TEXTO = new Color(0x2B, 0x2B, 0x2B);
    public static final Color TEXTO_SUAVE = new Color(0x7A, 0x7A, 0x7A);
    public static final Color VERDE = new Color(0x2E, 0x7D, 0x32);
    public static final Color NARANJA = new Color(0xD9, 0x7A, 0x00);

    private static final String FAMILIA = elegirFamilia();

    private Estilos() {
    }

    private static String elegirFamilia() {
        Set<String> disponibles = new HashSet<>(java.util.Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String preferida : new String[]{"Segoe UI", "Inter", "Roboto", "Open Sans", "Helvetica Neue", "Arial"}) {
            if (disponibles.contains(preferida)) {
                return preferida;
            }
        }
        return Font.SANS_SERIF;
    }

    /**
     * @param estilo Font.PLAIN o Font.BOLD
     * @param tamano tamaño en puntos
     * @return fuente de la interfaz
     */
    public static Font fuente(int estilo, int tamano) {
        return new Font(FAMILIA, estilo, tamano);
    }

    /** Instala el aspecto Nimbus con la paleta de la aplicación. Debe llamarse antes de crear ventanas. */
    public static void instalar() {
        UIManager.put("nimbusBase", new Color(0x3A, 0x3A, 0x3A));
        UIManager.put("nimbusBlueGrey", new Color(0xA9, 0xA5, 0xA0));
        UIManager.put("nimbusSelectionBackground", ROJO);
        UIManager.put("nimbusFocus", ROJO);
        UIManager.put("nimbusLightBackground", BLANCO);
        UIManager.put("control", FONDO);
        UIManager.put("defaultFont", fuente(Font.PLAIN, 13));
        UIManager.put("ComboBox.selectionBackground", ROJO_SUAVE);
        UIManager.put("ComboBox.selectionForeground", NEGRO);
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // Si Nimbus no está disponible se usa el aspecto por defecto.
        }
        UIManager.put("ComboBox.selectionBackground", ROJO_SUAVE);
        UIManager.put("ComboBox.selectionForeground", NEGRO);
    }

    // ------------------------------------------------------------------ formato

    /**
     * @param valor número a mostrar
     * @return el número con separador de miles y dos decimales
     */
    public static String numero(double valor) {
        return String.format(Locale.US, "%,.2f", valor);
    }

    /**
     * @param valor monto en soles
     * @return el monto con el prefijo S/
     */
    public static String soles(double valor) {
        return "S/ " + numero(valor);
    }

    // ------------------------------------------------------------------ componentes

    /**
     * @param columnas ancho aproximado en caracteres
     * @return campo de texto con borde redondeado y espacio interior
     */
    public static JTextField campo(int columnas) {
        JTextField t = new JTextField(columnas);
        t.setFont(fuente(Font.PLAIN, 13));
        t.setForeground(TEXTO);
        t.setBackground(BLANCO);
        t.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDE, 1, true), new EmptyBorder(7, 10, 7, 10)));
        return t;
    }

    /**
     * Da a una lista desplegable la altura y la fuente de los campos.
     *
     * @param c lista desplegable
     * @param <T> tipo de sus elementos
     * @return la misma lista, ya con estilo
     */
    public static <T> JComboBox<T> combo(JComboBox<T> c) {
        c.setUI(new ComboUI());
        c.setFont(fuente(Font.PLAIN, 13));
        c.setForeground(TEXTO);
        c.setBackground(BLANCO);
        c.setOpaque(true);
        c.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDE, 1, true), new EmptyBorder(0, 4, 0, 2)));
        c.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean foco) {
                super.getListCellRendererComponent(l, v, i, sel, foco);
                setBorder(new EmptyBorder(7, 8, 7, 8));
                return this;
            }
        });
        c.setPreferredSize(new Dimension(c.getPreferredSize().width, 38));
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        return c;
    }

    /**
     * Da a un selector de fecha el mismo estilo que los demás campos.
     *
     * @param sp selector de fecha (con editor de fecha ya asignado)
     * @return el mismo selector, ya con estilo
     */
    public static JSpinner fecha(JSpinner sp) {
        javax.swing.JComponent editor = sp.getEditor();
        sp.setUI(new SpinnerUI());
        sp.setEditor(editor);
        sp.setFont(fuente(Font.PLAIN, 13));
        sp.setBorder(new LineBorder(BORDE, 1, true));
        sp.setBackground(BLANCO);
        if (editor instanceof JSpinner.DefaultEditor de) {
            de.getTextField().setBorder(new EmptyBorder(7, 10, 7, 4));
            de.getTextField().setBackground(BLANCO);
            de.getTextField().setHorizontalAlignment(JTextField.LEFT);
            de.getTextField().setFont(fuente(Font.PLAIN, 13));
        }
        sp.setPreferredSize(new Dimension(sp.getPreferredSize().width, 38));
        return sp;
    }

    /**
     * Limita lo que se puede escribir en un campo.
     *
     * @param t           campo de texto
     * @param max         cantidad máxima de caracteres
     * @param soloDigitos si solo se aceptan dígitos
     * @param mayusculas  si se convierte el texto a mayúsculas
     */
    public static void limitar(JTextField t, int max, boolean soloDigitos, boolean mayusculas) {
        ((AbstractDocument) t.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int off, String s, AttributeSet a) throws BadLocationException {
                replace(fb, off, 0, s, a);
            }

            @Override
            public void replace(FilterBypass fb, int off, int len, String s, AttributeSet a) throws BadLocationException {
                if (s == null) {
                    super.replace(fb, off, len, s, a);
                    return;
                }
                String nuevo = mayusculas ? s.toUpperCase() : s;
                if (soloDigitos) {
                    nuevo = nuevo.replaceAll("\\D", "");
                }
                int cabe = max - (fb.getDocument().getLength() - len);
                if (cabe <= 0) {
                    return;
                }
                if (nuevo.length() > cabe) {
                    nuevo = nuevo.substring(0, cabe);
                }
                super.replace(fb, off, len, nuevo, a);
            }
        });
    }

    /**
     * @param etiqueta texto pequeño que va encima del componente
     * @param c        campo, lista u otro componente de entrada
     * @return panel vertical con la etiqueta y el componente
     */
    public static JPanel campoForm(String etiqueta, JComponent c) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new javax.swing.BoxLayout(p, javax.swing.BoxLayout.Y_AXIS));
        JLabel l = new JLabel(etiqueta);
        l.setFont(fuente(Font.BOLD, 12));
        l.setForeground(TEXTO_SUAVE);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(new EmptyBorder(0, 0, 5, 0));
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        if (c.getPreferredSize().height < 38) {
            c.setPreferredSize(new Dimension(c.getPreferredSize().width, 38));
        }
        p.add(l);
        p.add(c);
        return p;
    }

    /**
     * @param texto    texto del botón
     * @param primario true para el botón de acción principal (rojo)
     * @return botón con esquinas redondeadas y efecto al pasar el mouse
     */
    public static JButton boton(String texto, boolean primario) {
        return new Boton(texto, primario);
    }

    /**
     * @param texto texto de la etiqueta
     * @param color color del texto y del fondo suave
     * @return etiqueta redondeada tipo "chip"
     */
    public static JLabel chip(String texto, Color color) {
        JLabel l = new JLabel(texto, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 32));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setOpaque(false);
        l.setForeground(color);
        l.setFont(fuente(Font.BOLD, 12));
        l.setBorder(new EmptyBorder(4, 14, 4, 14));
        return l;
    }

    /**
     * @param titulo    título de la tarjeta (puede ser null)
     * @param contenido componente que va dentro
     * @return panel blanco con borde redondeado, título y espacio interior
     */
    public static JPanel tarjeta(String titulo, JComponent contenido) {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(BLANCO);
        p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(BORDE, 1, true), new EmptyBorder(16, 18, 18, 18)));
        if (titulo != null) {
            JLabel l = new JLabel(titulo);
            l.setFont(fuente(Font.BOLD, 15));
            l.setForeground(NEGRO);
            p.add(l, BorderLayout.NORTH);
        }
        p.add(contenido, BorderLayout.CENTER);
        return p;
    }

    // ------------------------------------------------------------------ tablas

    /**
     * @param columnas nombres de las columnas
     * @return modelo de tabla cuyas celdas no se pueden editar
     */
    public static DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    /**
     * @param modelo  datos de la tabla
     * @param derecha índices de las columnas que se alinean a la derecha (números)
     * @return tabla con filas alternadas, encabezado oscuro y estados con color
     */
    public static JTable tabla(DefaultTableModel modelo, int... derecha) {
        Set<Integer> der = new HashSet<>();
        for (int c : derecha) {
            der.add(c);
        }
        JTable t = new JTable(modelo);
        t.setRowHeight(34);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setSelectionBackground(ROJO_SUAVE);
        t.setSelectionForeground(NEGRO);
        t.setDefaultRenderer(Object.class, new Celdas(der));
        t.getTableHeader().setDefaultRenderer(new Encabezado(der));
        t.getTableHeader().setPreferredSize(new Dimension(10, 38));
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    /**
     * @param tabla tabla a envolver
     * @return panel con barras de desplazamiento y borde fino
     */
    public static JScrollPane desplazable(JTable tabla) {
        JScrollPane sp = new JScrollPane(tabla);
        sp.setBorder(new LineBorder(BORDE, 1));
        sp.getViewport().setBackground(BLANCO);
        return sp;
    }

    private static final class ComboUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(TEXTO_SUAVE);
                    g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                    g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                    g2.dispose();
                }
            };
            b.setBorder(new EmptyBorder(0, 0, 0, 0));
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            b.setOpaque(false);
            b.setPreferredSize(new Dimension(28, 28));
            return b;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            // El fondo blanco lo pone el propio componente.
        }
    }

    private static final class SpinnerUI extends BasicSpinnerUI {
        private static JButton flecha(boolean arriba) {
            JButton b = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(isEnabled() ? TEXTO_SUAVE : BORDE);
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    int[] xs = {cx - 4, cx + 4, cx};
                    int[] ys = arriba ? new int[]{cy + 2, cy + 2, cy - 3} : new int[]{cy - 2, cy - 2, cy + 3};
                    g2.fillPolygon(xs, ys, 3);
                    g2.dispose();
                }
            };
            b.setBorder(new EmptyBorder(0, 0, 0, 0));
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            b.setOpaque(false);
            b.setPreferredSize(new Dimension(24, 14));
            return b;
        }

        @Override
        protected Component createNextButton() {
            JButton b = flecha(true);
            installNextButtonListeners(b);
            return b;
        }

        @Override
        protected Component createPreviousButton() {
            JButton b = flecha(false);
            installPreviousButtonListeners(b);
            return b;
        }
    }

    private static final class Celdas extends DefaultTableCellRenderer {
        private final Set<Integer> derecha;

        Celdas(Set<Integer> derecha) {
            this.derecha = derecha;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int fila, int col) {
            super.getTableCellRendererComponent(t, v, false, false, fila, col);
            setBorder(new EmptyBorder(0, 12, 0, 12));
            setFont(fuente(Font.PLAIN, 13));
            setHorizontalAlignment(derecha.contains(col) ? RIGHT : LEFT);
            setBackground(sel ? ROJO_SUAVE : (fila % 2 == 0 ? BLANCO : new Color(0xFB, 0xF9, 0xF7)));
            setForeground(TEXTO);
            String s = v == null ? "" : v.toString();
            if (s.equals("DESPACHADO")) {
                setForeground(VERDE);
                setFont(fuente(Font.BOLD, 12));
            } else if (s.equals("RECIBIDO")) {
                setForeground(NARANJA);
                setFont(fuente(Font.BOLD, 12));
            }
            return this;
        }
    }

    private static final class Encabezado extends DefaultTableCellRenderer {
        private final Set<Integer> derecha;

        Encabezado(Set<Integer> derecha) {
            this.derecha = derecha;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int fila, int col) {
            super.getTableCellRendererComponent(t, v, false, false, fila, col);
            setOpaque(true);
            setBackground(NEGRO);
            setForeground(BLANCO);
            setFont(fuente(Font.BOLD, 12));
            setBorder(new EmptyBorder(0, 12, 0, 12));
            setHorizontalAlignment(derecha.contains(col) ? RIGHT : LEFT);
            return this;
        }
    }

    private static final class Boton extends JButton {
        private final boolean primario;
        private boolean sobre;

        Boton(String texto, boolean primario) {
            super(texto);
            this.primario = primario;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(fuente(Font.BOLD, 13));
            setBorder(new EmptyBorder(10, 20, 10, 20));
            setForeground(primario ? BLANCO : NEGRO);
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
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fondo;
            if (!isEnabled()) {
                fondo = new Color(0xD8, 0xD4, 0xCF);
            } else if (primario) {
                fondo = sobre ? ROJO_OSCURO : ROJO;
            } else {
                fondo = sobre ? FONDO : BLANCO;
            }
            g2.setColor(fondo);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            if (!primario) {
                g2.setColor(BORDE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
