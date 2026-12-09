package gasolinera.view;

import gasolinera.viewmodel.SimulacionViewModel;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

final class PanelLateral {

    private final VBox raiz = new VBox(10);
    private int filaActual;

    PanelLateral(SimulacionViewModel vm) {
        double alto = Distribucion.ALTO - Distribucion.ALTO_BARRA - 16;
        raiz.setPrefSize(Distribucion.ANCHO - Distribucion.X_PANEL - 10, alto);
        raiz.setMaxHeight(alto);
        raiz.setPadding(new Insets(12));
        raiz.setStyle(Estilos.PANEL);

        GridPane datos = new GridPane();
        datos.setHgap(10);
        datos.setVgap(4);
        agregar(datos, "Autos que llegaron", vm.autosLlegadosProperty().asString());
        agregar(datos, "Atendidos", vm.autosAtendidosProperty().asString());
        agregar(datos, "Se fueron (fila llena)", vm.autosPerdidosProperty().asString());
        agregar(datos, "En la fila", Bindings.createStringBinding(
                () -> vm.autosEnFilaBinding().get() + " / " + vm.capacidadFilaProperty().get(),
                vm.autosEnFilaBinding(), vm.capacidadFilaProperty()));
        agregar(datos, "Bombas ocupadas", Bindings.createStringBinding(
                () -> vm.bombasOcupadasProperty().get() + " / " + vm.getBombas().size(),
                vm.bombasOcupadasProperty(), vm.getBombas()));
        agregar(datos, "Litros vendidos", Bindings.createStringBinding(
                () -> Estilos.formato("%.0f L", vm.litrosVendidosProperty().get()), vm.litrosVendidosProperty()));
        agregar(datos, "Nivel del tanque", Bindings.createStringBinding(
                () -> Estilos.formato("%.0f L", vm.nivelTanqueProperty().get()), vm.nivelTanqueProperty()));

        ListView<String> bitacora = new ListView<>(vm.getBitacora());
        bitacora.setStyle("-fx-control-inner-background: #15191d; -fx-background-color: #15191d;");
        bitacora.setFocusTraversable(false);
        bitacora.setCellFactory(lista -> new CeldaBitacora());
        VBox.setVgrow(bitacora, Priority.ALWAYS);

        raiz.getChildren().addAll(
                Estilos.etiqueta("Estadísticas en vivo", 15, Estilos.TEXTO, true),
                datos,
                Estilos.etiqueta("Bitácora (recurso adquirido / liberado)", 13, Estilos.TEXTO, true),
                bitacora);
    }

    private void agregar(GridPane grid, String nombre, javafx.beans.value.ObservableValue<String> valor) {
        Label etiqueta = Estilos.etiqueta(nombre, 12, Estilos.TEXTO_TENUE, false);
        Label dato = Estilos.etiqueta("", 12, Estilos.TEXTO, true);
        dato.textProperty().bind(valor);
        grid.addRow(filaActual++, etiqueta, dato);
    }

    private static final class CeldaBitacora extends ListCell<String> {
        private final Text texto = Estilos.texto("", 11, Estilos.TEXTO, false);

        CeldaBitacora() {
            texto.setFont(Font.font("DejaVu Sans Mono", 11));
            texto.wrappingWidthProperty().bind(widthProperty().subtract(18));
            setStyle("-fx-padding: 2 4 2 4; -fx-background-color: transparent;");
        }

        @Override
        protected void updateItem(String item, boolean vacia) {
            super.updateItem(item, vacia);
            setText(null);
            if (vacia || item == null) {
                setGraphic(null);
            } else {
                texto.setText(item);
                setGraphic(texto);
            }
        }
    }

    Node nodo() {
        return raiz;
    }
}
