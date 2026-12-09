# Simulador concurrente: Gasolinera

Proyecto final de Programación concurrente (corte 03). Simula una gasolinera en la que **autos**,
**despachadores** y **pipas** se ejecutan cada uno en su propio hilo y compiten por recursos de
capacidad limitada: las bombas, los lugares de la fila y el combustible del tanque.

![Pipa descargando con acceso exclusivo al tanque](img/04-descarga-exclusiva.png)

- **Hilos:** un hilo virtual por actor (`Executors.newThreadPerTaskExecutor(Thread.ofVirtual()...)`).
- **Semáforos:** bombas (N permisos) y lugares de la fila (L permisos, `tryAcquire`).
- **Monitores:** zona de servicio (barbero dormilón) y tanque (lectores-escritores + productor-consumidor),
  con `ReentrantLock` y `Condition`; control de pausa con `synchronized` + `wait/notifyAll`.
- **Arquitectura:** MVVM con patrón Observer del modelo al ViewModel y *bindings* de JavaFX hacia la vista FXGL.

## Requisitos

| Herramienta | Versión |
|---|---|
| JDK | **25** (FXGL 25.0.1 está compilado para Java 25) |
| Maven | 3.9 o superior, **o** usar el Maven Wrapper incluido (`mvnw`), que lo descarga solo |

Comprueba tu JDK con `java -version`. Si Maven usa otro JDK, apunta `JAVA_HOME` a la instalación de Java 25.

## Compilar y ejecutar (un solo comando)

Con Maven instalado:

```bash
mvn javafx:run
```

Sin Maven, con el wrapper (Linux / macOS):

```bash
./mvnw javafx:run
```

Sin Maven, con el wrapper (Windows, en PowerShell o CMD):

```powershell
.\mvnw.cmd javafx:run
```

`javafx:run` compila el proyecto y abre el simulador.

## Parámetros

Se capturan en la pantalla de configuración antes de iniciar. El ViewModel valida cada valor y el botón
**Iniciar** permanece deshabilitado mientras haya errores.

| Parámetro | Por defecto | Validación |
|---|---|---|
| Autos a generar | 40 | 1 a 500 |
| Despachadores | 3 | 1 a 8 |
| Pipas | 2 | 1 a 3 |
| Bombas | 4 | 1 a 6 |
| Lugares en la fila | 8 | 1 a 12 |
| Capacidad del tanque (L) | 600 | > 0 |
| Nivel inicial (L) | 300 | entre 0 y la capacidad |
| Umbral para llamar pipa (L) | 150 | menor que la capacidad y **≥ litros máximos por auto** |
| Litros por pipa | 400 | > 0 |
| Litros mínimos / máximos por auto | 20 / 50 | > 0, máximo ≥ mínimo |
| Tiempo entre llegadas (s) | 1.5 | > 0 |
| Tiempo de despacho (s) | 5 | > 0 |
| Tiempo de descarga de la pipa (s) | 6 | > 0 |
| Tiempo de viaje de la pipa (s) | 4 | > 0 |

Los tiempos son promedios en segundos simulados: cada valor real varía entre 50 % y 150 % del promedio.
La regla del umbral evita que un despachador espere combustible para siempre.

## Controles

| Control | Efecto |
|---|---|
| **Iniciar simulación** | Crea el modelo con los parámetros y arranca los hilos. |
| **Pausar / Reanudar** | Todos los hilos se detienen en un punto seguro (`ControlSimulacion.puntoSeguro()`) y continúan sin perder su estado. No se usa `Thread.suspend()`. |
| **Velocidad 0.5× · 1× · 2× · 4×** | Cambia en vivo el factor de escala de los tiempos. |
| **Detener** | Baja la bandera `volatile`, interrumpe a los actores (`shutdownNow`) y espera a que terminen (`awaitTermination`). |
| Cerrar la ventana | Hace lo mismo que Detener antes de salir (`GasolineraApp.onExit`). |

Al terminar (porque pasaron todos los autos o porque se detuvo) aparece el resumen con las estadísticas.

## Arquitectura

```
src/main/java/gasolinera/
├── app/         Main y GasolineraApp: arranque y raíz de composición
├── model/       Simulación, configuración, control, estadísticas (sin JavaFX ni FXGL)
│   ├── actores/   Auto, Despachador, Pipa (Runnable, un hilo cada uno) y sus estados
│   ├── recursos/  Bombas, FilaEntrada (semáforos) · ZonaServicio, Tanque (monitores)
│   └── eventos/   SimulacionListener, PublicadorEventos, EventoSimulacion (Observer)
├── viewmodel/   SimulacionViewModel: propiedades observables y comandos (sin FXGL ni javafx.scene)
└── view/        FXGL: entidades, componentes de movimiento y paneles de JavaFX
```

Las dependencias apuntan hacia el modelo: `view → viewmodel → model`. El modelo publica eventos desde los
hilos de los actores; el ViewModel los pasa al hilo de JavaFX con un `Executor` inyectado
(`Platform::runLater` en la aplicación, ejecución directa en las pruebas).

## Mapa de sincronización

| Recurso | Mecanismo | Actores | Problema que resuelve |
|---|---|---|---|
| Bombas (N) | `Semaphore(N, true)` | Autos | Capacidad limitada |
| Lugares de la fila (L) | `Semaphore(L, true)` con `tryAcquire` | Autos | Sala de espera limitada: si está llena, el auto se va |
| Zona de servicio | Monitor `ReentrantLock` + `hayAutos`, `servicioTerminado` | Autos, despachadores | Barbero dormilón |
| Tanque (C litros) | Monitor `ReentrantLock` + `puedeDespachar`, `puedeDescargar`, `nivelBajo` | Despachadores, pipas | Lectores-escritores con preferencia a la pipa + productor-consumidor |
| Control de la corrida | Monitor `synchronized` + `wait/notifyAll` | Todos | Pausa en un punto seguro (control, no dominio) |
