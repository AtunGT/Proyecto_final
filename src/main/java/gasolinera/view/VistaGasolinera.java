package gasolinera.view;

import com.almasb.fxgl.app.scene.GameScene;
import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;
import gasolinera.model.EstadoSimulacion;
import gasolinera.model.actores.EstadoAuto;
import gasolinera.viewmodel.ActorViewModel;
import gasolinera.viewmodel.SimulacionViewModel;
import javafx.collections.ListChangeListener;
import javafx.scene.Node;

public final class VistaGasolinera {

    private final SimulacionViewModel vm;

    public VistaGasolinera(SimulacionViewModel vm) {
        this.vm = vm;
    }

    public void construir() {
        GameScene escena = FXGL.getGameScene();
        escena.setBackgroundColor(Estilos.FONDO);

        Node barra = new BarraControles(vm).nodo();

        Node lateral = new PanelLateral(vm).nodo();
        lateral.setTranslateX(Distribucion.X_PANEL);
        lateral.setTranslateY(Distribucion.ALTO_BARRA + 8);

        Node configuracion = new PanelConfiguracion(vm).nodo();
        configuracion.setTranslateX(55);
        configuracion.setTranslateY(Distribucion.ALTO_BARRA + 24);
        configuracion.visibleProperty().bind(vm.estadoProperty().isEqualTo(EstadoSimulacion.LISTA));

        Node resumen = new PanelResumen(vm).nodo();
        resumen.setTranslateX(135);
        resumen.setTranslateY(Distribucion.ALTO_BARRA + 24);
        resumen.visibleProperty().bind(vm.estadoProperty().isEqualTo(EstadoSimulacion.TERMINADA)
                .and(vm.resumenProperty().isNotNull()));

        escena.addUINodes(barra, lateral, configuracion, resumen);

        vm.estadoProperty().addListener((obs, viejo, nuevo) -> {
            if (viejo == EstadoSimulacion.LISTA && nuevo == EstadoSimulacion.EJECUTANDO) {
                reconstruirEscena();
            }
        });
        vm.getAutos().addListener((ListChangeListener<ActorViewModel<EstadoAuto>>) cambio -> {
            while (cambio.next()) {
                if (cambio.wasAdded()) {
                    cambio.getAddedSubList().forEach(auto -> FabricaEntidades.crearAuto(auto, vm));
                }
            }
        });

        reconstruirEscena();
    }

    private void reconstruirEscena() {
        FXGL.getGameWorld().getEntitiesCopy().forEach(Entity::removeFromWorld);
        FabricaEntidades.crearEscenario(vm, vm.capacidadFilaProperty().get());
        FabricaEntidades.crearTanque(vm);
        vm.getBombas().forEach(bomba -> FabricaEntidades.crearBomba(bomba, vm));
        vm.getDespachadores().forEach(despachador -> FabricaEntidades.crearDespachador(despachador, vm));
        vm.getPipas().forEach(pipa -> FabricaEntidades.crearPipa(pipa, vm));
    }
}
