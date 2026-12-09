package gasolinera.viewmodel;

import gasolinera.model.eventos.EventoSimulacion;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;

public final class ActorViewModel<E extends Enum<E>> {

    private final int id;
    private final double litros;
    private final ReadOnlyObjectWrapper<E> estado;
    private final ReadOnlyIntegerWrapper bomba = new ReadOnlyIntegerWrapper(EventoSimulacion.SIN_BOMBA);

    ActorViewModel(int id, E estadoInicial, double litros) {
        this.id = id;
        this.litros = litros;
        this.estado = new ReadOnlyObjectWrapper<>(estadoInicial);
    }

    public int id() {
        return id;
    }

    public double litros() {
        return litros;
    }

    public ReadOnlyObjectProperty<E> estadoProperty() {
        return estado.getReadOnlyProperty();
    }

    public E getEstado() {
        return estado.get();
    }

    public ReadOnlyIntegerProperty bombaProperty() {
        return bomba.getReadOnlyProperty();
    }

    public int getBomba() {
        return bomba.get();
    }

    void actualizar(E nuevoEstado, int nuevaBomba) {
        bomba.set(nuevaBomba);
        estado.set(nuevoEstado);
    }
}
