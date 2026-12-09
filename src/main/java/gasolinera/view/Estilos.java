package gasolinera.view;

import gasolinera.model.actores.EstadoDespachador;
import gasolinera.model.actores.EstadoPipa;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.util.Locale;

final class Estilos {

    static final Locale LOCALE = Locale.forLanguageTag("es-MX");

    static final Color FONDO = Color.web("#1b1f24");
    static final Color ASFALTO = Color.web("#2c3138");
    static final Color LINEA = Color.web("#5d6670");
    static final Color TEXTO = Color.web("#ecf0f1");
    static final Color TEXTO_TENUE = Color.web("#9aa5b1");
    static final Color LIBRE = Color.web("#27ae60");
    static final Color OCUPADA = Color.web("#e74c3c");
    static final Color BLOQUEADA = Color.web("#7f8c8d");
    static final Color AVISO = Color.web("#f39c12");

    static final String PANEL = "-fx-background-color: rgba(30,34,39,0.97); -fx-background-radius: 10;"
            + " -fx-border-color: #3d4650; -fx-border-radius: 10; -fx-border-width: 1;";
    static final String BOTON = "-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-size: 13px;"
            + " -fx-background-radius: 6; -fx-padding: 6 14 6 14;";
    static final String BOTON_PRINCIPAL = "-fx-background-color: #27ae60; -fx-text-fill: white;"
            + " -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 8 18 8 18;";
    static final String BOTON_PELIGRO = "-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-size: 13px;"
            + " -fx-background-radius: 6; -fx-padding: 6 14 6 14;";

    private Estilos() {
    }

    static Text texto(String contenido, double tamano, Color color, boolean negritas) {
        Text t = new Text(contenido);
        t.setFont(Font.font("DejaVu Sans", negritas ? FontWeight.BOLD : FontWeight.NORMAL, tamano));
        t.setFill(color);
        return t;
    }

    static Label etiqueta(String contenido, double tamano, Color color, boolean negritas) {
        Label l = new Label(contenido);
        l.setFont(Font.font("DejaVu Sans", negritas ? FontWeight.BOLD : FontWeight.NORMAL, tamano));
        l.setTextFill(color);
        return l;
    }

    static String formato(String patron, Object... args) {
        return String.format(LOCALE, patron, args);
    }

    static Color colorAuto(int id) {
        return Color.hsb((id * 47) % 360, 0.55, 0.92);
    }

    static Color colorDespachador(EstadoDespachador estado) {
        return switch (estado) {
            case DORMIDO -> Color.web("#7f8c8d");
            case CAMINANDO -> Color.web("#3498db");
            case ESPERANDO_COMBUSTIBLE -> AVISO;
            case DESPACHANDO -> Color.web("#2ecc71");
            case COBRANDO -> Color.web("#f1c40f");
        };
    }

    static String insigniaDespachador(EstadoDespachador estado) {
        return switch (estado) {
            case DORMIDO -> "zZz";
            case CAMINANDO -> "";
            case ESPERANDO_COMBUSTIBLE -> "sin gas";
            case DESPACHANDO -> "carga";
            case COBRANDO -> "$";
        };
    }

    static String insigniaPipa(EstadoPipa estado) {
        return switch (estado) {
            case EN_BASE -> "";
            case EN_CAMINO -> "en camino";
            case ESPERANDO_DESCARGA -> "esperando";
            case DESCARGANDO -> "descargando";
            case REGRESANDO -> "regresa";
        };
    }
}
