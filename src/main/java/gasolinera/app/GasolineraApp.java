package gasolinera.app;

import com.almasb.fxgl.app.ApplicationMode;
import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import gasolinera.model.Simulacion;
import gasolinera.view.VistaGasolinera;
import gasolinera.viewmodel.SimulacionViewModel;
import javafx.application.Platform;

public class GasolineraApp extends GameApplication {

    private SimulacionViewModel vm;

    @Override
    protected void initSettings(GameSettings settings) {
        settings.setTitle("Simulador concurrente · Gasolinera");
        settings.setVersion("1.0");
        settings.setWidth(1280);
        settings.setHeight(720);
        settings.setMainMenuEnabled(false);
        settings.setGameMenuEnabled(false);
        settings.setIntroEnabled(false);
        settings.setCloseConfirmation(false);
        settings.setApplicationMode(ApplicationMode.RELEASE);
    }

    @Override
    protected void initUI() {
        vm = new SimulacionViewModel(Simulacion::new, Platform::runLater);
        new VistaGasolinera(vm).construir();
    }

    @Override
    protected void onExit() {
        if (vm != null) {
            vm.cerrar();
        }
    }
}
