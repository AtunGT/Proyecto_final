package gasolinera.model;

import gasolinera.model.actores.Auto;
import gasolinera.model.actores.Despachador;
import gasolinera.model.actores.Pipa;
import gasolinera.model.eventos.EventoSimulacion.SimulacionIniciada;
import gasolinera.model.eventos.EventoSimulacion.SimulacionTerminada;
import gasolinera.model.eventos.SimulacionListener;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Simulacion implements MotorSimulacion {

    private static final Logger LOG = Logger.getLogger(Simulacion.class.getName());
    private static final long ESPERA_TERMINACION_SEG = 5;

    private final EntornoSimulacion entorno;
    private final AtomicReference<EstadoSimulacion> estado = new AtomicReference<>(EstadoSimulacion.LISTA);
    private final Object candadoFin = new Object();

    private volatile ExecutorService hilosActores;
    private volatile Thread generador;
    private volatile ResumenEstadisticas resumen;

    public Simulacion(ConfiguracionSimulacion config) {
        List<String> errores = config.validar();
        if (!errores.isEmpty()) {
            throw new IllegalArgumentException(String.join(" ", errores));
        }
        this.entorno = EntornoSimulacion.crear(config);
    }

    @Override
    public void agregarListener(SimulacionListener listener) {
        entorno.publicador().agregar(listener);
    }

    @Override
    public void iniciar() {
        if (!estado.compareAndSet(EstadoSimulacion.LISTA, EstadoSimulacion.EJECUTANDO)) {
            throw new IllegalStateException("La simulación ya fue iniciada");
        }
        ConfiguracionSimulacion config = entorno.config();
        hilosActores = Executors.newThreadPerTaskExecutor(Thread.ofVirtual().name("actor-", 1).factory());
        entorno.publicar(new SimulacionIniciada(entorno.ahora(), config));

        for (int i = 1; i <= config.numDespachadores(); i++) {
            hilosActores.submit(new Despachador(i, entorno));
        }
        for (int i = 1; i <= config.numPipas(); i++) {
            hilosActores.submit(new Pipa(i, entorno));
        }
        generador = Thread.ofPlatform().name("generador-autos").start(this::generarAutos);
    }

    private void generarAutos() {
        List<Future<?>> autos = new ArrayList<>();
        try {
            for (int i = 1; i <= entorno.config().numAutos(); i++) {
                if (i > 1) {
                    entorno.control().dormir(Azar.variar(entorno.config().tiempoEntreLlegadas()));
                }
                autos.add(hilosActores.submit(new Auto(i, entorno)));
            }
            for (Future<?> auto : autos) {
                auto.get();
            }
            finalizar();
        } catch (InterruptedException | RejectedExecutionException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
            LOG.log(Level.SEVERE, "Un auto terminó con error", e.getCause());
            finalizar();
        }
    }

    @Override
    public void pausar() {
        if (estado.compareAndSet(EstadoSimulacion.EJECUTANDO, EstadoSimulacion.PAUSADA)) {
            entorno.control().pausar();
        }
    }

    @Override
    public void reanudar() {
        if (estado.compareAndSet(EstadoSimulacion.PAUSADA, EstadoSimulacion.EJECUTANDO)) {
            entorno.control().reanudar();
        }
    }

    @Override
    public void setVelocidad(double factor) {
        entorno.control().setVelocidad(factor);
    }

    @Override
    public void detener() {
        Thread hiloGenerador = generador;
        if (hiloGenerador != null && hiloGenerador != Thread.currentThread()) {
            hiloGenerador.interrupt();
        }
        finalizar();
        if (hiloGenerador != null && hiloGenerador != Thread.currentThread()) {
            try {
                hiloGenerador.join(TimeUnit.SECONDS.toMillis(ESPERA_TERMINACION_SEG));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        LOG.info(hilosTerminados() ? "Simulacion detenida: no queda ningun hilo vivo"
                : "Simulacion detenida, pero aun hay hilos vivos");
    }

    private void finalizar() {
        synchronized (candadoFin) {
            EstadoSimulacion previo = estado.get();
            if (previo == EstadoSimulacion.TERMINADA || previo == EstadoSimulacion.LISTA) {
                return;
            }
            estado.set(EstadoSimulacion.TERMINADA);
            entorno.control().detener();
            hilosActores.shutdownNow();
            try {
                boolean terminaron = hilosActores.awaitTermination(ESPERA_TERMINACION_SEG, TimeUnit.SECONDS);
                if (terminaron) {
                    LOG.info("Todos los hilos de los actores terminaron");
                } else {
                    LOG.warning("Algunos actores no terminaron a tiempo");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            double duracion = entorno.ahora();
            resumen = entorno.estadisticas().resumen(duracion, entorno.tanque().nivel());
            entorno.publicar(new SimulacionTerminada(duracion, resumen));
        }
    }

    public EstadoSimulacion estado() {
        return estado.get();
    }

    public ResumenEstadisticas resumen() {
        return resumen;
    }

    public boolean hilosTerminados() {
        ExecutorService hilos = hilosActores;
        Thread hiloGenerador = generador;
        return (hilos == null || hilos.isTerminated()) && (hiloGenerador == null || !hiloGenerador.isAlive());
    }
}
