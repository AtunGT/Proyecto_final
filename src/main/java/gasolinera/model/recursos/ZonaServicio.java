package gasolinera.model.recursos;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public final class ZonaServicio {

    public static final class Solicitud {
        private final int autoId;
        private final int bomba;
        private final double litros;
        private boolean atendida;

        public Solicitud(int autoId, int bomba, double litros) {
            this.autoId = autoId;
            this.bomba = bomba;
            this.litros = litros;
        }

        public int autoId() {
            return autoId;
        }

        public int bomba() {
            return bomba;
        }

        public double litros() {
            return litros;
        }
    }

    private final ReentrantLock lock = new ReentrantLock(true);
    private final Condition hayAutos = lock.newCondition();
    private final Condition servicioTerminado = lock.newCondition();
    private final Deque<Solicitud> pendientes = new ArrayDeque<>();

    public void solicitarServicio(Solicitud solicitud) throws InterruptedException {
        lock.lock();
        try {
            pendientes.addLast(solicitud);
            hayAutos.signal();
            while (!solicitud.atendida) {
                servicioTerminado.await();
            }
        } catch (InterruptedException e) {
            pendientes.remove(solicitud);
            throw e;
        } finally {
            lock.unlock();
        }
    }

    public Solicitud esperarAuto() throws InterruptedException {
        lock.lock();
        try {
            while (pendientes.isEmpty()) {
                hayAutos.await();
            }
            return pendientes.pollFirst();
        } finally {
            lock.unlock();
        }
    }

    public void terminarServicio(Solicitud solicitud) {
        lock.lock();
        try {
            solicitud.atendida = true;
            servicioTerminado.signalAll();
        } finally {
            lock.unlock();
        }
    }

    public int pendientes() {
        lock.lock();
        try {
            return pendientes.size();
        } finally {
            lock.unlock();
        }
    }
}
