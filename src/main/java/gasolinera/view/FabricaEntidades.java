package gasolinera.view;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;
import gasolinera.model.actores.EstadoAuto;
import gasolinera.model.actores.EstadoDespachador;
import gasolinera.model.actores.EstadoPipa;
import gasolinera.viewmodel.ActorViewModel;
import gasolinera.viewmodel.BombaViewModel;
import gasolinera.viewmodel.SimulacionViewModel;
import javafx.beans.binding.Bindings;
import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

import static gasolinera.view.Distribucion.*;

final class FabricaEntidades {

    private static final int Z_ESCENARIO = 0;
    private static final int Z_RECURSO = 5;
    private static final int Z_AUTO = 10;
    private static final int Z_PIPA = 15;
    private static final int Z_DESPACHADOR = 20;

    private FabricaEntidades() {
    }

    static Entity crearAuto(ActorViewModel<EstadoAuto> auto, SimulacionViewModel vm) {
        Rectangle carroceria = new Rectangle(-27, -14, 54, 28);
        carroceria.setArcWidth(12);
        carroceria.setArcHeight(12);
        carroceria.setFill(Estilos.colorAuto(auto.id()));
        carroceria.setStrokeWidth(3);
        carroceria.strokeProperty().bind(Bindings.createObjectBinding(() -> switch (auto.getEstado()) {
            case EN_BOMBA -> Color.web("#f1c40f");
            case CARGANDO -> Color.web("#2ecc71");
            case SE_FUE -> Estilos.OCUPADA;
            default -> Color.web("#1b1f24");
        }, auto.estadoProperty()));

        Rectangle parabrisas = new Rectangle(8, -10, 10, 20);
        parabrisas.setArcWidth(4);
        parabrisas.setArcHeight(4);
        parabrisas.setFill(Color.web("#22313f", 0.8));

        Text id = Estilos.texto("A" + auto.id(), 11, Color.web("#111"), true);
        id.setX(-22);
        id.setY(4);

        Text insignia = Estilos.texto(auto.getEstado() == EstadoAuto.SE_FUE ? "fila llena" : "", 10,
                Estilos.OCUPADA, true);
        insignia.setY(-19);
        insignia.setX(-24);

        Group vista = new Group(carroceria, parabrisas, id, insignia);
        if (auto.getEstado() == EstadoAuto.SE_FUE) {
            vista.setOpacity(0.75);
        }
        double y = auto.getEstado() == EstadoAuto.SE_FUE ? Y_DE_PASO : Y_CARRIL_ENTRADA;
        return FXGL.entityBuilder()
                .at(X_APARICION, y)
                .view(vista)
                .zIndex(Z_AUTO)
                .with(new AutoComponent(auto, vm))
                .buildAndAttach();
    }

    static Entity crearDespachador(ActorViewModel<EstadoDespachador> despachador, SimulacionViewModel vm) {
        Circle cuerpo = new Circle(13);
        cuerpo.setStroke(Color.WHITE);
        cuerpo.setStrokeWidth(1.5);
        cuerpo.fillProperty().bind(Bindings.createObjectBinding(
                () -> Estilos.colorDespachador(despachador.getEstado()), despachador.estadoProperty()));

        Text id = Estilos.texto("D" + despachador.id(), 10, Color.web("#111"), true);
        id.setX(-9);
        id.setY(4);

        Text insignia = Estilos.texto("", 10, Estilos.TEXTO, true);
        insignia.setY(-18);
        insignia.setX(-14);
        insignia.textProperty().bind(Bindings.createStringBinding(
                () -> Estilos.insigniaDespachador(despachador.getEstado()), despachador.estadoProperty()));
        insignia.fillProperty().bind(cuerpo.fillProperty());

        Point2D inicio = lugarCaseta(despachador.id() - 1);
        return FXGL.entityBuilder()
                .at(inicio.getX(), inicio.getY())
                .view(new Group(cuerpo, id, insignia))
                .zIndex(Z_DESPACHADOR)
                .with(new DespachadorComponent(despachador, vm))
                .buildAndAttach();
    }

    static Entity crearPipa(ActorViewModel<EstadoPipa> pipa, SimulacionViewModel vm) {
        Rectangle cisterna = new Rectangle(-52, -12, 78, 24);
        cisterna.setArcWidth(18);
        cisterna.setArcHeight(18);
        cisterna.setFill(Color.web("#bdc3c7"));
        cisterna.setStroke(Color.web("#7f8c8d"));

        Rectangle cabina = new Rectangle(28, -12, 24, 24);
        cabina.setArcWidth(6);
        cabina.setArcHeight(6);
        cabina.setFill(Color.web("#d35400"));

        Text id = Estilos.texto("P" + pipa.id(), 11, Color.web("#2c3e50"), true);
        id.setX(-24);
        id.setY(4);

        Text insignia = Estilos.texto("", 10, Estilos.AVISO, true);
        insignia.setX(-50);
        insignia.setY(-17);
        insignia.textProperty().bind(Bindings.createStringBinding(
                () -> Estilos.insigniaPipa(pipa.getEstado()), pipa.estadoProperty()));

        double hastaElTanque = PUNTO_DESCARGA.getX() - (TANQUE_X + TANQUE_W);
        Line manguera = new Line(-52, 0, -hastaElTanque + 4, 0);
        manguera.setStroke(Estilos.AVISO);
        manguera.setStrokeWidth(4);
        manguera.getStrokeDashArray().setAll(8.0, 5.0);
        manguera.visibleProperty().bind(pipa.estadoProperty().isEqualTo(EstadoPipa.DESCARGANDO));

        Point2D inicio = lugarBase(pipa.id() - 1);
        return FXGL.entityBuilder()
                .at(inicio.getX(), inicio.getY())
                .view(new Group(manguera, cisterna, cabina, id, insignia))
                .zIndex(Z_PIPA)
                .with(new PipaComponent(pipa, vm))
                .buildAndAttach();
    }

    static Entity crearBomba(BombaViewModel bomba, SimulacionViewModel vm) {
        Rectangle isla = new Rectangle(-32, -18, 64, 36);
        isla.setArcWidth(8);
        isla.setArcHeight(8);
        isla.setStroke(Color.web("#ecf0f1"));
        isla.setStrokeWidth(1.5);
        isla.fillProperty().bind(Bindings.createObjectBinding(() -> {
            if (vm.bombasBloqueadasProperty().get() && !bomba.isOcupada()) {
                return Estilos.BLOQUEADA;
            }
            return bomba.isOcupada() ? Estilos.OCUPADA : Estilos.LIBRE;
        }, bomba.ocupadaProperty(), vm.bombasBloqueadasProperty()));

        Text nombre = Estilos.texto("Bomba " + (bomba.indice() + 1), 11, Color.WHITE, true);
        nombre.setX(-26);
        nombre.setY(-3);
        Text estado = Estilos.texto("", 10, Color.WHITE, false);
        estado.setX(-26);
        estado.setY(11);
        estado.textProperty().bind(Bindings.createStringBinding(
                () -> bomba.isOcupada() ? "auto " + bomba.autoIdProperty().get() : "libre",
                bomba.ocupadaProperty(), bomba.autoIdProperty()));

        Point2D p = posicionBomba(bomba.indice());
        return FXGL.entityBuilder()
                .at(p.getX(), p.getY())
                .view(new Group(isla, nombre, estado))
                .zIndex(Z_RECURSO)
                .buildAndAttach();
    }

    static Entity crearTanque(SimulacionViewModel vm) {
        Rectangle fondo = new Rectangle(0, 0, TANQUE_W, TANQUE_H);
        fondo.setArcWidth(TANQUE_H);
        fondo.setArcHeight(TANQUE_H);
        fondo.setFill(Color.web("#11161b"));
        fondo.setStroke(Color.web("#95a5a6"));
        fondo.setStrokeWidth(2);

        Rectangle contenido = new Rectangle(0, 0, 0, TANQUE_H);
        contenido.setArcWidth(TANQUE_H);
        contenido.setArcHeight(TANQUE_H);
        contenido.widthProperty().bind(Bindings.createDoubleBinding(
                () -> TANQUE_W * fraccion(vm.nivelTanqueProperty().get(), vm.capacidadTanqueProperty().get()),
                vm.nivelTanqueProperty(), vm.capacidadTanqueProperty()));
        contenido.fillProperty().bind(Bindings.createObjectBinding(() -> {
            double nivel = vm.nivelTanqueProperty().get();
            if (nivel <= vm.umbralTanqueProperty().get() * 0.4) {
                return Estilos.OCUPADA;
            }
            return nivel <= vm.umbralTanqueProperty().get() ? Estilos.AVISO : Color.web("#2980b9");
        }, vm.nivelTanqueProperty(), vm.umbralTanqueProperty()));

        Line umbral = new Line(0, -6, 0, TANQUE_H + 6);
        umbral.setStroke(Color.web("#ecf0f1"));
        umbral.getStrokeDashArray().setAll(4.0, 3.0);
        umbral.startXProperty().bind(Bindings.createDoubleBinding(
                () -> TANQUE_W * fraccion(vm.umbralTanqueProperty().get(), vm.capacidadTanqueProperty().get()),
                vm.umbralTanqueProperty(), vm.capacidadTanqueProperty()));
        umbral.endXProperty().bind(umbral.startXProperty());

        Text etiquetaUmbral = Estilos.texto("umbral", 10, Estilos.TEXTO_TENUE, false);
        etiquetaUmbral.setY(TANQUE_H + 18);
        etiquetaUmbral.xProperty().bind(umbral.startXProperty().subtract(16));

        Text titulo = Estilos.texto("", 13, Estilos.TEXTO, true);
        titulo.setY(-10);
        titulo.textProperty().bind(Bindings.createStringBinding(
                () -> Estilos.formato("Tanque: %.0f / %.0f L", vm.nivelTanqueProperty().get(),
                        vm.capacidadTanqueProperty().get()),
                vm.nivelTanqueProperty(), vm.capacidadTanqueProperty()));

        return FXGL.entityBuilder()
                .at(TANQUE_X, TANQUE_Y)
                .view(new Group(fondo, contenido, umbral, etiquetaUmbral, titulo))
                .zIndex(Z_RECURSO)
                .buildAndAttach();
    }

    private static double fraccion(double valor, double total) {
        return total <= 0 ? 0 : Math.max(0, Math.min(1, valor / total));
    }

    static Entity crearEscenario(SimulacionViewModel vm, int capacidadFila) {
        Group g = new Group();

        Rectangle asfalto = new Rectangle(0, ALTO_BARRA, ANCHO_ESCENA, ALTO - ALTO_BARRA);
        asfalto.setFill(Estilos.ASFALTO);
        g.getChildren().add(asfalto);

        g.getChildren().add(caja(CASETA_X, CASETA_Y, CASETA_W, CASETA_H, "Caseta de despachadores"));
        g.getChildren().add(caja(BASE_X, BASE_Y, BASE_W, BASE_H, "Base de pipas"));

        g.getChildren().add(carril(Y_SALIDA, "Salida →"));
        g.getChildren().add(carril(Y_CARRIL_ENTRADA, "Entrada →"));
        g.getChildren().add(carril(Y_DE_PASO, "Autos que no caben en la fila pasan de largo →"));

        for (int i = 0; i < capacidadFila; i++) {
            Point2D lugar = lugarFila(i);
            Rectangle marca = new Rectangle(lugar.getX() - 29, lugar.getY() - 17, 58, 34);
            marca.setArcWidth(10);
            marca.setArcHeight(10);
            marca.setFill(Color.TRANSPARENT);
            marca.setStroke(Estilos.LINEA);
            marca.getStrokeDashArray().setAll(5.0, 4.0);
            g.getChildren().add(marca);
        }
        Text tituloFila = Estilos.texto("", 13, Estilos.TEXTO, true);
        tituloFila.setVisible(capacidadFila > 0);
        tituloFila.setX(lugarFila(Math.max(0, capacidadFila - 1)).getX() - 29);
        tituloFila.setY(Y_FILA - 26);
        tituloFila.textProperty().bind(Bindings.createStringBinding(
                () -> Estilos.formato("Fila de espera: %d / %d lugares", vm.autosEnFilaBinding().get(), capacidadFila),
                vm.autosEnFilaBinding()));
        g.getChildren().add(tituloFila);

        Text aviso = Estilos.texto("PIPA EN TURNO: no se inician despachos nuevos", 14, Estilos.AVISO, true);
        aviso.setX(xBomba(0) - 30);
        aviso.setY(Y_BOMBAS - 34);
        aviso.visibleProperty().bind(vm.bombasBloqueadasProperty());
        g.getChildren().add(aviso);

        return FXGL.entityBuilder().at(0, 0).view(g).zIndex(Z_ESCENARIO).buildAndAttach();
    }

    private static Group caja(double x, double y, double w, double h, String titulo) {
        Rectangle r = new Rectangle(x, y, w, h);
        r.setArcWidth(12);
        r.setArcHeight(12);
        r.setFill(Color.web("#232830"));
        r.setStroke(Estilos.LINEA);
        Text t = Estilos.texto(titulo, 12, Estilos.TEXTO_TENUE, true);
        t.setX(x + 10);
        t.setY(y + 20);
        return new Group(r, t);
    }

    private static Group carril(double y, String titulo) {
        Line borde = new Line(0, y + 21, ANCHO_ESCENA, y + 21);
        borde.setStroke(Estilos.LINEA);
        borde.getStrokeDashArray().setAll(14.0, 10.0);
        Text t = Estilos.texto(titulo, 11, Estilos.TEXTO_TENUE, false);
        t.setX(10);
        t.setY(y + 34);
        return new Group(borde, t);
    }
}
