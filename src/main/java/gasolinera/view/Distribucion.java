package gasolinera.view;

import javafx.geometry.Point2D;

final class Distribucion {

    static final int ANCHO = 1280;
    static final int ALTO = 720;
    static final double ALTO_BARRA = 56;
    static final double ANCHO_ESCENA = 930;
    static final double X_PANEL = 940;

    static final double CASETA_X = 20;
    static final double CASETA_Y = 76;
    static final double CASETA_W = 210;
    static final double CASETA_H = 176;

    static final double TANQUE_X = 290;
    static final double TANQUE_Y = 100;
    static final double TANQUE_W = 330;
    static final double TANQUE_H = 46;
    static final Point2D PUNTO_DESCARGA = new Point2D(690, 123);

    static final double BASE_X = 772;
    static final double BASE_Y = 76;
    static final double BASE_W = 150;
    static final double BASE_H = 176;

    static final double Y_BOMBAS = 300;
    static final double Y_PUESTO_AUTO = 354;
    static final double Y_SALIDA = 424;

    static final double Y_FILA = 560;
    static final double Y_CARRIL_ENTRADA = 626;
    static final double Y_DE_PASO = 668;
    static final double X_CABEZA_FILA = 860;
    static final double SEPARACION_FILA = 64;
    static final double X_APARICION = -70;
    static final double X_FUERA = 1000;

    private Distribucion() {
    }

    static double xBomba(int bomba) {
        return 300 + bomba * 105;
    }

    static Point2D posicionBomba(int bomba) {
        return new Point2D(xBomba(bomba), Y_BOMBAS);
    }

    static Point2D puestoAuto(int bomba) {
        return new Point2D(xBomba(bomba), Y_PUESTO_AUTO);
    }

    static Point2D puestoDespachador(int bomba) {
        return new Point2D(xBomba(bomba) + 42, Y_PUESTO_AUTO);
    }

    static Point2D lugarFila(int posicion) {
        return new Point2D(X_CABEZA_FILA - posicion * SEPARACION_FILA, Y_FILA);
    }

    static Point2D lugarCaseta(int indice) {
        return new Point2D(CASETA_X + 60 + (indice % 2) * 90, CASETA_Y + 58 + (indice / 2) * 30);
    }

    static Point2D lugarBase(int indice) {
        return new Point2D(BASE_X + BASE_W / 2, BASE_Y + 66 + indice * 40);
    }
}
