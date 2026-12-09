package gasolinera.viewmodel;

import gasolinera.model.ConfiguracionSimulacion;

import java.util.function.Function;

public enum CampoConfiguracion {
    NUM_AUTOS(Grupo.ACTORES, "Autos a generar", true, c -> c.numAutos()),
    NUM_DESPACHADORES(Grupo.ACTORES, "Despachadores", true, c -> c.numDespachadores()),
    NUM_PIPAS(Grupo.ACTORES, "Pipas", true, c -> c.numPipas()),

    NUM_BOMBAS(Grupo.RECURSOS, "Bombas", true, c -> c.numBombas()),
    CAPACIDAD_FILA(Grupo.RECURSOS, "Lugares en la fila", true, c -> c.capacidadFila()),
    CAPACIDAD_TANQUE(Grupo.RECURSOS, "Capacidad del tanque (L)", false, c -> c.capacidadTanque()),
    NIVEL_INICIAL(Grupo.RECURSOS, "Nivel inicial (L)", false, c -> c.nivelInicial()),
    UMBRAL_RECARGA(Grupo.RECURSOS, "Umbral para llamar pipa (L)", false, c -> c.umbralRecarga()),
    LITROS_POR_PIPA(Grupo.RECURSOS, "Litros por pipa", false, c -> c.litrosPorPipa()),
    LITROS_MIN(Grupo.RECURSOS, "Litros mínimos por auto", false, c -> c.litrosMinPorAuto()),
    LITROS_MAX(Grupo.RECURSOS, "Litros máximos por auto", false, c -> c.litrosMaxPorAuto()),

    TIEMPO_ENTRE_LLEGADAS(Grupo.TIEMPOS, "Entre llegadas de autos (s)", false, c -> c.tiempoEntreLlegadas()),
    TIEMPO_DESPACHO(Grupo.TIEMPOS, "Despacho (s)", false, c -> c.tiempoDespacho()),
    TIEMPO_DESCARGA(Grupo.TIEMPOS, "Descarga de la pipa (s)", false, c -> c.tiempoDescarga()),
    TIEMPO_VIAJE_PIPA(Grupo.TIEMPOS, "Viaje de la pipa (s)", false, c -> c.tiempoViajePipa());

    public enum Grupo {
        ACTORES("Actores"),
        RECURSOS("Recursos compartidos"),
        TIEMPOS("Tiempos (promedio, en segundos simulados)");

        private final String titulo;

        Grupo(String titulo) {
            this.titulo = titulo;
        }

        public String titulo() {
            return titulo;
        }
    }

    private final Grupo grupo;
    private final String etiqueta;
    private final boolean entero;
    private final Function<ConfiguracionSimulacion, Number> lector;

    CampoConfiguracion(Grupo grupo, String etiqueta, boolean entero,
                       Function<ConfiguracionSimulacion, Number> lector) {
        this.grupo = grupo;
        this.etiqueta = etiqueta;
        this.entero = entero;
        this.lector = lector;
    }

    public Grupo grupo() {
        return grupo;
    }

    public String etiqueta() {
        return etiqueta;
    }

    public boolean esEntero() {
        return entero;
    }

    String texto(ConfiguracionSimulacion config) {
        Number valor = lector.apply(config);
        if (entero) {
            return Integer.toString(valor.intValue());
        }
        double d = valor.doubleValue();
        return d == Math.rint(d) ? Long.toString((long) d) : Double.toString(d);
    }
}
