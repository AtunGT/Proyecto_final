package gasolinera.view;

import gasolinera.model.ResumenEstadisticas;
import gasolinera.viewmodel.SimulacionViewModel;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

final class PanelResumen {

    private final VBox raiz = new VBox(12);
    private final GridPane metricas = new GridPane();
    private final VBox usoBombas = new VBox(5);

    PanelResumen(SimulacionViewModel vm) {
        raiz.setPadding(new Insets(22));
        raiz.setPrefWidth(660);
        raiz.setStyle(Estilos.PANEL);
        metricas.setHgap(18);
        metricas.setVgap(5);

        Button nueva = new Button("Nueva simulación");
        nueva.setStyle(Estilos.BOTON_PRINCIPAL);
        nueva.setOnAction(e -> vm.nuevaConfiguracion());
        HBox botones = new HBox(nueva);
        botones.setAlignment(Pos.CENTER_RIGHT);

        raiz.getChildren().addAll(
                Estilos.etiqueta("Resumen de la simulación", 20, Estilos.TEXTO, true),
                metricas,
                Estilos.etiqueta("Porcentaje de uso de cada bomba", 14, Estilos.AVISO, true),
                usoBombas,
                botones);

        vm.resumenProperty().addListener((obs, viejo, nuevo) -> {
            if (nuevo != null) {
                mostrar(nuevo);
            }
        });
    }

    private void mostrar(ResumenEstadisticas r) {
        metricas.getChildren().clear();
        int fila = 0;
        fila = agregar(fila, "Duración simulada", Estilos.formato("%.1f s", r.duracion()));
        fila = agregar(fila, "Autos que llegaron", String.valueOf(r.autosLlegados()));
        fila = agregar(fila, "Autos atendidos", String.valueOf(r.autosAtendidos()));
        fila = agregar(fila, "Autos que se fueron (fila llena)",
                Estilos.formato("%d (%.1f %%)", r.autosPerdidos(), r.porcentajePerdidos()));
        fila = agregar(fila, "Litros vendidos", Estilos.formato("%.0f L", r.litrosVendidos()));
        fila = agregar(fila, "Espera promedio en la fila", Estilos.formato("%.2f s", r.esperaPromedioFila()));
        fila = agregar(fila, "Espera máxima en la fila", Estilos.formato("%.2f s", r.esperaMaximaFila()));
        fila = agregar(fila, "Tiempo promedio en la bomba", Estilos.formato("%.2f s", r.tiempoPromedioEnBomba()));
        fila = agregar(fila, "Despachos que esperaron combustible",
                Estilos.formato("%d de %d", r.despachosQueEsperaronCombustible(), r.despachos()));
        fila = agregar(fila, "Descargas de pipa", Estilos.formato("%d (%.0f L)", r.descargas(), r.litrosDescargados()));
        agregar(fila, "Nivel final del tanque", Estilos.formato("%.0f L", r.nivelFinal()));

        usoBombas.getChildren().clear();
        for (int i = 0; i < r.usoBombas().size(); i++) {
            double uso = r.usoBombas().get(i);
            ProgressBar barra = new ProgressBar(uso);
            barra.setPrefWidth(380);
            Label texto = Estilos.etiqueta(Estilos.formato("Bomba %d: %.1f %%", i + 1, uso * 100), 12,
                    Estilos.TEXTO, false);
            texto.setMinWidth(130);
            usoBombas.getChildren().add(new HBox(10, texto, barra));
        }
        Label promedio = Estilos.etiqueta(Estilos.formato("Uso promedio: %.1f %%", r.usoPromedioBombas() * 100),
                12, Estilos.TEXTO_TENUE, true);
        usoBombas.getChildren().add(promedio);
    }

    private int agregar(int fila, String nombre, String valor) {
        Label n = Estilos.etiqueta(nombre, 13, Estilos.TEXTO_TENUE, false);
        Label v = Estilos.etiqueta(valor, 13, Estilos.TEXTO, true);
        metricas.addRow(fila, n, v);
        return fila + 1;
    }

    Node nodo() {
        return raiz;
    }
}
