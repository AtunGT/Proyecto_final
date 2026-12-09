package gasolinera.model;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAccumulator;
import java.util.concurrent.atomic.LongAdder;

public final class Estadisticas {

    private final LongAdder autosLlegados = new LongAdder();
    private final LongAdder autosAtendidos = new LongAdder();
    private final LongAdder autosPerdidos = new LongAdder();
    private final LongAdder autosConBomba = new LongAdder();
    private final LongAdder despachos = new LongAdder();
    private final LongAdder despachosConEspera = new LongAdder();
    private final LongAdder descargas = new LongAdder();
    private final DoubleAdder litrosVendidos = new DoubleAdder();
    private final DoubleAdder litrosDescargados = new DoubleAdder();
    private final DoubleAdder esperaFilaTotal = new DoubleAdder();
    private final DoubleAdder tiempoEnBombaTotal = new DoubleAdder();
    private final LongAccumulator esperaMaximaMs = new LongAccumulator(Long::max, 0);
    private final DoubleAdder[] usoBomba;

    public Estadisticas(int numBombas) {
        usoBomba = new DoubleAdder[numBombas];
        for (int i = 0; i < numBombas; i++) {
            usoBomba[i] = new DoubleAdder();
        }
    }

    public void autoLlego() {
        autosLlegados.increment();
    }

    public void autoPerdido() {
        autosPerdidos.increment();
    }

    public void autoObtuvoBomba(double esperaEnFila) {
        autosConBomba.increment();
        esperaFilaTotal.add(esperaEnFila);
        esperaMaximaMs.accumulate(Math.round(esperaEnFila * 1000));
    }

    public void autoAtendido() {
        autosAtendidos.increment();
    }

    public void bombaUsada(int bomba, double segundos) {
        usoBomba[bomba].add(segundos);
        tiempoEnBombaTotal.add(segundos);
    }

    public void despachoRealizado(double litros, boolean esperoCombustible) {
        despachos.increment();
        litrosVendidos.add(litros);
        if (esperoCombustible) {
            despachosConEspera.increment();
        }
    }

    public void descargaRealizada(double litros) {
        descargas.increment();
        litrosDescargados.add(litros);
    }

    public ResumenEstadisticas resumen(double duracion, double nivelFinal) {
        long conBomba = autosConBomba.sum();
        List<Double> usos = new ArrayList<>(usoBomba.length);
        for (DoubleAdder uso : usoBomba) {
            usos.add(duracion > 0 ? Math.min(1.0, uso.sum() / duracion) : 0.0);
        }
        return new ResumenEstadisticas(
                duracion,
                autosLlegados.sum(),
                autosAtendidos.sum(),
                autosPerdidos.sum(),
                litrosVendidos.sum(),
                conBomba == 0 ? 0 : esperaFilaTotal.sum() / conBomba,
                esperaMaximaMs.get() / 1000.0,
                conBomba == 0 ? 0 : tiempoEnBombaTotal.sum() / conBomba,
                usos,
                despachos.sum(),
                despachosConEspera.sum(),
                descargas.sum(),
                litrosDescargados.sum(),
                nivelFinal);
    }
}
