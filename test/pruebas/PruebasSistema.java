package pruebas;

import excepciones.CooperativaException;
import excepciones.DatoInvalidoException;
import excepciones.ElementoDuplicadoException;
import excepciones.ElementoNoEncontradoException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import modelo.CalibreLimon;
import modelo.Despacho;
import modelo.EstadoLote;
import modelo.Lote;
import modelo.LoteBanano;
import modelo.LoteMango;
import modelo.Productor;
import modelo.Trazabilidad;
import modelo.VariedadMango;
import repositorio.RepositorioMemoria;
import servicio.DespachoServicio;
import servicio.LoteServicio;
import servicio.ProductorServicio;
import servicio.ReporteServicio;
import servicio.TrazabilidadServicio;

/**
 * Pruebas automáticas del modelo y de los servicios (sin JUnit, para que se
 * ejecuten con solo el JDK). Cada caso imprime una línea "código | descripción | resultado".
 * Se ejecutan sobre repositorios en memoria, por lo que no necesitan MySQL.
 *
 * Ejecución desde NetBeans: clic derecho en este archivo > Run File.
 */
public class PruebasSistema {

    /** Bloque de código que se espera que lance una excepción. */
    private interface Accion {
        void ejecutar() throws Exception;
    }

    private static int total = 0;
    private static int fallidas = 0;

    private static ProductorServicio productores;
    private static LoteServicio lotes;
    private static DespachoServicio despachos;
    private static TrazabilidadServicio trazabilidad;
    private static ReporteServicio reportes;

    /**
     * @param args argumentos de la línea de comandos (no se usan)
     * @throws Exception si una prueba falla por una causa no prevista
     */
    public static void main(String[] args) throws Exception {
        prepararEscenario();

        // ---- Productores (RF01, RF02, RF10)
        esperaError("P01", "Productor con DNI de 7 dígitos", DatoInvalidoException.class,
                () -> productores.registrar("1234567", "Ana Torres", "Piura"));
        esperaError("P02", "Productor con DNI que contiene letras", DatoInvalidoException.class,
                () -> productores.registrar("12AB5678", "Ana Torres", "Piura"));
        esperaError("P03", "Productor con nombre de 2 caracteres", DatoInvalidoException.class,
                () -> productores.registrar("43458901", "Al", "Salitral"));
        esperaError("P04", "Productor con distrito vacío", DatoInvalidoException.class,
                () -> productores.registrar("43458901", "Rosa Elvira Cruz Neira", " "));
        esperaError("P05", "Productor con DNI repetido", ElementoDuplicadoException.class,
                () -> productores.registrar("40125678", "Pedro Pérez Silva", "Tambogrande"));
        comprobar("P06", "Productor válido se registra y se lista por nombre", () -> {
            productores.registrar("43458901", "Rosa Elvira Cruz Neira", "Salitral");
            List<Productor> lista = productores.listarPorNombre();
            return lista.size() == 4 && lista.get(0).getNombre().equals("Carlos Ruiz Chunga")
                    && lista.get(3).getNombre().equals("Rosa Elvira Cruz Neira");
        });

        // ---- Lotes (RF03, RF04, RF10)
        esperaError("L01", "Lote con peso negativo", DatoInvalidoException.class,
                () -> lotes.registrarMango("MG004", "40125678", LocalDate.of(2026, 11, 10), -50, false, VariedadMango.TOMMY_ATKINS));
        esperaError("L02", "Lote con peso 0", DatoInvalidoException.class,
                () -> lotes.registrarMango("MG004", "40125678", LocalDate.of(2026, 11, 10), 0, false, VariedadMango.KENT));
        esperaError("L03", "Lote con peso mayor que 100 000 kg", DatoInvalidoException.class,
                () -> lotes.registrarMango("MG004", "40125678", LocalDate.of(2026, 11, 10), 100001, false, VariedadMango.KENT));
        esperaError("L04", "Lote con fecha de cosecha futura", DatoInvalidoException.class,
                () -> lotes.registrarMango("MG004", "40125678", LocalDate.now().plusDays(1), 500, false, VariedadMango.KENT));
        esperaError("L05", "Lote con código de 2 caracteres", DatoInvalidoException.class,
                () -> lotes.registrarLimon("LM", "42347890", LocalDate.of(2026, 11, 10), 500, false, CalibreLimon.MEDIANO));
        esperaError("L06", "Lote con productor no registrado", ElementoNoEncontradoException.class,
                () -> lotes.registrarLimon("LM002", "99999999", LocalDate.of(2026, 11, 10), 500, false, CalibreLimon.MEDIANO));
        esperaError("L07", "Lote con código repetido", ElementoDuplicadoException.class,
                () -> lotes.registrarMango("mg001", "40125678", LocalDate.of(2026, 11, 10), 500, false, VariedadMango.KENT));
        esperaError("L08", "Banano con grado de maduración 8", DatoInvalidoException.class,
                () -> lotes.registrarBanano("BN003", "41236789", LocalDate.of(2026, 11, 10), 500, false, 8));
        esperaError("L09", "Banano con grado de maduración 0", DatoInvalidoException.class,
                () -> lotes.registrarBanano("BN003", "41236789", LocalDate.of(2026, 11, 10), 500, false, 0));
        comprobar("L10", "Lote válido se registra (código en mayúsculas)", () -> {
            Lote l = lotes.registrarMango("mg003", "40125678", LocalDate.of(2026, 11, 10), 2100, true, VariedadMango.KENT);
            return l.getCodigo().equals("MG003") && lotes.listarPorFecha().size() == 6;
        });
        comprobar("L11", "Listado de lotes ordenado por fecha de cosecha", () -> {
            List<Lote> lista = lotes.listarPorFecha();
            for (int i = 1; i < lista.size(); i++) {
                if (lista.get(i - 1).getFechaCosecha().isAfter(lista.get(i).getFechaCosecha())) {
                    return false;
                }
            }
            return lista.get(0).getCodigo().equals("MG001");
        });
        comprobar("L12", "Búsqueda por parte del nombre (\"man\") devuelve 3 mangos", () ->
                lotes.buscarPorProducto("man").size() == 3);
        comprobar("L13", "Búsqueda no distingue mayúsculas (\"LIM\")", () ->
                lotes.buscarPorProducto("LIM").size() == 1);
        esperaError("L14", "Búsqueda con texto vacío", DatoInvalidoException.class,
                () -> lotes.buscarPorProducto("  "));

        // ---- Cálculo del valor (RF05)
        comprobar("C01", "Mango Kent 1850 kg no orgánico: neto 1702 kg y S/ 3744.40", () -> {
            Lote l = lotes.obtener("MG001");
            return igual(l.pesoNeto(), 1702.0) && igual(l.valorEstimado(), 3744.40);
        });
        comprobar("C02", "Banano grado 5 orgánico 900 kg: S/ 847.67 (precio 0.91, merma 10 %, bono 15 %)", () -> {
            Lote l = lotes.obtener("BN002");
            return igual(l.precioPorKg(), 0.91) && igual(l.mermaKg(), 90.0) && igual(l.valorEstimado(), 847.67);
        });
        comprobar("C03", "Limón grande 2500 kg: neto 2375 kg y S/ 5700.00", () -> {
            Lote l = lotes.obtener("LM001");
            return igual(l.pesoNeto(), 2375.0) && igual(l.valorEstimado(), 5700.00);
        });
        comprobar("C04", "Mango Kent orgánico 2100 kg incluye el bono de 15 %", () ->
                igual(lotes.obtener("MG003").valorEstimado(), 2100 * 0.92 * 2.20 * 1.15));
        comprobar("C05", "Banano grado 4 conserva el precio de S/ 1.30; grado 5 baja 30 %", () -> {
            Productor p = productores.obtener("41236789");
            LoteBanano g4 = new LoteBanano("TMP01", p, LocalDate.of(2026, 11, 1), 100, false, 4);
            LoteBanano g5 = new LoteBanano("TMP02", p, LocalDate.of(2026, 11, 1), 100, false, 5);
            return igual(g4.precioPorKg(), 1.30) && igual(g5.precioPorKg(), 0.91);
        });
        comprobar("C06", "Polimorfismo: mismo método valorEstimado() en cada tipo de lote", () -> {
            Lote[] todos = lotes.listarPorFecha().toArray(new Lote[0]);
            double suma = 0;
            for (Lote l : todos) {
                suma += l.valorEstimado();
            }
            return suma > 0 && todos[0] instanceof LoteMango;
        });

        // ---- Despachos (RF06)
        esperaError("D01", "Despacho sin lotes", DatoInvalidoException.class,
                () -> despachos.registrar(LocalDate.of(2026, 11, 11), "Planta de empaque Tambogrande", List.of()));
        esperaError("D02", "Despacho con destino de 2 caracteres", DatoInvalidoException.class,
                () -> despachos.registrar(LocalDate.of(2026, 11, 11), "AB", List.of("MG001")));
        esperaError("D03", "Despacho con fecha futura", DatoInvalidoException.class,
                () -> despachos.registrar(LocalDate.now().plusDays(1), "Planta de empaque", List.of("MG001")));
        esperaError("D04", "Despacho con un lote inexistente", ElementoNoEncontradoException.class,
                () -> despachos.registrar(LocalDate.of(2026, 11, 11), "Planta de empaque", List.of("MG001", "ZZ999")));
        comprobar("D05", "Si falla un lote, ningún lote del despacho cambia de estado", () ->
                lotes.obtener("MG001").getEstado() == EstadoLote.RECIBIDO);
        esperaError("D06", "Despacho con un código repetido en la lista", DatoInvalidoException.class,
                () -> despachos.registrar(LocalDate.of(2026, 11, 11), "Planta de empaque", List.of("MG001", "mg001")));
        comprobar("D07", "Despacho #1 con MG001 y MG002: 2806.00 kg netos y S/ 5731.60", () -> {
            Despacho d = despachos.registrar(LocalDate.of(2026, 11, 11), "Planta de empaque Tambogrande",
                    List.of("MG001", "MG002"));
            return d.getId() == 1 && igual(d.pesoNetoTotal(), 2806.0) && igual(d.valorTotal(), 5731.60)
                    && lotes.obtener("MG001").getEstado() == EstadoLote.DESPACHADO;
        });
        esperaError("D08", "Un lote ya despachado no puede despacharse otra vez", DatoInvalidoException.class,
                () -> despachos.registrar(LocalDate.of(2026, 11, 12), "Mercado mayorista", List.of("MG001")));
        comprobar("D09", "El siguiente despacho recibe el número 2", () ->
                despachos.registrar(LocalDate.of(2026, 11, 12), "Mercado mayorista", List.of("LM001")).getId() == 2
                        && despachos.listar().size() == 2);

        // ---- Trazabilidad (RF07)
        comprobar("T01", "Trazabilidad de un lote despachado muestra número, fecha y destino", () -> {
            Trazabilidad t = trazabilidad.consultar("MG001");
            return t.fueDespachado() && t.despacho().getId() == 1
                    && t.despacho().getDestino().equals("Planta de empaque Tambogrande")
                    && t.lote().getProductor().getDistrito().equals("Tambogrande");
        });
        comprobar("T02", "Trazabilidad de un lote sin despachar no muestra despacho", () ->
                !trazabilidad.consultar("BN001").fueDespachado());
        esperaError("T03", "Trazabilidad de un lote inexistente", ElementoNoEncontradoException.class,
                () -> trazabilidad.consultar("XX000"));
        esperaError("T04", "Trazabilidad con código vacío", DatoInvalidoException.class,
                () -> trazabilidad.consultar(""));

        // ---- Reportes (RF08)
        comprobar("R01", "Peso neto por producto: Banano 3690, Mango 4738 (con MG003), Limón 2375, de mayor a menor", () -> {
            List<Map.Entry<String, Double>> r = reportes.pesoNetoPorProducto();
            return r.size() == 3 && r.get(0).getKey().equals("Mango") && igual(r.get(0).getValue(), 4738.0)
                    && r.get(1).getKey().equals("Banano") && igual(r.get(1).getValue(), 3690.0)
                    && r.get(2).getKey().equals("Limón") && igual(r.get(2).getValue(), 2375.0);
        });
        comprobar("R02", "Productores con más peso entregado, de mayor a menor", () -> {
            List<Map.Entry<Productor, Double>> r = reportes.productoresConMasPeso(5);
            return r.get(0).getKey().getNombre().equals("Carlos Ruiz Chunga") && igual(r.get(0).getValue(), 5150.0)
                    && r.get(1).getKey().getNombre().equals("María Elena Zapata") && igual(r.get(1).getValue(), 4100.0);
        });
        comprobar("R03", "El reporte de productores respeta el límite pedido", () ->
                reportes.productoresConMasPeso(2).size() == 2);
        comprobar("R04", "Valor estimado por distrito suma los lotes de cada distrito", () -> {
            List<Map.Entry<String, Double>> r = reportes.valorEstimadoPorDistrito();
            Map.Entry<String, Double> querecotillo = r.stream()
                    .filter(e -> e.getKey().equals("Querecotillo")).findFirst().orElseThrow();
            return igual(querecotillo.getValue(), 5153.27);
        });
        comprobar("R05", "Lotes orgánicos sin despachar: BN001, BN002 y MG003", () -> {
            List<Lote> r = reportes.organicosSinDespachar();
            return r.size() == 3 && r.stream().allMatch(Lote::isOrganico)
                    && r.stream().allMatch(l -> l.getEstado() == EstadoLote.RECIBIDO);
        });

        // ---- Repositorio genérico
        comprobar("G01", "RepositorioMemoria guarda, busca, lista, comprueba y elimina por identificador", () -> {
            RepositorioMemoria<String, Integer> repo = new RepositorioMemoria<>(String::length);
            repo.guardar("abc");
            return repo.existe(3) && repo.buscarPorId(3).orElse("").equals("abc") && repo.listar().size() == 1
                    && repo.eliminar(3) && !repo.existe(3);
        });

        System.out.println();
        System.out.println("Casos: " + total + " | Aprobados: " + (total - fallidas) + " | Fallidos: " + fallidas);
        if (fallidas > 0) {
            System.exit(1);
        }
    }

    /** Crea repositorios en memoria y carga los mismos datos de ejemplo que usa la aplicación. */
    private static void prepararEscenario() throws CooperativaException {
        productores = new ProductorServicio(new RepositorioMemoria<>(Productor::getDni));
        lotes = new LoteServicio(new RepositorioMemoria<>(Lote::getCodigo), productores);
        despachos = new DespachoServicio(new RepositorioMemoria<>(Despacho::getId), lotes);
        trazabilidad = new TrazabilidadServicio(lotes, despachos);
        reportes = new ReporteServicio(lotes);

        productores.registrar("40125678", "Carlos Ruiz Chunga", "Tambogrande");
        productores.registrar("41236789", "María Elena Zapata", "Querecotillo");
        productores.registrar("42347890", "José Atoche Ramírez", "Marcavelica");
        lotes.registrarMango("MG001", "40125678", LocalDate.of(2026, 11, 5), 1850, false, VariedadMango.KENT);
        lotes.registrarMango("MG002", "40125678", LocalDate.of(2026, 11, 8), 1200, false, VariedadMango.TOMMY_ATKINS);
        lotes.registrarLimon("LM001", "42347890", LocalDate.of(2026, 11, 6), 2500, false, CalibreLimon.GRANDE);
        lotes.registrarBanano("BN001", "41236789", LocalDate.of(2026, 11, 7), 3200, true, 3);
        lotes.registrarBanano("BN002", "41236789", LocalDate.of(2026, 11, 9), 900, true, 5);
    }

    private interface Condicion {
        boolean evaluar() throws Exception;
    }

    private static boolean igual(double a, double b) {
        return Math.abs(a - b) < 0.005;
    }

    private static void comprobar(String codigo, String descripcion, Condicion condicion) {
        boolean ok;
        try {
            ok = condicion.evaluar();
        } catch (Exception e) {
            ok = false;
            descripcion += " [excepción inesperada: " + e + "]";
        }
        registrar(codigo, descripcion, ok);
    }

    private static void esperaError(String codigo, String descripcion,
                                    Class<? extends Exception> esperada, Accion accion) {
        boolean ok;
        try {
            accion.ejecutar();
            ok = false;
        } catch (Exception e) {
            ok = esperada.isInstance(e);
            if (!ok) {
                descripcion += " [lanzó " + e.getClass().getSimpleName() + "]";
            }
        }
        registrar(codigo, descripcion, ok);
    }

    private static void registrar(String codigo, String descripcion, boolean ok) {
        total++;
        if (!ok) {
            fallidas++;
        }
        System.out.println(codigo + " | " + descripcion + " | " + (ok ? "Aprobado" : "FALLÓ"));
    }
}
