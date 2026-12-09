package gasolinera.viewmodel;

import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;

public final class BombaViewModel {

    private final int indice;
    private final ReadOnlyBooleanWrapper ocupada = new ReadOnlyBooleanWrapper(false);
    private final ReadOnlyIntegerWrapper autoId = new ReadOnlyIntegerWrapper(0);

    BombaViewModel(int indice) {
        this.indice = indice;
    }

    public int indice() {
        return indice;
    }

    public ReadOnlyBooleanProperty ocupadaProperty() {
        return ocupada.getReadOnlyProperty();
    }

    public boolean isOcupada() {
        return ocupada.get();
    }

    public ReadOnlyIntegerProperty autoIdProperty() {
        return autoId.getReadOnlyProperty();
    }

    void ocupar(int auto) {
        autoId.set(auto);
        ocupada.set(true);
    }

    void liberar() {
        ocupada.set(false);
        autoId.set(0);
    }
}
