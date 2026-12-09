package gasolinera.model.actores;

import gasolinera.model.Azar;
import gasolinera.model.EntornoSimulacion;
import gasolinera.model.eventos.EventoSimulacion;
import gasolinera.model.eventos.EventoSimulacion.DespachadorCambioEstado;
import gasolinera.model.recursos.ZonaServicio.Solicitud;

public final class Despachador implements Runnable {

    static final double TIEMPO_CAMINATA = 1.0;
    static final double TIEMPO_COBRO = 1.5;

    private final int id;
    private final EntornoSimulacion entorno;

    public Despachador(int id, EntornoSimulacion entorno) {
        this.id = id;
        this.entorno = entorno;
    }

    @Override
    public void run() {
        try {
            while (entorno.control().isActivo() && !Thread.currentThread().isInterrupted()) {
                entorno.control().puntoSeguro();
                publicar(EstadoDespachador.DORMIDO, EventoSimulacion.SIN_BOMBA, 0);
                Solicitud solicitud = entorno.zona().esperarAuto();
                try {
                    atender(solicitud);
                } finally {
                    entorno.zona().terminarServicio(solicitud);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void atender(Solicitud s) throws InterruptedException {
        publicar(EstadoDespachador.CAMINANDO, s.bomba(), s.autoId());
        entorno.control().dormir(TIEMPO_CAMINATA);

        boolean espero = false;
        if (!entorno.tanque().intentarIniciarDespacho(s.litros())) {
            espero = true;
            publicar(EstadoDespachador.ESPERANDO_COMBUSTIBLE, s.bomba(), s.autoId());
            entorno.tanque().iniciarDespacho(s.litros());
        }
        try {
            publicar(EstadoDespachador.DESPACHANDO, s.bomba(), s.autoId());
            entorno.control().dormir(Azar.variar(entorno.config().tiempoDespacho()));
        } finally {
            entorno.tanque().terminarDespacho();
        }
        entorno.estadisticas().despachoRealizado(s.litros(), espero);

        publicar(EstadoDespachador.COBRANDO, s.bomba(), s.autoId());
        entorno.control().dormir(TIEMPO_COBRO);
    }

    private void publicar(EstadoDespachador estado, int bomba, int autoId) {
        entorno.publicar(new DespachadorCambioEstado(entorno.ahora(), id, estado, bomba, autoId));
    }
}
