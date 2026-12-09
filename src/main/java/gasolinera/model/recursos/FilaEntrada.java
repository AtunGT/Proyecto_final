package gasolinera.model.recursos;

import java.util.concurrent.Semaphore;

public final class FilaEntrada {

    private final Semaphore lugares;
    private final int capacidad;

    public FilaEntrada(int capacidad) {
        if (capacidad < 1) {
            throw new IllegalArgumentException("La fila debe tener al menos un lugar");
        }
        this.capacidad = capacidad;
        this.lugares = new Semaphore(capacidad, true);
    }

    public boolean intentarEntrar() {
        return lugares.tryAcquire();
    }

    public void salir() {
        lugares.release();
    }

    public int ocupados() {
        return capacidad - lugares.availablePermits();
    }
}
