package gasolinera.model.recursos;

import gasolinera.model.recursos.ZonaServicio.Solicitud;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ZonaServicioTest {

    @Test
    void elDespachadorDuermeSinAutosYDespiertaCuandoLlegaUno() throws Exception {
        ZonaServicio zona = new ZonaServicio();
        AtomicReference<Solicitud> tomada = new AtomicReference<>();

        Thread despachador = Thread.ofVirtual().start(() -> {
            try {
                Solicitud s = zona.esperarAuto();
                tomada.set(s);
                zona.terminarServicio(s);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread.sleep(100);
        assertNull(tomada.get(), "Sin autos, el despachador debe seguir dormido");

        zona.solicitarServicio(new Solicitud(7, 0, 30));
        despachador.join(1000);
        assertNotNull(tomada.get());
        assertEquals(7, tomada.get().autoId());
    }

    @Test
    void cadaAutoSeAtiendeExactamenteUnaVez() throws Exception {
        ZonaServicio zona = new ZonaServicio();
        int numAutos = 200;
        int numDespachadores = 4;
        ConcurrentHashMap<Integer, AtomicInteger> atenciones = new ConcurrentHashMap<>();
        List<Thread> despachadores = new CopyOnWriteArrayList<>();

        for (int d = 0; d < numDespachadores; d++) {
            despachadores.add(Thread.ofVirtual().start(() -> {
                try {
                    while (true) {
                        Solicitud s = zona.esperarAuto();
                        atenciones.computeIfAbsent(s.autoId(), k -> new AtomicInteger()).incrementAndGet();
                        zona.terminarServicio(s);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }));
        }

        try (ExecutorService autos = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<?>> futuros = new CopyOnWriteArrayList<>();
            for (int i = 0; i < numAutos; i++) {
                int id = i;
                futuros.add(autos.submit(() -> {
                    zona.solicitarServicio(new Solicitud(id, id % 4, 20));
                    return null;
                }));
            }
            for (Future<?> f : futuros) {
                f.get(5, TimeUnit.SECONDS);
            }
        }
        despachadores.forEach(Thread::interrupt);

        assertEquals(numAutos, atenciones.size(), "Algún auto no fue atendido");
        assertTrue(atenciones.values().stream().allMatch(c -> c.get() == 1), "Algún auto se atendió dos veces");
        assertEquals(0, zona.pendientes());
    }
}
