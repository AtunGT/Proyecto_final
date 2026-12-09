package gasolinera.model.actores;

import gasolinera.model.Azar;
import gasolinera.model.EntornoSimulacion;
import gasolinera.model.eventos.EventoSimulacion;
import gasolinera.model.eventos.EventoSimulacion.AutoCambioEstado;
import gasolinera.model.recursos.ZonaServicio.Solicitud;

public final class Auto implements Runnable {

    private final int id;
    private final EntornoSimulacion entorno;

    public Auto(int id, EntornoSimulacion entorno) {
        this.id = id;
        this.entorno = entorno;
    }

    @Override
    public void run() {
        try {
            atenderse();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void atenderse() throws InterruptedException {
        double llegada = entorno.ahora();
        entorno.estadisticas().autoLlego();
        double litros = Azar.entre(entorno.config().litrosMinPorAuto(), entorno.config().litrosMaxPorAuto());

        if (!entorno.fila().intentarEntrar()) {
            publicar(EstadoAuto.SE_FUE, EventoSimulacion.SIN_BOMBA, litros);
            entorno.estadisticas().autoPerdido();
            return;
        }

        int bomba;
        try {
            publicar(EstadoAuto.EN_FILA, EventoSimulacion.SIN_BOMBA, litros);
            bomba = entorno.bombas().ocupar();
        } finally {
            entorno.fila().salir();
        }

        double inicioEnBomba = entorno.ahora();
        try {
            entorno.estadisticas().autoObtuvoBomba(inicioEnBomba - llegada);
            publicar(EstadoAuto.EN_BOMBA, bomba, litros);

            entorno.zona().solicitarServicio(new Solicitud(id, bomba, litros));

            entorno.estadisticas().autoAtendido();
            publicar(EstadoAuto.ATENDIDO, bomba, litros);
        } finally {
            entorno.estadisticas().bombaUsada(bomba, entorno.ahora() - inicioEnBomba);
            entorno.bombas().liberar(bomba);
        }
    }

    private void publicar(EstadoAuto estado, int bomba, double litros) {
        entorno.publicar(new AutoCambioEstado(entorno.ahora(), id, estado, bomba, litros));
    }
}
