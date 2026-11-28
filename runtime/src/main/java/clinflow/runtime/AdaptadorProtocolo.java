package clinflow.runtime;

import clinflow.runtime.Modelo.ProtocoloM;

/**
 * Contrato de adaptacion entre el modelo del IDE (SNode) y el modelo plano del razonador.
 *
 * <p>El runtime <b>no</b> importa ninguna clase de MPS. La implementacion real
 * ({@code MpsAdapter}) vive en la solucion Java del lenguaje; los tests usan
 * {@code FakeAdapter}, de modo que la suite corre sin arrancar el IDE.</p>
 *
 * @param <S> tipo del origen: {@code SNode}, {@code Protocolo} generado por MPS, etc.
 */
@FunctionalInterface
public interface AdaptadorProtocolo<S> {

    /**
     * Traduce el origen a un modelo plano. Debe ser determinista: el mismo origen
     * produce siempre el mismo modelo (el razonador no depende del orden de iteracion).
     */
    ProtocoloM aModelo(S origen);
}
