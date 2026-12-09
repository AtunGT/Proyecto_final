package gasolinera.model;

import java.util.ArrayList;
import java.util.List;

public record ConfiguracionSimulacion(
        int numAutos,
        int numDespachadores,
        int numPipas,
        int numBombas,
        int capacidadFila,
        double capacidadTanque,
        double nivelInicial,
        double umbralRecarga,
        double litrosPorPipa,
        double litrosMinPorAuto,
        double litrosMaxPorAuto,
        double tiempoEntreLlegadas,
        double tiempoDespacho,
        double tiempoDescarga,
        double tiempoViajePipa) {

    public static final int MAX_AUTOS = 500;
    public static final int MAX_DESPACHADORES = 8;
    public static final int MAX_PIPAS = 3;
    public static final int MAX_BOMBAS = 6;
    public static final int MAX_FILA = 12;

    public static ConfiguracionSimulacion porDefecto() {
        return new ConfiguracionSimulacion(
                40,
                3,
                2,
                4,
                8,
                600,
                300,
                150,
                400,
                20, 50,
                1.5,
                5,
                6,
                4);
    }

    public List<String> validar() {
        List<String> errores = new ArrayList<>();
        rango(errores, "Autos", numAutos, 1, MAX_AUTOS);
        rango(errores, "Despachadores", numDespachadores, 1, MAX_DESPACHADORES);
        rango(errores, "Pipas", numPipas, 1, MAX_PIPAS);
        rango(errores, "Bombas", numBombas, 1, MAX_BOMBAS);
        rango(errores, "Lugares en la fila", capacidadFila, 1, MAX_FILA);

        positivo(errores, "Capacidad del tanque", capacidadTanque);
        positivo(errores, "Litros por pipa", litrosPorPipa);
        positivo(errores, "Litros mínimos por auto", litrosMinPorAuto);
        positivo(errores, "Tiempo entre llegadas", tiempoEntreLlegadas);
        positivo(errores, "Tiempo de despacho", tiempoDespacho);
        positivo(errores, "Tiempo de descarga", tiempoDescarga);
        positivo(errores, "Tiempo de viaje de la pipa", tiempoViajePipa);

        if (nivelInicial < 0 || nivelInicial > capacidadTanque) {
            errores.add("El nivel inicial debe estar entre 0 y la capacidad del tanque.");
        }
        if (litrosMaxPorAuto < litrosMinPorAuto) {
            errores.add("Los litros máximos por auto no pueden ser menores que los mínimos.");
        }
        if (umbralRecarga >= capacidadTanque) {
            errores.add("El umbral de recarga debe ser menor que la capacidad del tanque.");
        }
        if (umbralRecarga < litrosMaxPorAuto) {
            errores.add("El umbral de recarga debe ser mayor o igual a los litros máximos por auto.");
        }
        return errores;
    }

    public boolean esValida() {
        return validar().isEmpty();
    }

    private static void rango(List<String> errores, String campo, int valor, int min, int max) {
        if (valor < min || valor > max) {
            errores.add(campo + " debe estar entre " + min + " y " + max + ".");
        }
    }

    private static void positivo(List<String> errores, String campo, double valor) {
        if (!(valor > 0)) {
            errores.add(campo + " debe ser mayor que 0.");
        }
    }
}
