package gasolinera.view;

import gasolinera.model.actores.EstadoPipa;
import gasolinera.viewmodel.ActorViewModel;
import gasolinera.viewmodel.SimulacionViewModel;
import javafx.geometry.Point2D;

final class PipaComponent extends MovimientoComponent {

    private final ActorViewModel<EstadoPipa> pipa;

    PipaComponent(ActorViewModel<EstadoPipa> pipa, SimulacionViewModel vm) {
        super(vm, 70);
        this.pipa = pipa;
    }

    @Override
    protected Point2D destino() {
        return switch (pipa.getEstado()) {
            case EN_BASE, REGRESANDO -> Distribucion.lugarBase(pipa.id() - 1);
            case EN_CAMINO, ESPERANDO_DESCARGA, DESCARGANDO -> Distribucion.PUNTO_DESCARGA;
        };
    }
}
