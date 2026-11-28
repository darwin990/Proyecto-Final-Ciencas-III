package clinflow.runtime;

import clinflow.runtime.Modelo.ProtocoloM;

/**
 * Punto de entrada unico para MPS (Generator, Action, TextGen):
 *
 * <pre>{@code
 * Analizador.Resultado r = ClinFlow.analizar(MpsAdapter::aModelo, protocoloNode);
 * String json = ClinFlow.json(MpsAdapter::aModelo, protocoloNode);
 * }</pre>
 *
 * Al concentrar la composicion aqui, el adaptador y el generador no se conocen entre si.
 */
public final class ClinFlow {

    private ClinFlow() {
    }

    public static <S> Analizador.Resultado analizar(AdaptadorProtocolo<S> adaptador, S origen) {
        return new Analizador().analizar(adaptador.aModelo(origen));
    }

    public static <S> String json(AdaptadorProtocolo<S> adaptador, S origen) {
        ProtocoloM p = adaptador.aModelo(origen);
        return Generador.json(p, new Analizador().analizar(p));
    }

    public static <S> String plantUml(AdaptadorProtocolo<S> adaptador, S origen) {
        return Generador.plantUml(adaptador.aModelo(origen));
    }

    public static <S> String informe(AdaptadorProtocolo<S> adaptador, S origen) {
        ProtocoloM p = adaptador.aModelo(origen);
        return Generador.informe(p, new Analizador().analizar(p));
    }
}
