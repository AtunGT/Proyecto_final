package gasolinera.model;

public final class ControlSimulacion {

    private static final long PASO_MS = 20;

    private boolean pausado;
    private volatile boolean activo = true;
    private volatile double velocidad = 1.0;

    private double segundosAcumulados;
    private long ultimoCambioNanos = System.nanoTime();

    public synchronized void pausar() {
        if (!pausado) {
            acumularTiempo();
            pausado = true;
        }
    }

    public synchronized void reanudar() {
        if (pausado) {
            ultimoCambioNanos = System.nanoTime();
            pausado = false;
            notifyAll();
        }
    }

    public synchronized void setVelocidad(double factor) {
        if (!(factor > 0)) {
            throw new IllegalArgumentException("La velocidad debe ser mayor que 0");
        }
        acumularTiempo();
        velocidad = factor;
    }

    public synchronized void detener() {
        activo = false;
        pausado = false;
        notifyAll();
    }

    public boolean isActivo() {
        return activo;
    }

    public synchronized double ahora() {
        double transcurrido = pausado ? 0 : (System.nanoTime() - ultimoCambioNanos) / 1e9 * velocidad;
        return segundosAcumulados + transcurrido;
    }

    public synchronized void puntoSeguro() throws InterruptedException {
        while (pausado) {
            wait();
        }
    }

    public void dormir(double segundosSimulados) throws InterruptedException {
        double restanteMs = segundosSimulados * 1000.0;
        while (restanteMs > 0) {
            puntoSeguro();
            double factor = velocidad;
            long realMs = Math.max(1, (long) Math.ceil(Math.min(PASO_MS, restanteMs / factor)));
            Thread.sleep(realMs);
            restanteMs -= realMs * factor;
        }
    }

    private void acumularTiempo() {
        segundosAcumulados = ahora();
        ultimoCambioNanos = System.nanoTime();
    }
}
