package gasolinera.view;

import gasolinera.viewmodel.CampoConfiguracion;
import gasolinera.viewmodel.SimulacionViewModel;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

final class PanelConfiguracion {

    private final VBox raiz = new VBox(14);

    PanelConfiguracion(SimulacionViewModel vm) {
        raiz.setPadding(new Insets(22));
        raiz.setPrefWidth(820);
        raiz.setStyle(Estilos.PANEL);

        Label titulo = Estilos.etiqueta("Configuración de la simulación", 20, Estilos.TEXTO, true);
        Label ayuda = Estilos.etiqueta("Autos, despachadores y pipas compiten por las bombas, la fila y el tanque. "
                + "Ajusta los parámetros y presiona Iniciar.", 12, Estilos.TEXTO_TENUE, false);
        ayuda.setWrapText(true);

        HBox columnas = new HBox(22);
        for (CampoConfiguracion.Grupo grupo : CampoConfiguracion.Grupo.values()) {
            columnas.getChildren().add(columna(vm, grupo));
        }

        VBox errores = new VBox(2);
        Runnable pintarErrores = () -> {
            errores.getChildren().clear();
            for (String error : vm.getErroresConfig()) {
                Label l = Estilos.etiqueta("• " + error, 12, Estilos.OCUPADA, false);
                l.setWrapText(true);
                errores.getChildren().add(l);
            }
        };
        vm.getErroresConfig().addListener((javafx.collections.ListChangeListener<String>) c -> pintarErrores.run());
        pintarErrores.run();

        Button restaurar = new Button("Restaurar valores");
        restaurar.setStyle(Estilos.BOTON);
        restaurar.setOnAction(e -> vm.restaurarValoresPorDefecto());

        Button iniciar = new Button("Iniciar simulación");
        iniciar.setStyle(Estilos.BOTON_PRINCIPAL);
        iniciar.disableProperty().bind(vm.configValidaProperty().not());
        iniciar.setOnAction(e -> vm.iniciar());

        Region espacio = new Region();
        HBox.setHgrow(espacio, javafx.scene.layout.Priority.ALWAYS);
        HBox botones = new HBox(10, espacio, restaurar, iniciar);
        botones.setAlignment(Pos.CENTER_RIGHT);

        raiz.getChildren().addAll(titulo, ayuda, columnas, errores, botones);
    }

    private static Node columna(SimulacionViewModel vm, CampoConfiguracion.Grupo grupo) {
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(7);
        int fila = 0;
        for (CampoConfiguracion campo : CampoConfiguracion.values()) {
            if (campo.grupo() != grupo) {
                continue;
            }
            Label etiqueta = Estilos.etiqueta(campo.etiqueta(), 12, Estilos.TEXTO, false);
            TextField entrada = new TextField();
            entrada.setPrefColumnCount(5);
            entrada.textProperty().bindBidirectional(vm.campoProperty(campo));
            grid.addRow(fila++, etiqueta, entrada);
        }
        Label titulo = Estilos.etiqueta(grupo.titulo(), 14, Estilos.AVISO, true);
        titulo.setWrapText(true);
        titulo.setMaxWidth(250);
        return new VBox(8, titulo, grid);
    }

    Node nodo() {
        return raiz;
    }
}
