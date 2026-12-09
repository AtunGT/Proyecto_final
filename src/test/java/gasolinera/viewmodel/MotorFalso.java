package gasolinera.viewmodel;

import gasolinera.model.ConfiguracionSimulacion;
import gasolinera.model.MotorSimulacion;
import gasolinera.model.eventos.EventoSimulacion;
import gasolinera.model.eventos.SimulacionListener;

import java.util.ArrayList;
import java.util.List;

class MotorFalso implements MotorSimulacion {

    final ConfiguracionSimulacion config;
    final List<String> comandos = new ArrayList<>();
    double velocidad;
    private final List<SimulacionListener> listeners = new ArrayList<>();

    MotorFalso(ConfiguracionSimulacion config) {
        this.config = config;
    }

    void emitir(EventoSimulacion evento) {
        listeners.forEach(l -> l.onEvento(evento));
    }

    @Override
    public void agregarListener(SimulacionListener listener) {
        listeners.add(listener);
    }

    @Override
    public void iniciar() {
        comandos.add("iniciar");
    }

    @Override
    public void pausar() {
        comandos.add("pausar");
    }

    @Override
    public void reanudar() {
        comandos.add("reanudar");
    }

    @Override
    public void setVelocidad(double factor) {
        velocidad = factor;
        comandos.add("velocidad " + factor);
    }

    @Override
    public void detener() {
        comandos.add("detener");
    }
}
