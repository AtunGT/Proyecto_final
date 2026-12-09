package gasolinera.model.eventos;

import gasolinera.model.ConfiguracionSimulacion;
import gasolinera.model.ResumenEstadisticas;
import gasolinera.model.actores.EstadoAuto;
import gasolinera.model.actores.EstadoDespachador;
import gasolinera.model.actores.EstadoPipa;

public sealed interface EventoSimulacion {

    int SIN_BOMBA = -1;

    double tiempo();

    record SimulacionIniciada(double tiempo, ConfiguracionSimulacion config) implements EventoSimulacion {
    }

    record AutoCambioEstado(double tiempo, int autoId, EstadoAuto estado, int bomba, double litros)
            implements EventoSimulacion {
    }

    record DespachadorCambioEstado(double tiempo, int despachadorId, EstadoDespachador estado,
                                   int bomba, int autoId) implements EventoSimulacion {
    }

    record PipaCambioEstado(double tiempo, int pipaId, EstadoPipa estado, double litros)
            implements EventoSimulacion {
    }

    record NivelTanqueCambio(double tiempo, long version, double nivel, double capacidad)
            implements EventoSimulacion {
    }

    record SimulacionTerminada(double tiempo, ResumenEstadisticas resumen) implements EventoSimulacion {
    }
}
