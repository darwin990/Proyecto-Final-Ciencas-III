package clinflow.runtime;

import java.util.List;

/**
 * Modelo plano del protocolo, independiente de MPS.
 * El adaptador (MpsAdapter) traduce los SNode del modelo ClinFlow a estos records,
 * de modo que el razonador se pueda probar con JUnit sin arrancar MPS.
 */
public final class Modelo {

    private Modelo() {
    }

    public record ProtocoloM(
            String nombre,
            List<EstadoM> estados,
            List<TransicionM> transiciones,
            List<InvarianteM> invariantes,
            List<VariableM> variables) {
    }

    public record EstadoM(String nombre, boolean inicial, boolean esFinal) {
    }

    /** Variable del contexto con su dominio finito explicito (la clave de la decidibilidad). */
    public record VariableM(String nombre, List<String> dominio) {
    }

    public record TransicionM(
            String nombre,
            String origen,
            String evento,
            String destino,
            ExprM guarda,
            List<EfectoM> efectos) {
    }

    public record EfectoM(String variable, String valor) {
    }

    /** Invariante con alcance opcional: si {@code estado} es null aplica a toda configuracion. */
    public record InvarianteM(String nombre, String descripcion, String estado, ExprM expr) {
    }

    public sealed interface ExprM permits VarM, LitM, CmpM {
    }

    public record VarM(String variable) implements ExprM {
    }

    public record LitM(String valor) implements ExprM {
    }

    public record CmpM(String operador, ExprM izquierda, ExprM derecha) implements ExprM {
    }
}
