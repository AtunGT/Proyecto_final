package gasolinera.model.eventos;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class PublicadorEventos {

    private static final Logger LOG = Logger.getLogger(PublicadorEventos.class.getName());

    private final List<SimulacionListener> listeners = new CopyOnWriteArrayList<>();

    public void agregar(SimulacionListener listener) {
        listeners.add(listener);
    }

    public void quitar(SimulacionListener listener) {
        listeners.remove(listener);
    }

    public void publicar(EventoSimulacion evento) {
        for (SimulacionListener listener : listeners) {
            try {
                listener.onEvento(evento);
            } catch (RuntimeException e) {
                LOG.log(Level.WARNING, "Fallo en un observador al recibir " + evento, e);
            }
        }
    }
}
