package app;

import excepciones.CooperativaException;
import excepciones.ErrorPersistenciaException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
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

/**
 * Reúne los servicios de la aplicación ya conectados a su almacén de datos. Lo usan
 * tanto el menú de consola ({@link Main}) como la interfaz gráfica ({@link MainGUI}),
 * de modo que ambas vistas comparten exactamente la misma lógica del negocio.
 * Intenta conectar con MySQL; si no es posible, avisa y trabaja en memoria.
 */
public final class Contexto {

    /** Servicio de productores. */
    public final ProductorServicio productorServicio;
    /** Servicio de lotes. */
    public final LoteServicio loteServicio;
    /** Servicio de despachos. */
    public final DespachoServicio despachoServicio;
    /** Servicio de consulta de trazabilidad. */
    public final TrazabilidadServicio trazabilidadServicio;
    /** Servicio de reportes. */
    public final ReporteServicio reporteServicio;
    /** true si no hubo conexión con MySQL y los datos solo viven en memoria. */
    public final boolean enMemoria;
    /** Avisos generados al iniciar (por ejemplo, el motivo de no conectar con MySQL). */
    public final List<String> avisos;

    private Contexto(Repositorio<Productor, String> repoProductores, Repositorio<Lote, String> repoLotes,
                     Repositorio<Despacho, Integer> repoDespachos, boolean enMemoria, List<String> avisos) {
        this.productorServicio = new ProductorServicio(repoProductores);
        this.loteServicio = new LoteServicio(repoLotes, productorServicio);
        this.despachoServicio = new DespachoServicio(repoDespachos, loteServicio);
        this.trazabilidadServicio = new TrazabilidadServicio(loteServicio, despachoServicio);
        this.reporteServicio = new ReporteServicio(loteServicio);
        this.enMemoria = enMemoria;
        this.avisos = avisos;
    }

    /**
     * Crea el contexto: conecta con MySQL (o usa memoria) y, si no hay datos, carga
     * tres productores y cinco lotes de ejemplo.
     *
     * @return contexto listo para usar
     */
    public static Contexto crear() {
        List<String> avisos = new ArrayList<>();
        Contexto ctx;
        try {
            ConexionBD.verificarEsquema();
            ctx = new Contexto(new RepositorioProductorJDBC(), new RepositorioLoteJDBC(),
                    new RepositorioDespachoJDBC(), false, avisos);
        } catch (ErrorPersistenciaException e) {
            avisos.add("[Aviso] " + e.getMessage());
            avisos.add("[Aviso] Se trabajará en memoria: los datos de esta sesión no se conservarán al salir.");
            ctx = new Contexto(new RepositorioMemoria<>(Productor::getDni), new RepositorioMemoria<>(Lote::getCodigo),
                    new RepositorioMemoria<>(Despacho::getId), true, avisos);
        }
        ctx.cargarDatosDeEjemplo();
        return ctx;
    }

    /** Registra tres productores y cinco lotes de ejemplo, solo si todavía no hay productores. */
    private void cargarDatosDeEjemplo() {
        try {
            if (!productorServicio.listarPorNombre().isEmpty()) {
                return;
            }
            productorServicio.registrar("40125678", "Carlos Ruiz Chunga", "Tambogrande");
            productorServicio.registrar("41236789", "María Elena Zapata", "Querecotillo");
            productorServicio.registrar("42347890", "José Atoche Ramírez", "Marcavelica");

            loteServicio.registrarMango("MG001", "40125678", LocalDate.of(2026, 11, 5), 1850, false, VariedadMango.KENT);
            loteServicio.registrarMango("MG002", "40125678", LocalDate.of(2026, 11, 8), 1200, false, VariedadMango.TOMMY_ATKINS);
            loteServicio.registrarLimon("LM001", "42347890", LocalDate.of(2026, 11, 6), 2500, false, CalibreLimon.GRANDE);
            loteServicio.registrarBanano("BN001", "41236789", LocalDate.of(2026, 11, 7), 3200, true, 3);
            loteServicio.registrarBanano("BN002", "41236789", LocalDate.of(2026, 11, 9), 900, true, 5);
        } catch (CooperativaException e) {
            avisos.add("[Aviso] No se pudieron cargar los datos de ejemplo: " + e.getMessage());
        }
    }
}
