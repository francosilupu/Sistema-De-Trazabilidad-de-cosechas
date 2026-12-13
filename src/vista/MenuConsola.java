package vista;

import excepciones.CooperativaException;
import excepciones.DatoInvalidoException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;
import modelo.CalibreLimon;
import modelo.Despacho;
import modelo.Lote;
import modelo.Productor;
import modelo.Trazabilidad;
import modelo.VariedadMango;
import servicio.DespachoServicio;
import servicio.LoteServicio;
import servicio.ProductorServicio;
import servicio.ReporteServicio;
import servicio.TrazabilidadServicio;

/**
 * Interfaz de consola con menú numerado. Esta clase solo lee datos, los
 * convierte al tipo que corresponde y muestra resultados; las reglas del
 * negocio están en los servicios y en el modelo.
 */
public class MenuConsola {

    private final Scanner entrada;
    private final ProductorServicio productorServicio;
    private final LoteServicio loteServicio;
    private final DespachoServicio despachoServicio;
    private final TrazabilidadServicio trazabilidadServicio;
    private final ReporteServicio reporteServicio;

    /** Cantidad de productores que muestra el reporte de peso entregado. */
    private static final int PRODUCTORES_EN_REPORTE = 5;

    /**
     * @param entrada              lector de la entrada estándar
     * @param productorServicio    servicio de productores
     * @param loteServicio         servicio de lotes
     * @param despachoServicio     servicio de despachos
     * @param trazabilidadServicio servicio de consulta de trazabilidad
     * @param reporteServicio      servicio de reportes
     */
    public MenuConsola(Scanner entrada, ProductorServicio productorServicio, LoteServicio loteServicio,
                       DespachoServicio despachoServicio, TrazabilidadServicio trazabilidadServicio,
                       ReporteServicio reporteServicio) {
        this.entrada = entrada;
        this.productorServicio = productorServicio;
        this.loteServicio = loteServicio;
        this.despachoServicio = despachoServicio;
        this.trazabilidadServicio = trazabilidadServicio;
        this.reporteServicio = reporteServicio;
    }

    /** Muestra el menú y atiende las opciones hasta que el usuario elige salir. */
    public void iniciar() {
        int opcion = -1;
        try {
            do {
                mostrarMenu();
                opcion = leerOpcion();
                ejecutar(opcion);
            } while (opcion != 0);
        } catch (NoSuchElementException e) {
            System.out.println();
            System.out.println("Se cerró la entrada de datos. Fin del programa.");
        }
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("===== COOPERATIVA AGRARIA - TRAZABILIDAD DE COSECHAS =====");
        System.out.println("1. Registrar productor");
        System.out.println("2. Listar productores");
        System.out.println("3. Registrar lote de cosecha");
        System.out.println("4. Listar lotes");
        System.out.println("5. Buscar lotes por producto");
        System.out.println("6. Ver valor estimado de un lote");
        System.out.println("7. Registrar despacho");
        System.out.println("8. Consultar trazabilidad de un lote");
        System.out.println("9. Reportes");
        System.out.println("0. Salir");
    }

    private int leerOpcion() {
        System.out.print("Opción: ");
        String texto = entrada.nextLine().trim();
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void ejecutar(int opcion) {
        try {
            switch (opcion) {
                case 1 -> registrarProductor();
                case 2 -> listarProductores();
                case 3 -> registrarLote();
                case 4 -> listarLotes();
                case 5 -> buscarLotesPorProducto();
                case 6 -> verValorEstimado();
                case 7 -> registrarDespacho();
                case 8 -> consultarTrazabilidad();
                case 9 -> mostrarReportes();
                case 0 -> System.out.println("Hasta luego.");
                default -> System.out.println("[Error] Opción no válida. Elija un número del 0 al 9.");
            }
        } catch (CooperativaException e) {
            System.out.println("[Error] " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------- productores

    private void registrarProductor() throws CooperativaException {
        System.out.println("--- Registrar productor ---");
        String dni = leerTexto("DNI (8 dígitos): ");
        String nombre = leerTexto("Nombre completo: ");
        String distrito = leerTexto("Distrito: ");
        Productor p = productorServicio.registrar(dni, nombre, distrito);
        System.out.println("Productor registrado: " + p.getNombre() + " - " + p.getDistrito());
    }

    private void listarProductores() throws CooperativaException {
        List<Productor> productores = productorServicio.listarPorNombre();
        if (productores.isEmpty()) {
            System.out.println("No hay productores registrados.");
            return;
        }
        System.out.printf("%-10s%-26s%s%n", "DNI", "NOMBRE", "DISTRITO");
        for (Productor p : productores) {
            System.out.printf("%-10s%-26s%s%n", p.getDni(), cortar(p.getNombre(), 24), p.getDistrito());
        }
    }

    // ---------------------------------------------------------------- lotes

    private void registrarLote() throws CooperativaException {
        System.out.println("--- Registrar lote de cosecha ---");
        System.out.println("Producto: 1. Mango  2. Limón  3. Banano");
        int producto = leerEntero("Producto: ");
        if (producto < 1 || producto > 3) {
            throw new DatoInvalidoException("Producto no válido. Elija 1, 2 o 3.");
        }
        String dni = leerTexto("DNI del productor: ");
        Productor productor = productorServicio.obtener(dni);
        System.out.println("Productor: " + productor.getNombre() + " - " + productor.getDistrito());
        String codigo = leerTexto("Código del lote: ");
        LocalDate fecha = leerFecha("Fecha de cosecha (AAAA-MM-DD): ");
        double peso = leerDecimal("Peso bruto en kg: ");
        boolean organico = leerSiNo("¿Es orgánico? (s/n): ");

        Lote lote;
        switch (producto) {
            case 1 -> {
                VariedadMango[] variedades = VariedadMango.values();
                for (int i = 0; i < variedades.length; i++) {
                    System.out.println((i + 1) + ". " + variedades[i].getNombre());
                }
                int v = leerEntero("Variedad: ");
                if (v < 1 || v > variedades.length) {
                    throw new DatoInvalidoException("Variedad no válida.");
                }
                lote = loteServicio.registrarMango(codigo, dni, fecha, peso, organico, variedades[v - 1]);
            }
            case 2 -> {
                CalibreLimon[] calibres = CalibreLimon.values();
                for (int i = 0; i < calibres.length; i++) {
                    System.out.println((i + 1) + ". " + calibres[i].getNombre());
                }
                int c = leerEntero("Calibre: ");
                if (c < 1 || c > calibres.length) {
                    throw new DatoInvalidoException("Calibre no válido.");
                }
                lote = loteServicio.registrarLimon(codigo, dni, fecha, peso, organico, calibres[c - 1]);
            }
            default -> {
                int grado = leerEntero("Grado de maduración (1 a 7): ");
                lote = loteServicio.registrarBanano(codigo, dni, fecha, peso, organico, grado);
            }
        }
        System.out.println("Lote registrado: " + lote.getCodigo() + " - " + lote.getProducto()
                + " (" + lote.getDetalle() + ")");
    }

    private void listarLotes() throws CooperativaException {
        mostrarTablaLotes(loteServicio.listarPorFecha());
    }

    private void buscarLotesPorProducto() throws CooperativaException {
        String texto = leerTexto("Producto a buscar (o parte del nombre): ");
        List<Lote> encontrados = loteServicio.buscarPorProducto(texto);
        mostrarTablaLotes(encontrados);
    }

    private void mostrarTablaLotes(List<Lote> lotes) {
        if (lotes.isEmpty()) {
            System.out.println("No se encontraron lotes.");
            return;
        }
        System.out.printf("%-8s%-9s%-17s%-22s%-12s%10s  %-5s%s%n",
                "CÓDIGO", "PRODUCTO", "DETALLE", "PRODUCTOR", "COSECHA", "PESO KG", "ORG.", "ESTADO");
        for (Lote l : lotes) {
            System.out.printf(Locale.US, "%-8s%-9s%-17s%-22s%-12s%10.2f  %-5s%s%n",
                    l.getCodigo(), l.getProducto(), l.getDetalle(),
                    cortar(l.getProductor().getNombre(), 20), l.getFechaCosecha(),
                    l.getPesoKg(), l.isOrganico() ? "Sí" : "No", l.getEstado());
        }
        System.out.println("Total de lotes: " + lotes.size());
    }

    private void verValorEstimado() throws CooperativaException {
        Lote l = loteServicio.obtener(leerTexto("Código del lote: "));
        System.out.printf(Locale.US, "Lote %s - %s (%s)%n", l.getCodigo(), l.getProducto(), l.getDetalle());
        System.out.println("Productor      : " + l.getProductor());
        System.out.printf(Locale.US, "Peso bruto     : %.2f kg%n", l.getPesoKg());
        System.out.printf(Locale.US, "Merma estimada : %.0f %% (%.2f kg)%n", l.mermaEstimada() * 100, l.mermaKg());
        System.out.printf(Locale.US, "Peso neto      : %.2f kg%n", l.pesoNeto());
        System.out.printf(Locale.US, "Precio por kg  : S/ %.2f%n", l.precioPorKg());
        System.out.println("Bono orgánico  : " + (l.isOrganico() ? "Sí (+15 %)" : "No"));
        System.out.printf(Locale.US, "VALOR ESTIMADO : S/ %.2f%n", l.valorEstimado());
    }

    // ---------------------------------------------------------------- despachos

    private void registrarDespacho() throws CooperativaException {
        System.out.println("--- Registrar despacho ---");
        String destino = leerTexto("Destino: ");
        LocalDate fecha = leerFecha("Fecha del despacho (AAAA-MM-DD): ");
        List<String> codigos = new ArrayList<>();
        String codigo = leerTexto("Código de lote (Enter vacío para terminar): ");
        while (!codigo.isEmpty()) {
            codigos.add(codigo);
            codigo = leerTexto("Código de lote (Enter vacío para terminar): ");
        }
        Despacho d = despachoServicio.registrar(fecha, destino, codigos);
        System.out.printf("Despacho #%d | %s | %s%n", d.getId(), d.getFecha(), d.getDestino());
        for (Lote l : d.getLotes()) {
            System.out.printf(Locale.US, "%-7s%-7s%-14s%9.2f kg netos   S/ %.2f%n",
                    l.getCodigo(), l.getProducto(), l.getDetalle(), l.pesoNeto(), l.valorEstimado());
        }
        System.out.printf(Locale.US, "TOTAL: %.2f kg netos | S/ %.2f%n", d.pesoNetoTotal(), d.valorTotal());
    }

    // ---------------------------------------------------------------- trazabilidad

    private void consultarTrazabilidad() throws CooperativaException {
        Trazabilidad t = trazabilidadServicio.consultar(leerTexto("Código del lote: "));
        Lote l = t.lote();
        Productor p = l.getProductor();
        System.out.printf("Lote %s - %s (%s)%n", l.getCodigo(), l.getProducto(), l.getDetalle());
        System.out.printf("Productor : %s (DNI %s) - %s%n", p.getNombre(), p.getDni(), p.getDistrito());
        System.out.printf(Locale.US, "Cosecha   : %s | %.2f kg | %s%n",
                l.getFechaCosecha(), l.getPesoKg(), l.isOrganico() ? "Orgánico" : "No orgánico");
        System.out.println("Estado    : " + l.getEstado());
        if (t.fueDespachado()) {
            Despacho d = t.despacho();
            System.out.printf("Despacho  : #%d | %s | %s%n", d.getId(), d.getFecha(), d.getDestino());
        } else {
            System.out.println("Despacho  : aún no despachado");
        }
    }

    // ---------------------------------------------------------------- reportes

    private void mostrarReportes() throws CooperativaException {
        System.out.println("--- Reportes ---");
        System.out.println("1. Peso neto total por producto");
        System.out.println("2. Productores con más peso entregado");
        System.out.println("3. Valor estimado por distrito");
        System.out.println("4. Lotes orgánicos sin despachar");
        int reporte = leerEntero("Reporte: ");
        switch (reporte) {
            case 1 -> {
                System.out.println("Peso neto total por producto");
                List<Map.Entry<String, Double>> filas = reporteServicio.pesoNetoPorProducto();
                if (filas.isEmpty()) {
                    System.out.println("No hay lotes registrados.");
                }
                for (Map.Entry<String, Double> fila : filas) {
                    System.out.printf(Locale.US, "%-8s%.2f kg%n", fila.getKey(), fila.getValue());
                }
            }
            case 2 -> {
                System.out.println("Productores con más peso entregado");
                List<Map.Entry<Productor, Double>> filas = reporteServicio.productoresConMasPeso(PRODUCTORES_EN_REPORTE);
                if (filas.isEmpty()) {
                    System.out.println("No hay lotes registrados.");
                }
                int puesto = 1;
                for (Map.Entry<Productor, Double> fila : filas) {
                    System.out.printf(Locale.US, "%d. %-22s %-14s%.2f kg%n", puesto++,
                            cortar(fila.getKey().getNombre(), 20), fila.getKey().getDistrito(), fila.getValue());
                }
            }
            case 3 -> {
                System.out.println("Valor estimado por distrito");
                List<Map.Entry<String, Double>> filas = reporteServicio.valorEstimadoPorDistrito();
                if (filas.isEmpty()) {
                    System.out.println("No hay lotes registrados.");
                }
                for (Map.Entry<String, Double> fila : filas) {
                    System.out.printf(Locale.US, "%-14s S/ %.2f%n", fila.getKey(), fila.getValue());
                }
            }
            case 4 -> {
                System.out.println("Lotes orgánicos sin despachar");
                List<Lote> lotes = reporteServicio.organicosSinDespachar();
                if (lotes.isEmpty()) {
                    System.out.println("No hay lotes orgánicos sin despachar.");
                } else {
                    mostrarTablaLotes(lotes);
                }
            }
            default -> throw new DatoInvalidoException("Reporte no válido. Elija un número del 1 al 4.");
        }
    }

    // ---------------------------------------------------------------- lectura de datos

    private String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return entrada.nextLine().trim();
    }

    private int leerEntero(String mensaje) throws DatoInvalidoException {
        String texto = leerTexto(mensaje);
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new DatoInvalidoException("Debe ingresar un número entero.");
        }
    }

    private double leerDecimal(String mensaje) throws DatoInvalidoException {
        String texto = leerTexto(mensaje).replace(',', '.');
        try {
            return Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            throw new DatoInvalidoException("Debe ingresar un número válido (por ejemplo, 1850.5).");
        }
    }

    private LocalDate leerFecha(String mensaje) throws DatoInvalidoException {
        String texto = leerTexto(mensaje);
        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            throw new DatoInvalidoException("La fecha debe tener el formato AAAA-MM-DD (por ejemplo, 2026-11-05).");
        }
    }

    private boolean leerSiNo(String mensaje) throws DatoInvalidoException {
        String texto = leerTexto(mensaje).toLowerCase();
        if (texto.equals("s") || texto.equals("si") || texto.equals("sí")) {
            return true;
        }
        if (texto.equals("n") || texto.equals("no")) {
            return false;
        }
        throw new DatoInvalidoException("Responda con s (sí) o n (no).");
    }

    private static String cortar(String texto, int maximo) {
        return texto.length() <= maximo ? texto : texto.substring(0, maximo - 1) + ".";
    }
}
