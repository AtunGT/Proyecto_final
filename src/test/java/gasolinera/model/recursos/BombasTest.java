package gasolinera.model.recursos;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BombasTest {

    @Test
    void nuncaHayMasAutosQueBombasNiDosAutosEnLaMismaBomba() throws Exception {
        int numBombas = 3;
        int numAutos = 30;
        Bombas bombas = new Bombas(numBombas);
        AtomicInteger dentro = new AtomicInteger();
        AtomicInteger maximo = new AtomicInteger();
        AtomicIntegerArray ocupada = new AtomicIntegerArray(numBombas);
        AtomicInteger choques = new AtomicInteger();
        CountDownLatch salida = new CountDownLatch(1);

        try (ExecutorService hilos = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < numAutos; i++) {
                hilos.submit(() -> {
                    salida.await();
                    int bomba = bombas.ocupar();
                    try {
                        if (ocupada.getAndSet(bomba, 1) != 0) {
                            choques.incrementAndGet();
                        }
                        maximo.accumulateAndGet(dentro.incrementAndGet(), Math::max);
                        Thread.sleep(5);
                        dentro.decrementAndGet();
                        ocupada.set(bomba, 0);
                    } finally {
                        bombas.liberar(bomba);
                    }
                    return null;
                });
            }
            salida.countDown();
        }

        assertTrue(maximo.get() <= numBombas, "Hubo más autos que bombas: " + maximo.get());
        assertEquals(numBombas, maximo.get(), "Con 30 autos las 3 bombas deberían llenarse");
        assertEquals(0, choques.get(), "Dos autos ocuparon la misma bomba");
        assertEquals(numBombas, bombas.disponibles(), "Quedaron permisos de más o de menos");
    }

    @Test
    void unAutoEsperaHastaQueSeLibereUnaBomba() throws Exception {
        Bombas bombas = new Bombas(1);
        int primera = bombas.ocupar();
        CountDownLatch obtuvo = new CountDownLatch(1);

        Thread segundo = Thread.ofVirtual().start(() -> {
            try {
                int b = bombas.ocupar();
                obtuvo.countDown();
                bombas.liberar(b);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        assertTrue(!obtuvo.await(100, TimeUnit.MILLISECONDS), "No debió obtener bomba aún");
        bombas.liberar(primera);
        assertTrue(obtuvo.await(1, TimeUnit.SECONDS), "Debió obtener la bomba liberada");
        segundo.join();
    }
}
