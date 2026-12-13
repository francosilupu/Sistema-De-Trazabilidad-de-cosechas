# TF_EquipoNN - Entrega final (Hito 4)

Sistema de trazabilidad de cosechas para una cooperativa agraria de Piura (Java, consola, MySQL con JDBC).

## Requisitos
- JDK 17 o superior y Apache NetBeans.
- MySQL 8.x en funcionamiento.
- Conector JDBC `mysql-connector-j` (se agrega a la carpeta `lib/`; ver `lib/LEEME.txt`).

## Puesta en marcha
1. Descomprimir el .ZIP y abrir la carpeta `TF_EquipoNN` en NetBeans (Archivo > Abrir proyecto).
2. En MySQL, ejecutar `database/script_cooperativa.sql` (crea la base `cooperativa_agraria` y sus tablas).
3. Editar `db.properties` con el usuario y la clave de su MySQL.
4. Agregar el `.jar` del conector a Libraries del proyecto.
5. Ejecutar con F6 (clase principal: `app.Main`).

La primera vez, con la base vacía, el programa carga 3 productores y 5 lotes de ejemplo. Si no hay
conexión con MySQL, avisa y trabaja en memoria (los datos no se conservan al salir).

Si las tildes se ven mal en la ventana de salida, agregar `-Dfile.encoding=UTF-8` en
Propiedades del proyecto > Ejecutar > VM Options.

## Estructura
- `src/app`: Main (punto de entrada).
- `src/vista`: MenuConsola.
- `src/servicio`: ProductorServicio, LoteServicio, DespachoServicio, TrazabilidadServicio, ReporteServicio.
- `src/repositorio`: Repositorio, RepositorioMemoria, RepositorioProductorJDBC, RepositorioLoteJDBC,
  RepositorioDespachoJDBC, ConexionBD, MapeadorLote.
- `src/modelo`: Productor, Lote (abstracta), LoteMango, LoteLimon, LoteBanano, Despacho, Trazabilidad y enumerados.
- `src/excepciones`: CooperativaException y sus cuatro excepciones propias.
- `database/script_cooperativa.sql`: base de datos MySQL.
- `test/pruebas/PruebasSistema.java`: 45 pruebas automáticas (clic derecho > Run File; no requieren MySQL).
- `docs/`: diagramas del informe.

## Menú
1 Registrar productor · 2 Listar productores · 3 Registrar lote · 4 Listar lotes · 5 Buscar lotes por producto ·
6 Ver valor estimado · 7 Registrar despacho · 8 Consultar trazabilidad · 9 Reportes · 0 Salir
