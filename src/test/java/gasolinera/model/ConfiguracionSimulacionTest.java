package gasolinera.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfiguracionSimulacionTest {

    private static final ConfiguracionSimulacion BASE = ConfiguracionSimulacion.porDefecto();

    @Test
    void laConfiguracionPorDefectoEsValida() {
        assertTrue(BASE.esValida(), BASE.validar().toString());
    }

    @Test
    void rechazaCantidadesDeActoresFueraDeRango() {
        ConfiguracionSimulacion sinDespachadores = new ConfiguracionSimulacion(10, 0, 1, 2, 3,
                600, 300, 150, 400, 20, 50, 1, 5, 6, 4);
        assertFalse(sinDespachadores.esValida());
    }

    @Test
    void rechazaUnUmbralMenorQueLaCargaMaximaPorqueProvocariaEsperaInfinita() {
        ConfiguracionSimulacion umbralBajo = new ConfiguracionSimulacion(10, 2, 1, 2, 3,
                600, 300, 40, 400, 20, 50, 1, 5, 6, 4);
        assertFalse(umbralBajo.esValida());
        assertTrue(umbralBajo.validar().stream().anyMatch(e -> e.contains("umbral")));
    }

    @Test
    void rechazaUnNivelInicialMayorQueLaCapacidad() {
        ConfiguracionSimulacion desbordado = new ConfiguracionSimulacion(10, 2, 1, 2, 3,
                600, 700, 150, 400, 20, 50, 1, 5, 6, 4);
        assertFalse(desbordado.esValida());
    }
}
