package gasolinera.model.eventos;

@FunctionalInterface
public interface SimulacionListener {
    void onEvento(EventoSimulacion evento);
}
