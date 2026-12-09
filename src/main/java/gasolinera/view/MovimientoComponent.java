package gasolinera.view;

import com.almasb.fxgl.entity.component.Component;
import gasolinera.model.EstadoSimulacion;
import gasolinera.viewmodel.SimulacionViewModel;
import javafx.geometry.Point2D;

abstract class MovimientoComponent extends Component {

    private final SimulacionViewModel vm;
    private final double rapidez;

    MovimientoComponent(SimulacionViewModel vm, double rapidez) {
        this.vm = vm;
        this.rapidez = rapidez;
    }

    protected abstract Point2D destino();

    protected void alLlegar() {
    }

    @Override
    public void onUpdate(double tpf) {
        if (vm.getEstado() == EstadoSimulacion.PAUSADA) {
            return;
        }
        Point2D destino = destino();
        if (destino == null) {
            return;
        }
        double distancia = entity.getPosition().distance(destino);
        double paso = rapidez * vm.velocidadProperty().get() * tpf;
        if (distancia <= paso || distancia < 0.5) {
            entity.setPosition(destino);
            alLlegar();
        } else {
            entity.translateTowards(destino, paso);
        }
    }

    protected boolean estaEn(Point2D punto) {
        return entity.getPosition().distance(punto) < 0.5;
    }
}
