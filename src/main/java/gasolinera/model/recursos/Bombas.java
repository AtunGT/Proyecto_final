package gasolinera.model.recursos;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Semaphore;

public final class Bombas {

    private final Semaphore permisos;
    private final ConcurrentLinkedQueue<Integer> libres = new ConcurrentLinkedQueue<>();
    public Bombas(int numBombas) {
        if (numBombas < 1) {
            throw new IllegalArgumentException("Debe haber al menos una bomba");
        }
        this.permisos = new Semaphore(numBombas, true);
        for (int i = 0; i < numBombas; i++) {
            libres.add(i);
        }
    }

    public int ocupar() throws InterruptedException {
        permisos.acquire();
        return libres.poll();
    }

    public void liberar(int bomba) {
        libres.add(bomba);
        permisos.release();
    }

    public int disponibles() {
        return permisos.availablePermits();
    }
}
