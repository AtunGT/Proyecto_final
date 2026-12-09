package gasolinera.view;

import gasolinera.model.actores.EstadoAuto;
import gasolinera.viewmodel.ActorViewModel;
import gasolinera.viewmodel.SimulacionViewModel;
import javafx.collections.ObservableList;
import javafx.geometry.Point2D;

import static gasolinera.view.Distribucion.X_FUERA;
import static gasolinera.view.Distribucion.Y_CARRIL_ENTRADA;
import static gasolinera.view.Distribucion.Y_DE_PASO;
import static gasolinera.view.Distribucion.Y_SALIDA;

final class AutoComponent extends MovimientoComponent {

    private final ActorViewModel<EstadoAuto> auto;
    private final ObservableList<ActorViewModel<EstadoAuto>> fila;
    private boolean enCarril;
    private boolean bajoLaBomba;

    AutoComponent(ActorViewModel<EstadoAuto> auto, SimulacionViewModel vm) {
        super(vm, 320);
        this.auto = auto;
        this.fila = vm.getFila();
    }

    @Override
    protected Point2D destino() {
        return switch (auto.getEstado()) {
            case EN_FILA -> destinoEnFila();
            case EN_BOMBA, CARGANDO -> Distribucion.puestoAuto(auto.getBomba());
            case ATENDIDO -> bajoLaBomba
                    ? new Point2D(X_FUERA, Y_SALIDA)
                    : new Point2D(Distribucion.xBomba(auto.getBomba()), Y_SALIDA);
            case SE_FUE -> new Point2D(X_FUERA, Y_DE_PASO);
        };
    }

    private Point2D destinoEnFila() {
        Point2D lugar = Distribucion.lugarFila(Math.max(0, fila.indexOf(auto)));
        if (!enCarril) {
            Point2D entrada = new Point2D(lugar.getX(), Y_CARRIL_ENTRADA);
            if (!estaEn(entrada)) {
                return entrada;
            }
            enCarril = true;
        }
        return lugar;
    }

    @Override
    protected void alLlegar() {
        switch (auto.getEstado()) {
            case ATENDIDO -> {
                if (bajoLaBomba) {
                    entity.removeFromWorld();
                } else {
                    bajoLaBomba = true;
                }
            }
            case SE_FUE -> entity.removeFromWorld();
            default -> { }
        }
    }
}
