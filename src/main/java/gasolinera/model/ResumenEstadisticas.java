package gasolinera.model;

import java.util.List;

public record ResumenEstadisticas(
        double duracion,
        long autosLlegados,
        long autosAtendidos,
        long autosPerdidos,
        double litrosVendidos,
        double esperaPromedioFila,
        double esperaMaximaFila,
        double tiempoPromedioEnBomba,
        List<Double> usoBombas,
        long despachos,
        long despachosQueEsperaronCombustible,
        long descargas,
        double litrosDescargados,
        double nivelFinal) {

    public ResumenEstadisticas {
        usoBombas = List.copyOf(usoBombas);
    }

    public double usoPromedioBombas() {
        return usoBombas.stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }

    public double porcentajePerdidos() {
        return autosLlegados == 0 ? 0 : 100.0 * autosPerdidos / autosLlegados;
    }
}
