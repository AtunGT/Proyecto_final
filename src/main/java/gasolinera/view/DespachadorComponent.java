package gasolinera.view;

import gasolinera.model.actores.EstadoDespachador;
import gasolinera.viewmodel.ActorViewModel;
import gasolinera.viewmodel.SimulacionViewModel;
import javafx.geometry.Point2D;

final class DespachadorComponent extends MovimientoComponent {

    private final ActorViewModel<EstadoDespachador> despachador;

    DespachadorComponent(ActorViewModel<EstadoDespachador> despachador, SimulacionViewModel vm) {
        super(vm, 260);
        this.despachador = despachador;
    }

    @Override
    protected Point2D destino() {
        if (despachador.getEstado() == EstadoDespachador.DORMIDO || despachador.getBomba() < 0) {
            return Distribucion.lugarCaseta(despachador.id() - 1);
        }
        return Distribucion.puestoDespachador(despachador.getBomba());
    }
}
