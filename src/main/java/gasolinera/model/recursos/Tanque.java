package gasolinera.model.recursos;

import gasolinera.model.eventos.EventoSimulacion.NivelTanqueCambio;
import gasolinera.model.eventos.PublicadorEventos;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.DoubleSupplier;

public final class Tanque {

    private final ReentrantLock lock = new ReentrantLock(true);
    private final Condition puedeDespachar = lock.newCondition();
    private final Condition puedeDescargar = lock.newCondition();
    private final Condition nivelBajo = lock.newCondition();

    private final double capacidad;
    private final double umbral;
    private final PublicadorEventos publicador;
    private final DoubleSupplier reloj;

    private double nivel;
    private int despachosActivos;
    private boolean pipaLlamada;
    private boolean pipaEnTurno;
    private long version;

    public Tanque(double capacidad, double nivelInicial, double umbral,
                  PublicadorEventos publicador, DoubleSupplier reloj) {
        if (nivelInicial < 0 || nivelInicial > capacidad || umbral >= capacidad) {
            throw new IllegalArgumentException("Parámetros del tanque inválidos");
        }
        this.capacidad = capacidad;
        this.nivel = nivelInicial;
        this.umbral = umbral;
        this.publicador = publicador;
        this.reloj = reloj;
    }

    public boolean intentarIniciarDespacho(double litros) {
        long v;
        double n;
        lock.lock();
        try {
            if (!puedeIniciarDespacho(litros)) {
                return false;
            }
            reservar(litros);
            v = version;
            n = nivel;
        } finally {
            lock.unlock();
        }
        notificarNivel(v, n);
        return true;
    }

    public void iniciarDespacho(double litros) throws InterruptedException {
        long v;
        double n;
        lock.lock();
        try {
            while (!puedeIniciarDespacho(litros)) {
                puedeDespachar.await();
            }
            reservar(litros);
            v = version;
            n = nivel;
        } finally {
            lock.unlock();
        }
        notificarNivel(v, n);
    }

    public void terminarDespacho() {
        lock.lock();
        try {
            despachosActivos--;
            if (despachosActivos == 0) {
                puedeDescargar.signal();
            }
        } finally {
            lock.unlock();
        }
    }

    private boolean puedeIniciarDespacho(double litros) {
        return !pipaEnTurno && nivel >= litros;
    }

    private void reservar(double litros) {
        nivel -= litros;
        despachosActivos++;
        version++;
        if (nivel <= umbral) {
            nivelBajo.signalAll();
        }
    }

    public void esperarLlamado() throws InterruptedException {
        lock.lock();
        try {
            while (pipaLlamada || nivel > umbral) {
                nivelBajo.await();
            }
            pipaLlamada = true;
        } finally {
            lock.unlock();
        }
    }

    public void liberarLlamado() {
        lock.lock();
        try {
            pipaLlamada = false;
            nivelBajo.signalAll();
        } finally {
            lock.unlock();
        }
    }

    public void iniciarDescarga() throws InterruptedException {
        lock.lock();
        try {
            pipaEnTurno = true;
            while (despachosActivos > 0) {
                puedeDescargar.await();
            }
        } catch (InterruptedException e) {
            pipaEnTurno = false;
            puedeDespachar.signalAll();
            throw e;
        } finally {
            lock.unlock();
        }
    }

    public double terminarDescarga(double litros) {
        double cargados;
        long v;
        double n;
        lock.lock();
        try {
            cargados = Math.min(litros, capacidad - nivel);
            nivel += cargados;
            version++;
            pipaEnTurno = false;
            puedeDespachar.signalAll();
            v = version;
            n = nivel;
        } finally {
            lock.unlock();
        }
        notificarNivel(v, n);
        return cargados;
    }

    public double nivel() {
        lock.lock();
        try {
            return nivel;
        } finally {
            lock.unlock();
        }
    }

    public int despachosActivos() {
        lock.lock();
        try {
            return despachosActivos;
        } finally {
            lock.unlock();
        }
    }

    public boolean isPipaEnTurno() {
        lock.lock();
        try {
            return pipaEnTurno;
        } finally {
            lock.unlock();
        }
    }

    private void notificarNivel(long v, double n) {
        publicador.publicar(new NivelTanqueCambio(reloj.getAsDouble(), v, n, capacidad));
    }
}
