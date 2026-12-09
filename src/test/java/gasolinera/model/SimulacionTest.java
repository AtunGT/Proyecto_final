package gasolinera.model;

import gasolinera.model.actores.EstadoAuto;
import gasolinera.model.eventos.EventoSimulacion;
import gasolinera.model.eventos.EventoSimulacion.AutoCambioEstado;
import gasolinera.model.eventos.EventoSimulacion.NivelTanqueCambio;
import gasolinera.model.eventos.EventoSimulacion.SimulacionTerminada;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimulacionTest {

    private static ConfiguracionSimulacion configRapida(int autos) {
        return new ConfiguracionSimulacion(autos, 3, 2, 2, 4,
                300, 120, 100, 200, 20, 50, 0.5, 2, 2, 1);
    }

    @Test
    void terminaSolaYCadaAutoQuedaAtendidoOPerdido() throws Exception {
        Simulacion sim = new Simulacion(configRapida(30));
        CountDownLatch fin = new CountDownLatch(1);
        AtomicReference<ResumenEstadisticas> resumen = new AtomicReference<>();
        AtomicInteger autosEnBombas = new AtomicInteger();
        AtomicInteger maxEnBombas = new AtomicInteger();
        AtomicInteger nivelesInvalidos = new AtomicInteger();

        sim.agregarListener(e -> {
            switch (e) {
                case AutoCambioEstado a when a.estado() == EstadoAuto.EN_BOMBA ->
                        maxEnBombas.accumulateAndGet(autosEnBombas.incrementAndGet(), Math::max);
                case AutoCambioEstado a when a.estado() == EstadoAuto.ATENDIDO -> autosEnBombas.decrementAndGet();
                case NivelTanqueCambio n when n.nivel() < 0 || n.nivel() > n.capacidad() ->
                        nivelesInvalidos.incrementAndGet();
                case SimulacionTerminada t -> {
                    resumen.set(t.resumen());
                    fin.countDown();
                }
                default -> { }
            }
        });

        sim.setVelocidad(25);
        sim.iniciar();
        assertTrue(fin.await(30, TimeUnit.SECONDS), "La simulación no terminó (¿interbloqueo?)");

        ResumenEstadisticas r = resumen.get();
        assertNotNull(r);
        assertEquals(30, r.autosLlegados());
        assertEquals(30, r.autosAtendidos() + r.autosPerdidos(), "Cada auto termina atendido o perdido");
        assertEquals(r.autosAtendidos(), r.despachos(), "Cada auto atendido tuvo un despacho");
        assertTrue(maxEnBombas.get() <= 2, "Más autos que bombas: " + maxEnBombas.get());
        assertEquals(0, nivelesInvalidos.get(), "Nivel del tanque fuera de rango");
        assertEquals(120 - r.litrosVendidos() + r.litrosDescargados(), r.nivelFinal(), 1e-6,
                "Los litros no cuadran");
        assertEquals(EstadoSimulacion.TERMINADA, sim.estado());
        assertTrue(sim.hilosTerminados(), "Quedaron hilos vivos");
    }

    @Test
    void detenerTerminaTodosLosHilosAunqueEsteEnPausa() throws Exception {
        Simulacion sim = new Simulacion(configRapida(200));
        sim.setVelocidad(4);
        sim.iniciar();
        Thread.sleep(300);
        sim.pausar();
        Thread.sleep(100);

        sim.detener();

        assertEquals(EstadoSimulacion.TERMINADA, sim.estado());
        assertTrue(sim.hilosTerminados(), "Quedaron hilos vivos tras detener");
        assertNotNull(sim.resumen());
    }

    @Test
    void enPausaNoOcurrenEventosDeLosActores() throws Exception {
        Simulacion sim = new Simulacion(configRapida(200));
        AtomicInteger eventos = new AtomicInteger();
        sim.agregarListener(e -> {
            if (!(e instanceof EventoSimulacion.SimulacionTerminada)) {
                eventos.incrementAndGet();
            }
        });
        sim.setVelocidad(10);
        sim.iniciar();
        Thread.sleep(300);

        sim.pausar();
        Thread.sleep(100);
        int enPausa = eventos.get();
        Thread.sleep(300);
        assertEquals(enPausa, eventos.get(), "Hubo actividad durante la pausa");

        sim.reanudar();
        Thread.sleep(300);
        assertTrue(eventos.get() > enPausa, "Al reanudar debe continuar");
        sim.detener();
        assertTrue(sim.hilosTerminados());
    }

    @Test
    void noSePuedeIniciarDosVecesNiConConfiguracionInvalida() {
        Simulacion sim = new Simulacion(configRapida(1));
        sim.iniciar();
        assertThrows(IllegalStateException.class, sim::iniciar);
        sim.detener();

        ConfiguracionSimulacion invalida = new ConfiguracionSimulacion(0, 0, 0, 0, 0,
                0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
        assertThrows(IllegalArgumentException.class, () -> new Simulacion(invalida));
    }
}
