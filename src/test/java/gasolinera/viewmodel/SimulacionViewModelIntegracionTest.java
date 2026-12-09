package gasolinera.viewmodel;

import gasolinera.model.EstadoSimulacion;
import gasolinera.model.ResumenEstadisticas;
import gasolinera.model.Simulacion;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimulacionViewModelIntegracionTest {

    @Test
    void unaCorridaCompletaDejaContadoresConsistentesConElResumen() throws Exception {
        ExecutorService hiloUI = Executors.newSingleThreadExecutor(r -> new Thread(r, "hilo-ui-falso"));
        try {
            SimulacionViewModel vm = new SimulacionViewModel(Simulacion::new, hiloUI);
            enUI(hiloUI, () -> {
                vm.campoProperty(CampoConfiguracion.NUM_AUTOS).set("25");
                vm.campoProperty(CampoConfiguracion.TIEMPO_ENTRE_LLEGADAS).set("0.5");
                vm.campoProperty(CampoConfiguracion.TIEMPO_DESPACHO).set("2");
                vm.velocidadProperty().set(4.0);
                assertTrue(vm.iniciar());
                vm.velocidadProperty().set(30.0);
            });

            long limite = System.currentTimeMillis() + 30_000;
            while (enUI(hiloUI, vm::getEstado) != EstadoSimulacion.TERMINADA && System.currentTimeMillis() < limite) {
                Thread.sleep(50);
            }

            ResumenEstadisticas r = enUI(hiloUI, () -> vm.resumenProperty().get());
            assertNotNull(r, "La corrida no terminó");
            assertEquals(25, r.autosLlegados());
            assertEquals(r.autosAtendidos(), enUI(hiloUI, () -> vm.autosAtendidosProperty().get()).longValue());
            assertEquals(r.autosPerdidos(), enUI(hiloUI, () -> vm.autosPerdidosProperty().get()).longValue());
            assertEquals(r.litrosVendidos(), enUI(hiloUI, () -> vm.litrosVendidosProperty().get()), 1e-6);
            assertEquals(0, enUI(hiloUI, () -> vm.autosEnFilaBinding().get()).intValue());
            assertTrue(enUI(hiloUI, () -> vm.getBombas().stream().noneMatch(BombaViewModel::isOcupada)));
        } finally {
            hiloUI.shutdownNow();
        }
    }

    private static void enUI(ExecutorService hiloUI, Runnable accion) throws Exception {
        CompletableFuture.runAsync(accion, hiloUI).get(5, TimeUnit.SECONDS);
    }

    private static <T> T enUI(ExecutorService hiloUI, java.util.function.Supplier<T> consulta) throws Exception {
        return CompletableFuture.supplyAsync(consulta, hiloUI).get(5, TimeUnit.SECONDS);
    }
}
