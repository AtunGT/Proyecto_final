package gasolinera.model.recursos;

import gasolinera.model.eventos.EventoSimulacion;
import gasolinera.model.eventos.PublicadorEventos;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.DoubleAdder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TanqueTest {

    private static Tanque tanque(double capacidad, double inicial, double umbral) {
        return new Tanque(capacidad, inicial, umbral, new PublicadorEventos(), () -> 0);
    }

    @Test
    void elDespachadorEsperaSiNoAlcanzaYContinuaTrasLaDescarga() throws Exception {
        Tanque tanque = tanque(100, 10, 50);
        CountDownLatch despacho = new CountDownLatch(1);

        Thread despachador = Thread.ofVirtual().start(() -> {
            try {
                tanque.iniciarDespacho(30);
                despacho.countDown();
                tanque.terminarDespacho();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        assertFalse(despacho.await(100, TimeUnit.MILLISECONDS), "Con 10 L no puede despachar 30 L");
        tanque.esperarLlamado();
        tanque.iniciarDescarga();
        tanque.terminarDescarga(80);
        tanque.liberarLlamado();

        assertTrue(despacho.await(1, TimeUnit.SECONDS), "Tras la descarga debió despachar");
        despachador.join();
        assertEquals(60, tanque.nivel(), 1e-9);
    }

    @Test
    void conLaPipaEnTurnoNoIniciaNingunDespachoNuevo() throws Exception {
        Tanque tanque = tanque(100, 40, 50);
        tanque.iniciarDespacho(10);
        tanque.esperarLlamado();

        CountDownLatch pipaDescargando = new CountDownLatch(1);
        Thread pipa = Thread.ofVirtual().start(() -> {
            try {
                tanque.iniciarDescarga();
                pipaDescargando.countDown();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread.sleep(100);
        assertTrue(tanque.isPipaEnTurno());
        assertFalse(pipaDescargando.await(50, TimeUnit.MILLISECONDS), "Debe esperar al despacho en curso");
        assertFalse(tanque.intentarIniciarDespacho(5), "Preferencia a la pipa: no entra un despacho nuevo");

        tanque.terminarDespacho();
        assertTrue(pipaDescargando.await(1, TimeUnit.SECONDS), "Al terminar el despacho, la pipa descarga");
        assertEquals(0, tanque.despachosActivos());
        pipa.join();

        tanque.terminarDescarga(50);
        tanque.liberarLlamado();
        assertTrue(tanque.intentarIniciarDespacho(5), "Terminada la descarga se puede despachar");
        tanque.terminarDespacho();
    }

    @Test
    void laPipaNoEsLlamadaMientrasElNivelEsteSobreElUmbral() throws Exception {
        Tanque tanque = tanque(100, 90, 50);
        CountDownLatch llamada = new CountDownLatch(1);
        Thread pipa = Thread.ofVirtual().start(() -> {
            try {
                tanque.esperarLlamado();
                llamada.countDown();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        assertFalse(llamada.await(100, TimeUnit.MILLISECONDS));
        tanque.iniciarDespacho(45);
        tanque.terminarDespacho();
        assertTrue(llamada.await(1, TimeUnit.SECONDS));
        pipa.join();
    }

    @Test
    void conMuchosHilosNoHayNivelNegativoNiLitrosPerdidosYLaDescargaEsExclusiva() throws Exception {
        double capacidad = 500;
        double inicial = 200;
        DoubleAdder consumidos = new DoubleAdder();
        DoubleAdder cargados = new DoubleAdder();
        AtomicInteger despachandoAhora = new AtomicInteger();
        AtomicInteger violacionesExclusion = new AtomicInteger();
        AtomicInteger nivelesInvalidos = new AtomicInteger();
        AtomicBoolean seguir = new AtomicBoolean(true);

        PublicadorEventos pub = new PublicadorEventos();
        pub.agregar(e -> {
            if (e instanceof EventoSimulacion.NivelTanqueCambio n && (n.nivel() < 0 || n.nivel() > capacidad)) {
                nivelesInvalidos.incrementAndGet();
            }
        });
        Tanque tanque = new Tanque(capacidad, inicial, 100, pub, () -> 0);

        try (ExecutorService hilos = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int d = 0; d < 6; d++) {
                hilos.submit(() -> {
                    for (int i = 0; i < 100; i++) {
                        tanque.iniciarDespacho(30);
                        try {
                            despachandoAhora.incrementAndGet();
                            consumidos.add(30);
                            Thread.sleep(1);
                            despachandoAhora.decrementAndGet();
                        } finally {
                            tanque.terminarDespacho();
                        }
                    }
                    return null;
                });
            }
            for (int p = 0; p < 2; p++) {
                hilos.submit(() -> {
                    while (seguir.get()) {
                        tanque.esperarLlamado();
                        try {
                            tanque.iniciarDescarga();
                            double c = 0;
                            try {
                                for (int k = 0; k < 3; k++) {
                                    if (despachandoAhora.get() != 0) {
                                        violacionesExclusion.incrementAndGet();
                                    }
                                    Thread.sleep(1);
                                }
                            } finally {
                                c = tanque.terminarDescarga(300);
                            }
                            cargados.add(c);
                        } finally {
                            tanque.liberarLlamado();
                        }
                    }
                    return null;
                });
            }
            hilos.submit(() -> {
                while (consumidos.sum() < 6 * 100 * 30) {
                    Thread.sleep(5);
                }
                seguir.set(false);
                return null;
            });
            hilos.shutdown();
            boolean terminaron = false;
            long limite = System.currentTimeMillis() + 15_000;
            while (!terminaron && System.currentTimeMillis() < limite) {
                terminaron = hilos.awaitTermination(100, TimeUnit.MILLISECONDS);
                if (!seguir.get()) {
                    hilos.shutdownNow();
                }
            }
            assertTrue(terminaron, "Interbloqueo: los hilos no terminaron");
        }

        assertEquals(0, violacionesExclusion.get(), "Hubo despachos durante una descarga");
        assertEquals(0, nivelesInvalidos.get());
        assertEquals(inicial - consumidos.sum() + cargados.sum(), tanque.nivel(), 1e-6,
                "Se perdieron o duplicaron litros");
        assertTrue(tanque.nivel() >= 0);
    }
}
