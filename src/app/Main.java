package app;

import excepciones.CooperativaException;
import excepciones.ErrorPersistenciaException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Scanner;
import modelo.CalibreLimon;
import modelo.Despacho;
import modelo.Lote;
import modelo.Productor;
import modelo.VariedadMango;
import repositorio.ConexionBD;
import repositorio.Repositorio;
import repositorio.RepositorioDespachoJDBC;
import repositorio.RepositorioLoteJDBC;
import repositorio.RepositorioMemoria;
import repositorio.RepositorioProductorJDBC;
import servicio.DespachoServicio;
import servicio.LoteServicio;
import servicio.ProductorServicio;
import servicio.ReporteServicio;
import servicio.TrazabilidadServicio;
import vista.MenuConsola;

/**
 * Punto de entrada de la aplicación. Conecta con la base de datos MySQL, crea
 * los repositorios, los servicios y el menú, y carga datos de ejemplo la primera
 * vez (cuando la base de datos está vacía). Si no hay conexión con MySQL, avisa
 * y trabaja en memoria para que el programa siga siendo utilizable.
 */
public class Main {

    /**
     * @param args argumentos de la línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        // Fuerza UTF-8 para que las tildes se vean bien en la consola de NetBeans.
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        Repositorio<Productor, String> repoProductores;
        Repositorio<Lote, String> repoLotes;
        Repositorio<Despacho, Integer> repoDespachos;
        try {
            ConexionBD.verificarEsquema();
            repoProductores = new RepositorioProductorJDBC();
            repoLotes = new RepositorioLoteJDBC();
            repoDespachos = new RepositorioDespachoJDBC();
        } catch (ErrorPersistenciaException e) {
            System.out.println("[Aviso] " + e.getMessage());
            System.out.println("[Aviso] Se trabajará en memoria: los datos de esta sesión no se conservarán al salir.");
            repoProductores = new RepositorioMemoria<>(Productor::getDni);
            repoLotes = new RepositorioMemoria<>(Lote::getCodigo);
            repoDespachos = new RepositorioMemoria<>(Despacho::getId);
        }

        ProductorServicio productorServicio = new ProductorServicio(repoProductores);
        LoteServicio loteServicio = new LoteServicio(repoLotes, productorServicio);
        DespachoServicio despachoServicio = new DespachoServicio(repoDespachos, loteServicio);
        TrazabilidadServicio trazabilidadServicio = new TrazabilidadServicio(loteServicio, despachoServicio);
        ReporteServicio reporteServicio = new ReporteServicio(loteServicio);

        cargarDatosDeEjemplo(productorServicio, loteServicio);

        Scanner entrada = new Scanner(System.in, StandardCharsets.UTF_8);
        new MenuConsola(entrada, productorServicio, loteServicio, despachoServicio,
                trazabilidadServicio, reporteServicio).iniciar();
        entrada.close();
        ConexionBD.cerrar();
    }

    /** Registra tres productores y cinco lotes de ejemplo, solo si todavía no hay productores. */
    private static void cargarDatosDeEjemplo(ProductorServicio productores, LoteServicio lotes) {
        try {
            if (!productores.listarPorNombre().isEmpty()) {
                return;
            }
            productores.registrar("40125678", "Carlos Ruiz Chunga", "Tambogrande");
            productores.registrar("41236789", "María Elena Zapata", "Querecotillo");
            productores.registrar("42347890", "José Atoche Ramírez", "Marcavelica");

            lotes.registrarMango("MG001", "40125678", LocalDate.of(2026, 11, 5), 1850, false, VariedadMango.KENT);
            lotes.registrarMango("MG002", "40125678", LocalDate.of(2026, 11, 8), 1200, false, VariedadMango.TOMMY_ATKINS);
            lotes.registrarLimon("LM001", "42347890", LocalDate.of(2026, 11, 6), 2500, false, CalibreLimon.GRANDE);
            lotes.registrarBanano("BN001", "41236789", LocalDate.of(2026, 11, 7), 3200, true, 3);
            lotes.registrarBanano("BN002", "41236789", LocalDate.of(2026, 11, 9), 900, true, 5);
        } catch (CooperativaException e) {
            System.out.println("[Aviso] No se pudieron cargar los datos de ejemplo: " + e.getMessage());
        }
    }
}
