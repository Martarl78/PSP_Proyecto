# Memoria Tecnica - GMM-Java (Gestor Multiproceso Multiplataforma)

**Asignatura:** Programacion de Servicios y Procesos (UD01_PROYECTO)  
**Proyecto:** GMM-Java (Gestor Multiproceso Multiplataforma)  

---

## Indice
1. Descripcion del problema y objetivos
2. Arquitectura y organizacion de clases
3. Descripcion de los siete modulos
4. Explicacion de las decisiones tecnicas
5. Pruebas realizadas y resultados
6. Comparativa de ejecucion en Windows y Linux
7. Resultados de los ejercicios de planificacion
8. Incidencias encontradas y soluciones aplicadas
9. Conclusiones personales y posibles mejoras

---

## 1. Descripcion del problema y objetivos
Una empresa de desarrollo necesita una herramienta de consola capaz de controlar la ejecucion de programas externos, supervisar su ciclo de vida, gestionar flujos de entrada/salida y errores, y distribuir trabajo entre subprocesos tanto en equipos Windows como Linux sin modificar el codigo fuente. Ademas, requiere una herramienta didactica para analizar paralelismo mediante las condiciones de Bernstein y comparar algoritmos clasicos de planificacion de CPU.

## 2. Arquitectura y organizacion de clases
El proyecto sigue una arquitectura Maven estandar con separacion estricta entre interfaz de consola (`*View` y `ConsolaUI`), servicios de logica (`*Service`, `ProcesoEjecutor`, `Lanzador`) y modelos de datos (`InfoEntorno`, `RegistroEjecucion`, `TareaBernstein`, `ProcesoPlanificable`).
- `es.ilerna.psp.gmm.Main`: punto de entrada, menu principal y visor de registros.
- `es.ilerna.psp.gmm.entorno`: deteccion de plataforma y monitorizacion del sistema/JVM.
- `es.ilerna.psp.gmm.procesos`: ejecutor reutilizable `ProcesoEjecutor`, comandos multiplataforma y ciclo de vida.
- `es.ilerna.psp.gmm.comunicacion`: captura, combinacion, redireccion a fichero y comunicacion bidireccional.
- `es.ilerna.psp.gmm.worker`: procesos secundarios (`TareaAuxiliar`, `EcoLector`, `ProcesadorFichero`) y coordinador `Lanzador`.
- `es.ilerna.psp.gmm.bernstein`: analisis de dependencias RAW, WAR, WAW, matriz y grafo textual.
- `es.ilerna.psp.gmm.planificacion`: motor de simulacion de 6 algoritmos de CPU y banco de pruebas.
- `es.ilerna.psp.gmm.util`: `ConsolaUI`, `ValidadorRutas` y `RegistroHistorico`.

## 3. Descripcion de los siete modulos
- **Modulo 01 (Entorno):** consulta `System.getProperty()`, `Runtime.getRuntime()` y `ProcessBuilder.environment()`, advirtiendo que la memoria reportada pertenece al heap de la JVM y detectando Windows/Linux/Otro.
- **Modulo 02 (Ejecutor multiplataforma):** traduce operaciones logicas en comandos nativos (`cmd.exe /c dir` vs `ls -la`, `ipconfig` vs `ip addr`, `hostname`, `java -version`, clase auxiliar) usando listas de argumentos y `ProcessBuilder.directory()`.
- **Modulo 03 (Ciclo de vida):** ejecuta una bateria de 6 casos combinando `waitFor()`, `waitFor(timeout, SECONDS)`, comprobacion con `!isAlive()` previa a `exitValue()` y cancelacion escalonada (`destroy()` -> `destroyForcibly()`).
- **Modulo 04 (Flujos y logs):** cubre lectura de `stdout` y `stderr`, `redirectErrorStream(true)`, escritura en fichero (sobrescritura, `appendTo` y errores separados), pipe padre-hijo con `EcoLector` via `PrintWriter` y `inheritIO()`.
- **Modulo 05 (Procesamiento paralelo):** `Lanzador` inicia 5 procesos `ProcesadorFichero` (vocales `A, E, I, O, U`) en UTF-8 en modo secuencial y concurrente midiendo con `System.nanoTime()`, generando `Resultado_<VOCAL>.txt` y `Errores_<VOCAL>.txt`.
- **Modulo 06 (Bernstein):** comprueba `E(Pi)∩L(Pj)=∅`, `L(Pi)∩E(Pj)=∅` y `E(Pi)∩E(Pj)=∅` sobre tareas, genera matriz de compatibilidad y grafo textual, y detalla las limitaciones de un modelo estatico.
- **Modulo 07 (Planificacion de CPU):** simula FCFS, SJF, SRTF, Round Robin, Prioridades sin y con expropiacion, genera diagrama de Gantt con eventos e inactividad, calcula retorno/espera/primera respuesta y ejecuta las 8 pruebas oficiales mas 2 propias.

## 4. Explicacion de las decisiones tecnicas
- **Lectura asincrona de flujos:** en `ProcesoEjecutor` se leen `stdout` y `stderr` con `CompletableFuture` para evitar interbloqueos cuando un proceso genera mucha salida.
- **Localizacion del binario Java:** `ValidadorRutas.obtenerEjecutableJava()` resuelve `java.home/bin/java(.exe)` para evitar depender de la variable `PATH`.
- **Codificacion UTF-8 uniforme:** todas las lecturas y escrituras de ficheros, consolas y flujos usan `StandardCharsets.UTF_8`.
- **Regla de desempate determinista en planificacion:** orden por tiempo de llegada y, en igualdad, por identificador; en Round Robin, las llegadas en el instante de fin de quantum se encolan antes que el proceso que consumio su quantum.

## 5. Pruebas realizadas y resultados
Las pruebas automatizadas de los servicios (`AnalizadorBernsteinServiceTest`, `SimuladorPlanificacionServiceTest`, `ProcesadorFicheroTest`) y la verificacion integral en ejecucion real se almacenan en la carpeta `evidencias/` y `resultados/`.

## 6. Comparativa de ejecucion en Windows y Linux
| Aspecto | Windows | Linux |
| :--- | :--- | :--- |
| Listado de archivos | `cmd.exe /c dir` | `ls -la` |
| Informacion de red | `ipconfig` | `ip addr` (alternativas `ifconfig` / `hostname -I`) |
| Variables de entorno tipicas | `TEMP`, `TMP`, `PATH` | `HOME`, `PATH` |
| Ejecutable Java hijo | `<java.home>\bin\java.exe` | `<java.home>/bin/java` |
| Separador de classpath | `;` (`File.pathSeparator`) | `:` (`File.pathSeparator`) |

## 7. Resultados de los ejercicios de planificacion
Los 10 casos del banco de pruebas (01-08 oficiales + 09 CPU inactiva + 10 llegadas simultaneas) se encuentran ejecutados y documentados integramente en `evidencias/planificacion_banco_pruebas.txt`, incluyendo diagramas de Gantt, metricas por proceso, medias y comparativas FCFS vs SJF.

## 8. Incidencias encontradas y soluciones aplicadas
- **Bloqueo potencial de buffers en procesos:** resuelto drenando `InputStream` y `ErrorStream` concurrentemente antes de consolidar la salida.
- **Sensibilidad de mayusculas en variables de entorno en Windows (`Path` vs `PATH`):** resuelto con busqueda insensible a mayusculas sobre el mapa de `ProcessBuilder.environment()`.
- **Conflictos en el instante exacto de fin de quantum en Round Robin:** resuelto procesando primero las llegadas en `t` y reencolando despues el proceso saliente.

## 9. Conclusiones personales y posibles mejoras
El desarrollo modular de GMM-Java consolida el manejo practico de `ProcessBuilder`, sincronizacion entre procesos, control de flujos y planificacion de CPU. Como mejoras futuras se podria anadir exportacion grafica de diagramas de Gantt en HTML/SVG y soporte de politicas con envejecimiento (*aging*) para mitigar inanicion en colas de prioridad.
