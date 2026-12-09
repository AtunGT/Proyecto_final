package gasolinera.model;

import gasolinera.model.eventos.EventoSimulacion;
import gasolinera.model.eventos.PublicadorEventos;
import gasolinera.model.recursos.Bombas;
import gasolinera.model.recursos.FilaEntrada;
import gasolinera.model.recursos.Tanque;
import gasolinera.model.recursos.ZonaServicio;

public record EntornoSimulacion(
        ConfiguracionSimulacion config,
        ControlSimulacion control,
        PublicadorEventos publicador,
        Estadisticas estadisticas,
        FilaEntrada fila,
        Bombas bombas,
        ZonaServicio zona,
        Tanque tanque) {

    public static EntornoSimulacion crear(ConfiguracionSimulacion config) {
        ControlSimulacion control = new ControlSimulacion();
        PublicadorEventos publicador = new PublicadorEventos();
        return new EntornoSimulacion(
                config,
                control,
                publicador,
                new Estadisticas(config.numBombas()),
                new FilaEntrada(config.capacidadFila()),
                new Bombas(config.numBombas()),
                new ZonaServicio(),
                new Tanque(config.capacidadTanque(), config.nivelInicial(), config.umbralRecarga(),
                        publicador, control::ahora));
    }

    public void publicar(EventoSimulacion evento) {
        publicador.publicar(evento);
    }

    public double ahora() {
        return control.ahora();
    }
}
