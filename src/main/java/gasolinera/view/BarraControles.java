package gasolinera.view;

import gasolinera.model.EstadoSimulacion;
import gasolinera.viewmodel.SimulacionViewModel;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

final class BarraControles {

    private final HBox raiz = new HBox(12);

    BarraControles(SimulacionViewModel vm) {
        raiz.setPrefSize(Distribucion.ANCHO, Distribucion.ALTO_BARRA);
        raiz.setAlignment(Pos.CENTER_LEFT);
        raiz.setPadding(new Insets(0, 16, 0, 16));
        raiz.setStyle("-fx-background-color: #14181c; -fx-border-color: #2f363d; -fx-border-width: 0 0 1 0;");

        Label titulo = Estilos.etiqueta("Gasolinera concurrente", 18, Estilos.TEXTO, true);

        Label estado = Estilos.etiqueta("", 13, Estilos.AVISO, true);
        estado.textProperty().bind(Bindings.createStringBinding(
                () -> textoEstado(vm.getEstado()), vm.estadoProperty()));

        Label tiempo = Estilos.etiqueta("", 13, Estilos.TEXTO_TENUE, false);
        tiempo.textProperty().bind(Bindings.createStringBinding(
                () -> Estilos.formato("t = %.1f s", vm.tiempoProperty().get()), vm.tiempoProperty()));

        BooleanBinding enCurso = vm.estadoProperty().isEqualTo(EstadoSimulacion.EJECUTANDO)
                .or(vm.estadoProperty().isEqualTo(EstadoSimulacion.PAUSADA));

        Button pausa = new Button();
        pausa.setStyle(Estilos.BOTON);
        pausa.textProperty().bind(Bindings.when(vm.estadoProperty().isEqualTo(EstadoSimulacion.PAUSADA))
                .then("Reanudar").otherwise("Pausar"));
        pausa.disableProperty().bind(enCurso.not());
        pausa.setOnAction(e -> vm.alternarPausa());

        Button detener = new Button("Detener");
        detener.setStyle(Estilos.BOTON_PELIGRO);
        detener.disableProperty().bind(enCurso.not());
        detener.setOnAction(e -> vm.detener());

        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);

        raiz.getChildren().addAll(titulo, estado, tiempo, espacio, pausa, detener,
                Estilos.etiqueta("Velocidad:", 13, Estilos.TEXTO, false), selectorVelocidad(vm));
    }

    private static Node selectorVelocidad(SimulacionViewModel vm) {
        HBox caja = new HBox(2);
        ToggleGroup grupo = new ToggleGroup();
        for (double factor : SimulacionViewModel.VELOCIDADES) {
            ToggleButton boton = new ToggleButton(Estilos.formato(factor == Math.rint(factor) ? "%.0f×" : "%.1f×", factor));
            boton.setToggleGroup(grupo);
            boton.setUserData(factor);
            boton.setSelected(factor == vm.velocidadProperty().get());
            boton.setStyle("-fx-font-size: 12px; -fx-padding: 5 10 5 10;");
            caja.getChildren().add(boton);
        }
        grupo.selectedToggleProperty().addListener((obs, viejo, nuevo) -> {
            if (nuevo == null) {
                viejo.setSelected(true);
            } else {
                vm.velocidadProperty().set((Double) nuevo.getUserData());
            }
        });
        return caja;
    }

    private static String textoEstado(EstadoSimulacion estado) {
        return switch (estado) {
            case LISTA -> "● Configurando";
            case EJECUTANDO -> "● En ejecución";
            case PAUSADA -> "❚❚ En pausa";
            case TERMINADA -> "■ Terminada";
        };
    }

    Node nodo() {
        return raiz;
    }
}
