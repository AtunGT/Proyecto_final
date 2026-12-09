package gasolinera.model;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ControlSimulacionTest {

    @Test
    void laPausaDetieneElAvanceEnUnPuntoSeguroYReanudarLoContinua() throws Exception {
        ControlSimulacion control = new ControlSimulacion();
        AtomicLong pasos = new AtomicLong();
        Thread actor = Thread.ofVirtual().start(() -> {
            try {
                while (control.isActivo()) {
                    control.puntoSeguro();
                    pasos.incrementAndGet();
                    Thread.sleep(1);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread.sleep(50);
        control.pausar();
        Thread.sleep(30);
        long enPausa = pasos.get();
        Thread.sleep(100);
        assertTrue(pasos.get() - enPausa <= 1, "En pausa no debe avanzar");

        control.reanudar();
        Thread.sleep(50);
        assertTrue(pasos.get() > enPausa + 1, "Al reanudar debe continuar");

        control.detener();
        actor.join(1000);
        assertFalse(actor.isAlive(), "Al detener, el hilo termina");
    }

    @Test
    void laVelocidadEscalaLosTiempos() throws Exception {
        ControlSimulacion control = new ControlSimulacion();
        control.setVelocidad(4);
        long inicio = System.nanoTime();
        control.dormir(0.4);
        double reales = (System.nanoTime() - inicio) / 1e9;
        assertTrue(reales >= 0.08 && reales < 0.3, "Tardó " + reales + " s");
    }

    @Test
    void elRelojSimuladoNoAvanzaEnPausa() throws Exception {
        ControlSimulacion control = new ControlSimulacion();
        control.pausar();
        double antes = control.ahora();
        Thread.sleep(80);
        assertEquals(antes, control.ahora(), 1e-9);
    }

    @Test
    void laVelocidadDebeSerPositiva() {
        assertThrows(IllegalArgumentException.class, () -> new ControlSimulacion().setVelocidad(0));
    }
}
