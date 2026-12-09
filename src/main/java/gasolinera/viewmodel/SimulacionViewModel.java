package gasolinera.viewmodel;

import gasolinera.model.ConfiguracionSimulacion;
import gasolinera.model.EstadoSimulacion;
import gasolinera.model.MotorSimulacion;
import gasolinera.model.ResumenEstadisticas;
import gasolinera.model.actores.EstadoAuto;
import gasolinera.model.actores.EstadoDespachador;
import gasolinera.model.actores.EstadoPipa;
import gasolinera.model.eventos.EventoSimulacion;
import gasolinera.model.eventos.EventoSimulacion.AutoCambioEstado;
import gasolinera.model.eventos.EventoSimulacion.DespachadorCambioEstado;
import gasolinera.model.eventos.EventoSimulacion.NivelTanqueCambio;
import gasolinera.model.eventos.EventoSimulacion.PipaCambioEstado;
import gasolinera.model.eventos.EventoSimulacion.SimulacionIniciada;
import gasolinera.model.eventos.EventoSimulacion.SimulacionTerminada;
import gasolinera.model.eventos.SimulacionListener;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.IntegerBinding;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.function.Function;

public final class SimulacionViewModel implements SimulacionListener {

    public static final List<Double> VELOCIDADES = List.of(0.5, 1.0, 2.0, 4.0);
    static final int MAX_BITACORA = 300;

    private final Function<ConfiguracionSimulacion, MotorSimulacion> fabricaMotor;
    private final Executor hiloUI;
    private MotorSimulacion motor;

    private final Map<CampoConfiguracion, StringProperty> campos = new EnumMap<>(CampoConfiguracion.class);
    private final ObservableList<String> erroresConfig = FXCollections.observableArrayList();
    private final ReadOnlyBooleanWrapper configValida = new ReadOnlyBooleanWrapper();

    private final ReadOnlyObjectWrapper<EstadoSimulacion> estado = new ReadOnlyObjectWrapper<>(EstadoSimulacion.LISTA);
    private final DoubleProperty velocidad = new SimpleDoubleProperty(1.0);
    private final ReadOnlyDoubleWrapper tiempo = new ReadOnlyDoubleWrapper();
    private final ReadOnlyDoubleWrapper nivelTanque = new ReadOnlyDoubleWrapper();
    private final ReadOnlyDoubleWrapper capacidadTanque = new ReadOnlyDoubleWrapper(1);
    private final ReadOnlyDoubleWrapper umbralTanque = new ReadOnlyDoubleWrapper();
    private final ReadOnlyBooleanWrapper bombasBloqueadas = new ReadOnlyBooleanWrapper();
    private final ReadOnlyIntegerWrapper autosLlegados = new ReadOnlyIntegerWrapper();
    private final ReadOnlyIntegerWrapper autosAtendidos = new ReadOnlyIntegerWrapper();
    private final ReadOnlyIntegerWrapper autosPerdidos = new ReadOnlyIntegerWrapper();
    private final ReadOnlyIntegerWrapper capacidadFila = new ReadOnlyIntegerWrapper();
    private final ReadOnlyIntegerWrapper bombasOcupadas = new ReadOnlyIntegerWrapper();
    private final ReadOnlyDoubleWrapper litrosVendidos = new ReadOnlyDoubleWrapper();
    private final ReadOnlyObjectWrapper<ResumenEstadisticas> resumen = new ReadOnlyObjectWrapper<>();

    private final ObservableList<ActorViewModel<EstadoAuto>> autos = FXCollections.observableArrayList();
    private final ObservableList<ActorViewModel<EstadoAuto>> fila = FXCollections.observableArrayList();
    private final ObservableList<ActorViewModel<EstadoDespachador>> despachadores = FXCollections.observableArrayList();
    private final ObservableList<ActorViewModel<EstadoPipa>> pipas = FXCollections.observableArrayList();
    private final ObservableList<BombaViewModel> bombas = FXCollections.observableArrayList();
    private final ObservableList<String> bitacora = FXCollections.observableArrayList();
    private final IntegerBinding autosEnFila = Bindings.size(fila);

    private final ObservableList<String> erroresSoloLectura = FXCollections.unmodifiableObservableList(erroresConfig);
    private final ObservableList<ActorViewModel<EstadoAuto>> autosSoloLectura = FXCollections.unmodifiableObservableList(autos);
    private final ObservableList<ActorViewModel<EstadoAuto>> filaSoloLectura = FXCollections.unmodifiableObservableList(fila);
    private final ObservableList<ActorViewModel<EstadoDespachador>> despachadoresSoloLectura =
            FXCollections.unmodifiableObservableList(despachadores);
    private final ObservableList<ActorViewModel<EstadoPipa>> pipasSoloLectura = FXCollections.unmodifiableObservableList(pipas);
    private final ObservableList<BombaViewModel> bombasSoloLectura = FXCollections.unmodifiableObservableList(bombas);
    private final ObservableList<String> bitacoraSoloLectura = FXCollections.unmodifiableObservableList(bitacora);

    private final Map<Integer, ActorViewModel<EstadoAuto>> autosPorId = new HashMap<>();
    private long versionNivel = Long.MIN_VALUE;

    public SimulacionViewModel(Function<ConfiguracionSimulacion, MotorSimulacion> fabricaMotor, Executor hiloUI) {
        this.fabricaMotor = fabricaMotor;
        this.hiloUI = hiloUI;
        ConfiguracionSimulacion porDefecto = ConfiguracionSimulacion.porDefecto();
        for (CampoConfiguracion campo : CampoConfiguracion.values()) {
            StringProperty texto = new SimpleStringProperty(campo.texto(porDefecto));
            texto.addListener((obs, viejo, nuevo) -> validar());
            campos.put(campo, texto);
        }
        velocidad.addListener((obs, vieja, nueva) -> {
            if (motor != null && estaEnCurso()) {
                motor.setVelocidad(nueva.doubleValue());
            }
        });
        validar();
    }

    public boolean iniciar() {
        if (estado.get() != EstadoSimulacion.LISTA || !configValida.get()) {
            return false;
        }
        ConfiguracionSimulacion config = construirConfiguracion();
        prepararCorrida(config);
        motor = fabricaMotor.apply(config);
        motor.agregarListener(this);
        motor.setVelocidad(velocidad.get());
        estado.set(EstadoSimulacion.EJECUTANDO);
        motor.iniciar();
        return true;
    }

    public void pausar() {
        if (estado.get() == EstadoSimulacion.EJECUTANDO) {
            motor.pausar();
            estado.set(EstadoSimulacion.PAUSADA);
            registrar("Simulación en pausa");
        }
    }

    public void reanudar() {
        if (estado.get() == EstadoSimulacion.PAUSADA) {
            motor.reanudar();
            estado.set(EstadoSimulacion.EJECUTANDO);
            registrar("Simulación reanudada");
        }
    }

    public void alternarPausa() {
        if (estado.get() == EstadoSimulacion.EJECUTANDO) {
            pausar();
        } else {
            reanudar();
        }
    }

    public void detener() {
        if (motor != null && estaEnCurso()) {
            registrar("Deteniendo la simulación…");
            motor.detener();
        }
    }

    public void nuevaConfiguracion() {
        if (estado.get() == EstadoSimulacion.TERMINADA) {
            motor = null;
            estado.set(EstadoSimulacion.LISTA);
        }
    }

    public void cerrar() {
        if (motor != null) {
            motor.detener();
        }
    }

    public void restaurarValoresPorDefecto() {
        ConfiguracionSimulacion porDefecto = ConfiguracionSimulacion.porDefecto();
        campos.forEach((campo, texto) -> texto.set(campo.texto(porDefecto)));
    }

    @Override
    public void onEvento(EventoSimulacion evento) {
        hiloUI.execute(() -> aplicar(evento));
    }

    private void aplicar(EventoSimulacion evento) {
        tiempo.set(Math.max(tiempo.get(), evento.tiempo()));
        switch (evento) {
            case SimulacionIniciada s -> registrar("Simulación iniciada");
            case AutoCambioEstado a -> aplicarAuto(a);
            case DespachadorCambioEstado d -> aplicarDespachador(d);
            case PipaCambioEstado p -> aplicarPipa(p);
            case NivelTanqueCambio n -> aplicarNivel(n);
            case SimulacionTerminada t -> {
                resumen.set(t.resumen());
                estado.set(EstadoSimulacion.TERMINADA);
                registrar("Simulación terminada");
            }
        }
    }

    private void aplicarAuto(AutoCambioEstado e) {
        switch (e.estado()) {
            case EN_FILA -> {
                ActorViewModel<EstadoAuto> auto = new ActorViewModel<>(e.autoId(), EstadoAuto.EN_FILA, e.litros());
                autosPorId.put(e.autoId(), auto);
                autos.add(auto);
                fila.add(auto);
                autosLlegados.set(autosLlegados.get() + 1);
                registrar("Auto %d llegó y se formó (pide %.0f L)", e.autoId(), e.litros());
            }
            case SE_FUE -> {
                ActorViewModel<EstadoAuto> auto = new ActorViewModel<>(e.autoId(), EstadoAuto.SE_FUE, e.litros());
                autos.add(auto);
                autos.remove(auto);
                autosLlegados.set(autosLlegados.get() + 1);
                autosPerdidos.set(autosPerdidos.get() + 1);
                registrar("Auto %d se fue: la fila estaba llena", e.autoId());
            }
            case EN_BOMBA -> {
                ActorViewModel<EstadoAuto> auto = autosPorId.get(e.autoId());
                if (auto != null) {
                    fila.remove(auto);
                    auto.actualizar(EstadoAuto.EN_BOMBA, e.bomba());
                }
                bombas.get(e.bomba()).ocupar(e.autoId());
                bombasOcupadas.set(bombasOcupadas.get() + 1);
                registrar("Auto %d ocupó la bomba %d", e.autoId(), e.bomba() + 1);
            }
            case ATENDIDO -> {
                ActorViewModel<EstadoAuto> auto = autosPorId.remove(e.autoId());
                if (auto != null) {
                    auto.actualizar(EstadoAuto.ATENDIDO, e.bomba());
                    autos.remove(auto);
                }
                bombas.get(e.bomba()).liberar();
                bombasOcupadas.set(bombasOcupadas.get() - 1);
                autosAtendidos.set(autosAtendidos.get() + 1);
                registrar("Auto %d liberó la bomba %d y salió", e.autoId(), e.bomba() + 1);
            }
            case CARGANDO -> {
            }
        }
    }

    private void aplicarDespachador(DespachadorCambioEstado e) {
        ActorViewModel<EstadoDespachador> despachador = despachadores.get(e.despachadorId() - 1);
        despachador.actualizar(e.estado(), e.bomba());
        ActorViewModel<EstadoAuto> auto = autosPorId.get(e.autoId());
        switch (e.estado()) {
            case DORMIDO -> registrar("Despachador %d duerme: no hay autos", e.despachadorId());
            case CAMINANDO -> registrar("Despachador %d va a la bomba %d (auto %d)",
                    e.despachadorId(), e.bomba() + 1, e.autoId());
            case ESPERANDO_COMBUSTIBLE -> registrar("Despachador %d espera combustible en la bomba %d",
                    e.despachadorId(), e.bomba() + 1);
            case DESPACHANDO -> {
                if (auto != null) {
                    auto.actualizar(EstadoAuto.CARGANDO, e.bomba());
                }
                registrar("Despachador %d despacha al auto %d", e.despachadorId(), e.autoId());
            }
            case COBRANDO -> {
                if (auto != null) {
                    litrosVendidos.set(litrosVendidos.get() + auto.litros());
                }
                registrar("Despachador %d cobra al auto %d", e.despachadorId(), e.autoId());
            }
        }
    }

    private void aplicarPipa(PipaCambioEstado e) {
        pipas.get(e.pipaId() - 1).actualizar(e.estado(), EventoSimulacion.SIN_BOMBA);
        bombasBloqueadas.set(pipas.stream().anyMatch(p ->
                p.getEstado() == EstadoPipa.ESPERANDO_DESCARGA || p.getEstado() == EstadoPipa.DESCARGANDO));
        switch (e.estado()) {
            case EN_BASE -> registrar("Pipa %d en la base", e.pipaId());
            case EN_CAMINO -> registrar("Pipa %d llamada: tanque bajo el umbral", e.pipaId());
            case ESPERANDO_DESCARGA -> registrar("Pipa %d llegó: bombas bloqueadas, espera los despachos en curso", e.pipaId());
            case DESCARGANDO -> registrar("Pipa %d descarga %.0f L con acceso exclusivo", e.pipaId(), e.litros());
            case REGRESANDO -> registrar("Pipa %d terminó y regresa a la base", e.pipaId());
        }
    }

    private void aplicarNivel(NivelTanqueCambio e) {
        if (e.version() > versionNivel) {
            versionNivel = e.version();
            nivelTanque.set(e.nivel());
        }
    }

    private boolean estaEnCurso() {
        return estado.get() == EstadoSimulacion.EJECUTANDO || estado.get() == EstadoSimulacion.PAUSADA;
    }

    private void prepararCorrida(ConfiguracionSimulacion config) {
        autos.clear();
        fila.clear();
        autosPorId.clear();
        bitacora.clear();
        resumen.set(null);
        tiempo.set(0);
        autosLlegados.set(0);
        autosAtendidos.set(0);
        autosPerdidos.set(0);
        litrosVendidos.set(0);
        bombasOcupadas.set(0);
        bombasBloqueadas.set(false);
        versionNivel = Long.MIN_VALUE;
        capacidadTanque.set(config.capacidadTanque());
        umbralTanque.set(config.umbralRecarga());
        nivelTanque.set(config.nivelInicial());
        capacidadFila.set(config.capacidadFila());

        List<BombaViewModel> nuevasBombas = new ArrayList<>();
        for (int i = 0; i < config.numBombas(); i++) {
            nuevasBombas.add(new BombaViewModel(i));
        }
        bombas.setAll(nuevasBombas);

        List<ActorViewModel<EstadoDespachador>> nuevosDespachadores = new ArrayList<>();
        for (int i = 1; i <= config.numDespachadores(); i++) {
            nuevosDespachadores.add(new ActorViewModel<>(i, EstadoDespachador.DORMIDO, 0));
        }
        despachadores.setAll(nuevosDespachadores);

        List<ActorViewModel<EstadoPipa>> nuevasPipas = new ArrayList<>();
        for (int i = 1; i <= config.numPipas(); i++) {
            nuevasPipas.add(new ActorViewModel<>(i, EstadoPipa.EN_BASE, 0));
        }
        pipas.setAll(nuevasPipas);
    }

    private void registrar(String formato, Object... args) {
        String texto = String.format(Locale.ROOT, formato, args);
        bitacora.add(0, String.format(Locale.ROOT, "[%6.1f s] %s", tiempo.get(), texto));
        if (bitacora.size() > MAX_BITACORA) {
            bitacora.remove(MAX_BITACORA, bitacora.size());
        }
    }

    private void validar() {
        List<String> errores = new ArrayList<>();
        Map<CampoConfiguracion, Double> valores = leerCampos(errores);
        if (errores.isEmpty()) {
            errores.addAll(crearConfiguracion(valores).validar());
        }
        erroresConfig.setAll(errores);
        configValida.set(errores.isEmpty());
    }

    private Map<CampoConfiguracion, Double> leerCampos(List<String> errores) {
        Map<CampoConfiguracion, Double> valores = new EnumMap<>(CampoConfiguracion.class);
        for (CampoConfiguracion campo : CampoConfiguracion.values()) {
            String texto = campos.get(campo).get();
            try {
                double valor = campo.esEntero()
                        ? Integer.parseInt(texto.trim())
                        : Double.parseDouble(texto.trim().replace(',', '.'));
                valores.put(campo, valor);
            } catch (NumberFormatException | NullPointerException ex) {
                errores.add(campo.etiqueta() + ": \"" + texto + "\" no es "
                        + (campo.esEntero() ? "un número entero." : "un número."));
            }
        }
        return valores;
    }

    ConfiguracionSimulacion construirConfiguracion() {
        List<String> errores = new ArrayList<>();
        Map<CampoConfiguracion, Double> valores = leerCampos(errores);
        if (!errores.isEmpty()) {
            throw new IllegalStateException(String.join(" ", errores));
        }
        return crearConfiguracion(valores);
    }

    private static ConfiguracionSimulacion crearConfiguracion(Map<CampoConfiguracion, Double> v) {
        return new ConfiguracionSimulacion(
                v.get(CampoConfiguracion.NUM_AUTOS).intValue(),
                v.get(CampoConfiguracion.NUM_DESPACHADORES).intValue(),
                v.get(CampoConfiguracion.NUM_PIPAS).intValue(),
                v.get(CampoConfiguracion.NUM_BOMBAS).intValue(),
                v.get(CampoConfiguracion.CAPACIDAD_FILA).intValue(),
                v.get(CampoConfiguracion.CAPACIDAD_TANQUE),
                v.get(CampoConfiguracion.NIVEL_INICIAL),
                v.get(CampoConfiguracion.UMBRAL_RECARGA),
                v.get(CampoConfiguracion.LITROS_POR_PIPA),
                v.get(CampoConfiguracion.LITROS_MIN),
                v.get(CampoConfiguracion.LITROS_MAX),
                v.get(CampoConfiguracion.TIEMPO_ENTRE_LLEGADAS),
                v.get(CampoConfiguracion.TIEMPO_DESPACHO),
                v.get(CampoConfiguracion.TIEMPO_DESCARGA),
                v.get(CampoConfiguracion.TIEMPO_VIAJE_PIPA));
    }

    public StringProperty campoProperty(CampoConfiguracion campo) {
        return campos.get(campo);
    }

    public ObservableList<String> getErroresConfig() {
        return erroresSoloLectura;
    }

    public ReadOnlyBooleanProperty configValidaProperty() {
        return configValida.getReadOnlyProperty();
    }

    public ReadOnlyObjectProperty<EstadoSimulacion> estadoProperty() {
        return estado.getReadOnlyProperty();
    }

    public EstadoSimulacion getEstado() {
        return estado.get();
    }

    public DoubleProperty velocidadProperty() {
        return velocidad;
    }

    public ReadOnlyDoubleProperty tiempoProperty() {
        return tiempo.getReadOnlyProperty();
    }

    public ReadOnlyDoubleProperty nivelTanqueProperty() {
        return nivelTanque.getReadOnlyProperty();
    }

    public ReadOnlyDoubleProperty capacidadTanqueProperty() {
        return capacidadTanque.getReadOnlyProperty();
    }

    public ReadOnlyDoubleProperty umbralTanqueProperty() {
        return umbralTanque.getReadOnlyProperty();
    }

    public ReadOnlyBooleanProperty bombasBloqueadasProperty() {
        return bombasBloqueadas.getReadOnlyProperty();
    }

    public ReadOnlyIntegerProperty autosLlegadosProperty() {
        return autosLlegados.getReadOnlyProperty();
    }

    public ReadOnlyIntegerProperty autosAtendidosProperty() {
        return autosAtendidos.getReadOnlyProperty();
    }

    public ReadOnlyIntegerProperty autosPerdidosProperty() {
        return autosPerdidos.getReadOnlyProperty();
    }

    public ReadOnlyIntegerProperty capacidadFilaProperty() {
        return capacidadFila.getReadOnlyProperty();
    }

    public ReadOnlyIntegerProperty bombasOcupadasProperty() {
        return bombasOcupadas.getReadOnlyProperty();
    }

    public IntegerBinding autosEnFilaBinding() {
        return autosEnFila;
    }

    public ReadOnlyDoubleProperty litrosVendidosProperty() {
        return litrosVendidos.getReadOnlyProperty();
    }

    public ReadOnlyObjectProperty<ResumenEstadisticas> resumenProperty() {
        return resumen.getReadOnlyProperty();
    }

    public ObservableList<ActorViewModel<EstadoAuto>> getAutos() {
        return autosSoloLectura;
    }

    public ObservableList<ActorViewModel<EstadoAuto>> getFila() {
        return filaSoloLectura;
    }

    public ObservableList<ActorViewModel<EstadoDespachador>> getDespachadores() {
        return despachadoresSoloLectura;
    }

    public ObservableList<ActorViewModel<EstadoPipa>> getPipas() {
        return pipasSoloLectura;
    }

    public ObservableList<BombaViewModel> getBombas() {
        return bombasSoloLectura;
    }

    public ObservableList<String> getBitacora() {
        return bitacoraSoloLectura;
    }
}
