package clinflow.runtime;

import clinflow.runtime.Modelo.CmpM;
import clinflow.runtime.Modelo.EstadoM;
import clinflow.runtime.Modelo.ExprM;
import clinflow.runtime.Modelo.InvarianteM;
import clinflow.runtime.Modelo.LitM;
import clinflow.runtime.Modelo.ProtocoloM;
import clinflow.runtime.Modelo.TransicionM;
import clinflow.runtime.Modelo.VarM;
import clinflow.runtime.Modelo.VariableM;

import java.util.List;

/**
 * Modelos del sandbox en forma plana. Son los mismos que se construyen en MPS;
 * aqui se escriben a mano para poder probar el razonador sin arrancar el IDE.
 */
public final class Fixtures {

    private Fixtures() {
    }

    // ------------------------------------------------------------- helpers

    public static ExprM v(String n) {
        return new VarM(n);
    }

    public static ExprM lit(String x) {
        return new LitM(x);
    }

    public static ExprM cmp(String op, ExprM a, ExprM b) {
        return new CmpM(op, a, b);
    }

    public static TransicionM t(String n, String o, String ev, String d, ExprM g) {
        return new TransicionM(n, o, ev, d, g, List.of());
    }

    public static EstadoM ini(String n) {
        return new EstadoM(n, true, false);
    }

    public static EstadoM est(String n) {
        return new EstadoM(n, false, false);
    }

    public static EstadoM fin(String n) {
        return new EstadoM(n, false, true);
    }

    // ------------------------------------------------------------- modelos

    /** V1: valido para todo el dominio de edad (18+ trata, menor deriva). */
    public static ProtocoloM valido() {
        return new ProtocoloM(
                "Sepsis",
                List.of(ini("Ingreso"), est("Triaje"), est("Tratamiento"), fin("Derivacion"), fin("Alta")),
                List.of(
                        t("t1", "Ingreso", "evaluar", "Triaje", null),
                        t("t2", "Triaje", "administrar", "Tratamiento", cmp(">=", v("edad"), lit("18"))),
                        t("t3", "Triaje", "derivar", "Derivacion", cmp("<", v("edad"), lit("18"))),
                        t("t4", "Tratamiento", "mejorar", "Alta", null)),
                List.of(),
                List.of(new VariableM("edad", List.of("0", "17", "18", "65"))));
    }

    /** I1: estado Rehabilitacion sin transicion entrante. */
    public static ProtocoloM estadoInalcanzable() {
        return new ProtocoloM(
                "Rehabilitacion",
                List.of(ini("A"), est("B"), fin("C"), est("Rehabilitacion")),
                List.of(t("t1", "A", "ir", "B", null), t("t2", "B", "cerrar", "C", null)),
                List.of(),
                List.of());
    }

    /** I2: B no es final y no tiene salida. */
    public static ProtocoloM deadlock() {
        return new ProtocoloM(
                "Deadlock",
                List.of(ini("A"), est("B")),
                List.of(t("t1", "A", "ir", "B", null)),
                List.of(),
                List.of());
    }

    /** I3: se llega a Tratamiento con alergia a penicilina. */
    public static ProtocoloM invarianteViolado() {
        return new ProtocoloM(
                "Alergia",
                List.of(ini("Ingreso"), est("Triaje"), est("Tratamiento"), fin("Alta")),
                List.of(
                        t("t1", "Ingreso", "evaluar", "Triaje", null),
                        t("t2", "Triaje", "administrar", "Tratamiento", null),
                        t("t3", "Tratamiento", "mejorar", "Alta", null)),
                List.of(new InvarianteM("I1", "No administrar a alergicos a penicilina", "Tratamiento",
                        cmp("!=", v("alergia"), lit("PENICILINA")))),
                List.of(new VariableM("alergia", List.of("PENICILINA", "NINGUNA"))));
    }

    /** I4: dos transiciones para el evento "evaluar" con guardas solapadas. */
    public static ProtocoloM conflicto() {
        return new ProtocoloM(
                "Conflicto",
                List.of(ini("A"), est("B"), fin("C")),
                List.of(
                        t("t1", "A", "evaluar", "B", cmp(">=", v("edad"), lit("18"))),
                        t("t2", "A", "evaluar", "C", cmp("<", v("edad"), lit("65"))),
                        t("t3", "B", "cerrar", "C", null)),
                List.of(),
                List.of(new VariableM("edad", List.of("18", "30", "70"))));
    }

    /** Protocolo con efecto: el contexto evoluciona (producto S x C no trivial). */
    public static ProtocoloM conEfectos() {
        return new ProtocoloM(
                "Efectos",
                List.of(ini("Ingreso"), est("Triaje"), est("Tratamiento"), fin("Alta")),
                List.of(
                        new TransicionM("t1", "Ingreso", "evaluar", "Triaje", null, List.of()),
                        new TransicionM("t2", "Triaje", "registrar", "Tratamiento", null,
                                List.of(new Modelo.EfectoM("alergia", "NINGUNA"))),
                        t("t3", "Tratamiento", "mejorar", "Alta", null)),
                List.of(new InvarianteM("I1", "Solo tratar si la alergia esta registrada", "Tratamiento",
                        cmp("=", v("alergia"), lit("NINGUNA")))),
                List.of(new VariableM("alergia", List.of("PENICILINA", "NINGUNA"))));
    }
}
