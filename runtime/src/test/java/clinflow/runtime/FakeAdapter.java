package clinflow.runtime;

import clinflow.runtime.Modelo.ProtocoloM;

import java.util.Map;

/**
 * Adaptador determinista para tests: identifica cada modelo del sandbox por nombre.
 * Sustituye a MpsAdapter sin arrastrar dependencias del IDE.
 */
public final class FakeAdapter implements AdaptadorProtocolo<String> {

    private final Map<String, ProtocoloM> modelos = Map.of(
            "V1", Fixtures.valido(),
            "I1", Fixtures.estadoInalcanzable(),
            "I2", Fixtures.deadlock(),
            "I3", Fixtures.invarianteViolado(),
            "I4", Fixtures.conflicto(),
            "E1", Fixtures.conEfectos());

    @Override
    public ProtocoloM aModelo(String nombre) {
        ProtocoloM p = modelos.get(nombre);
        if (p == null) {
            throw new IllegalArgumentException("Modelo desconocido: " + nombre);
        }
        return p;
    }
}
