package gasolinera.model.recursos;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FilaEntradaTest {

    @Test
    void siLaFilaEstaLlenaElAutoNoEntraYNoSeBloquea() {
        FilaEntrada fila = new FilaEntrada(2);
        assertTrue(fila.intentarEntrar());
        assertTrue(fila.intentarEntrar());
        assertFalse(fila.intentarEntrar(), "La fila de 2 ya estaba llena");
        assertEquals(2, fila.ocupados());

        fila.salir();
        assertTrue(fila.intentarEntrar(), "Al salir uno debe haber lugar");
    }
}
