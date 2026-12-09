package gasolinera.viewmodel;

import gasolinera.model.EstadoSimulacion;
import gasolinera.model.ResumenEstadisticas;
import gasolinera.model.actores.EstadoAuto;
import gasolinera.model.actores.EstadoDespachador;
import gasolinera.model.actores.EstadoPipa;
import gasolinera.model.eventos.EventoSimulacion;
import gasolinera.model.eventos.EventoSimulacion.AutoCambioEstado;
import gasolinera.model.eventos.EventoSimulacion.DespachadorCambioEstado;
import gasolinera.model.eventos.EventoSimulacion.NivelTanqueCambio;
import gasolinera.model.eventos.EventoSimulacion.PipaCambioEstado;
import gasolinera.model.eventos.EventoSimulacion.SimulacionTerminada;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimulacionViewModelTest {

    private MotorFalso motor;
    private SimulacionViewModel vm;

    @BeforeEach
    void crear() {
        vm = new SimulacionViewModel(config -> motor = new MotorFalso(config), Runnable::run);
    }

    private void iniciarCon(int bombas, int despachadores, int pipas) {
        vm.campoProperty(CampoConfiguracion.NUM_BOMBAS).set(String.valueOf(bombas));
        vm.campoProperty(CampoConfiguracion.NUM_DESPACHADORES).set(String.valueOf(despachadores));
        vm.campoProperty(CampoConfiguracion.NUM_PIPAS).set(String.valueOf(pipas));
        assertTrue(vm.iniciar());
    }

    @Test
    void laConfiguracionPorDefectoEsValida() {
        assertTrue(vm.configValidaProperty().get(), vm.getErroresConfig().toString());
        assertTrue(vm.getErroresConfig().isEmpty());
    }

    @Test
    void valoresNoNumericosOFueraDeRangoInvalidanLaConfiguracionYNoSePuedeIniciar() {
        vm.campoProperty(CampoConfiguracion.NUM_AUTOS).set("muchos");
        assertFalse(vm.configValidaProperty().get());
        assertTrue(vm.getErroresConfig().getFirst().contains("Autos a generar"));
        assertFalse(vm.iniciar(), "No debe iniciar con datos inválidos");
        assertNull(motor, "No debe crearse el modelo");

        vm.campoProperty(CampoConfiguracion.NUM_AUTOS).set("10");
        vm.campoProperty(CampoConfiguracion.UMBRAL_RECARGA).set("10");
        assertFalse(vm.configValidaProperty().get());

        vm.restaurarValoresPorDefecto();
        assertTrue(vm.configValidaProperty().get());
    }

    @Test
    void iniciarCreaElModeloConLosParametrosCapturadosYLoArranca() {
        vm.campoProperty(CampoConfiguracion.NUM_AUTOS).set("12");
        vm.velocidadProperty().set(2.0);
        iniciarCon(3, 2, 1);

        assertEquals(12, motor.config.numAutos());
        assertEquals(3, motor.config.numBombas());
        assertEquals(List.of("velocidad 2.0", "iniciar"), motor.comandos);
        assertEquals(EstadoSimulacion.EJECUTANDO, vm.getEstado());
        assertEquals(3, vm.getBombas().size());
        assertEquals(2, vm.getDespachadores().size());
        assertEquals(1, vm.getPipas().size());
        assertFalse(vm.iniciar(), "No se puede iniciar dos veces");
    }

    @Test
    void pausarReanudarVelocidadYDetenerSeDelegandAlModelo() {
        iniciarCon(2, 2, 1);
        motor.comandos.clear();

        vm.pausar();
        assertEquals(EstadoSimulacion.PAUSADA, vm.getEstado());
        vm.velocidadProperty().set(4.0);
        vm.reanudar();
        assertEquals(EstadoSimulacion.EJECUTANDO, vm.getEstado());
        vm.detener();

        assertEquals(List.of("pausar", "velocidad 4.0", "reanudar", "detener"), motor.comandos);
    }

    @Test
    void losEventosDeUnAutoActualizanFilaBombasYContadores() {
        iniciarCon(2, 1, 1);

        motor.emitir(new AutoCambioEstado(1, 7, EstadoAuto.EN_FILA, EventoSimulacion.SIN_BOMBA, 30));
        assertEquals(1, vm.autosEnFilaBinding().get());
        assertEquals(1, vm.getAutos().size());

        motor.emitir(new AutoCambioEstado(2, 7, EstadoAuto.EN_BOMBA, 1, 30));
        assertEquals(0, vm.autosEnFilaBinding().get());
        assertTrue(vm.getBombas().get(1).isOcupada());
        assertEquals(EstadoAuto.EN_BOMBA, vm.getAutos().getFirst().getEstado());

        motor.emitir(new DespachadorCambioEstado(3, 1, EstadoDespachador.DESPACHANDO, 1, 7));
        assertEquals(EstadoAuto.CARGANDO, vm.getAutos().getFirst().getEstado(), "Derivado del despachador");
        assertEquals(EstadoDespachador.DESPACHANDO, vm.getDespachadores().getFirst().getEstado());

        motor.emitir(new DespachadorCambioEstado(4, 1, EstadoDespachador.COBRANDO, 1, 7));
        assertEquals(30, vm.litrosVendidosProperty().get(), 1e-9);

        motor.emitir(new AutoCambioEstado(5, 7, EstadoAuto.ATENDIDO, 1, 30));
        assertFalse(vm.getBombas().get(1).isOcupada());
        assertEquals(1, vm.autosAtendidosProperty().get());
        assertTrue(vm.getAutos().isEmpty());
        assertEquals(5, vm.tiempoProperty().get(), 1e-9);
    }

    @Test
    void unAutoQueSeVaCuentaComoPerdido() {
        iniciarCon(1, 1, 1);
        motor.emitir(new AutoCambioEstado(1, 3, EstadoAuto.SE_FUE, EventoSimulacion.SIN_BOMBA, 25));
        assertEquals(1, vm.autosPerdidosProperty().get());
        assertEquals(1, vm.autosLlegadosProperty().get());
        assertTrue(vm.getAutos().isEmpty());
    }

    @Test
    void unNivelDelTanqueQueLlegaTardeSeIgnora() {
        iniciarCon(1, 1, 1);
        motor.emitir(new NivelTanqueCambio(1, 5, 200, 600));
        motor.emitir(new NivelTanqueCambio(1, 4, 250, 600));
        assertEquals(200, vm.nivelTanqueProperty().get(), 1e-9);
    }

    @Test
    void laPipaDescargandoBloqueaLasBombas() {
        iniciarCon(1, 1, 1);
        motor.emitir(new PipaCambioEstado(1, 1, EstadoPipa.ESPERANDO_DESCARGA, 0));
        assertTrue(vm.bombasBloqueadasProperty().get());
        motor.emitir(new PipaCambioEstado(2, 1, EstadoPipa.REGRESANDO, 0));
        assertFalse(vm.bombasBloqueadasProperty().get());
    }

    @Test
    void alTerminarMuestraElResumenYPermiteOtraConfiguracion() {
        iniciarCon(2, 1, 1);
        ResumenEstadisticas r = new ResumenEstadisticas(60, 10, 8, 2, 300, 1.5, 4, 9,
                List.of(0.5, 0.4), 8, 1, 2, 800, 150);
        motor.emitir(new SimulacionTerminada(60, r));

        assertEquals(EstadoSimulacion.TERMINADA, vm.getEstado());
        assertNotNull(vm.resumenProperty().get());
        assertEquals(8, vm.resumenProperty().get().autosAtendidos());

        vm.nuevaConfiguracion();
        assertEquals(EstadoSimulacion.LISTA, vm.getEstado());
    }

    @Test
    void laBitacoraRegistraQuienOcupaYLiberaCadaRecurso() {
        iniciarCon(2, 1, 1);
        motor.emitir(new AutoCambioEstado(1, 4, EstadoAuto.EN_FILA, EventoSimulacion.SIN_BOMBA, 30));
        motor.emitir(new AutoCambioEstado(2, 4, EstadoAuto.EN_BOMBA, 0, 30));
        motor.emitir(new AutoCambioEstado(3, 4, EstadoAuto.ATENDIDO, 0, 30));

        assertTrue(vm.getBitacora().getFirst().contains("Auto 4 liberó la bomba 1"));
        assertTrue(vm.getBitacora().stream().anyMatch(l -> l.contains("Auto 4 ocupó la bomba 1")));
    }
}
