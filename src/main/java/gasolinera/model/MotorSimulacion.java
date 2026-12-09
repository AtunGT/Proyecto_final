package gasolinera.model;

import gasolinera.model.eventos.SimulacionListener;

public interface MotorSimulacion {

    void agregarListener(SimulacionListener listener);

    void iniciar();

    void pausar();

    void reanudar();

    void setVelocidad(double factor);

    void detener();
}
