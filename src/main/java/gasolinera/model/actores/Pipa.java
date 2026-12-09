package gasolinera.model.actores;

import gasolinera.model.EntornoSimulacion;
import gasolinera.model.eventos.EventoSimulacion.PipaCambioEstado;

public final class Pipa implements Runnable {

    private final int id;
    private final EntornoSimulacion entorno;

    public Pipa(int id, EntornoSimulacion entorno) {
        this.id = id;
        this.entorno = entorno;
    }

    @Override
    public void run() {
        try {
            while (entorno.control().isActivo() && !Thread.currentThread().isInterrupted()) {
                entorno.control().puntoSeguro();
                publicar(EstadoPipa.EN_BASE, 0);
                entorno.tanque().esperarLlamado();
                try {
                    surtir();
                } finally {
                    entorno.tanque().liberarLlamado();
                }
                publicar(EstadoPipa.REGRESANDO, 0);
                entorno.control().dormir(entorno.config().tiempoViajePipa());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void surtir() throws InterruptedException {
        publicar(EstadoPipa.EN_CAMINO, 0);
        entorno.control().dormir(entorno.config().tiempoViajePipa());

        publicar(EstadoPipa.ESPERANDO_DESCARGA, 0);
        entorno.tanque().iniciarDescarga();

        boolean completa = false;
        double cargados = 0;
        try {
            publicar(EstadoPipa.DESCARGANDO, entorno.config().litrosPorPipa());
            entorno.control().dormir(entorno.config().tiempoDescarga());
            completa = true;
        } finally {
            cargados = entorno.tanque().terminarDescarga(completa ? entorno.config().litrosPorPipa() : 0);
        }
        entorno.estadisticas().descargaRealizada(cargados);
    }

    private void publicar(EstadoPipa estado, double litros) {
        entorno.publicar(new PipaCambioEstado(entorno.ahora(), id, estado, litros));
    }
}
