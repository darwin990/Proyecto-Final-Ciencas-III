package clinflow.runtime;

import clinflow.runtime.Analizador.Diagnostico;
import clinflow.runtime.Analizador.Severidad;
import clinflow.runtime.Modelo.CmpM;
import clinflow.runtime.Modelo.EfectoM;
import clinflow.runtime.Modelo.EstadoM;
import clinflow.runtime.Modelo.ExprM;
import clinflow.runtime.Modelo.InvarianteM;
import clinflow.runtime.Modelo.ProtocoloM;
import clinflow.runtime.Modelo.TransicionM;
import clinflow.runtime.Modelo.VarM;
import clinflow.runtime.Modelo.VariableM;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Boa-formacao do modelo ANTES de analizar o grafo.
 *
 * <p>Estes erros tornariam o BFS <i>mudo</i> (uma referencia pendente produziria um
 * <i>deadlock</i> inventado ou uma guarda sempre falsa). Por isso o analizador verifica a
 * boa-formacao primeiro e NAO executa o grafo se houver erro estrutural.</p>
 */
public final class WellFormedness {

    /** Codigos que bloqueiam a analise do grafo. */
    public static final Set<String> CODIGOS_ESTRUCTURALES = Set.of(
            "CF-000", "CF-020", "CF-021", "CF-022", "CF-023", "CF-024", "CF-025", "CF-026", "CF-027");

    private WellFormedness() {
    }

    public static List<Diagnostico> check(ProtocoloM p) {
        List<Diagnostico> out = new ArrayList<>();
        if (p == null) {
            out.add(d("CF-020", "Protocolo nulo", "?"));
            return out;
        }

        Set<String> estados = new HashSet<>();
        Set<String> variables = new HashSet<>();

        // nomes + duplicados
        Set<String> vistos = new HashSet<>();
        for (EstadoM e : p.estados()) {
            if (e == null) {
                continue;
            }
            if (e.nombre() != null) {
                estados.add(e.nombre());
            }
            if (e.nombre() != null && !vistos.add(e.nombre())) {
                out.add(d("CF-027", "Estado com nome duplicado: \"" + e.nombre() + "\"", e.nombre()));
            }
        }
        for (VariableM v : p.variables()) {
            if (v != null && v.nombre() != null) {
                variables.add(v.nombre());
            }
        }

        // estado inicial
        long iniciales = p.estados().stream().filter(EstadoM::inicial).count();
        if (iniciales == 0) {
            out.add(d("CF-000", "O protocolo nao declara estado inicial", p.nombre()));
        }
        if (iniciales > 1) {
            out.add(d("CF-024", "Mais de um estado inicial (" + iniciales + ")", p.nombre()));
        }

        // transicoes
        for (TransicionM t : p.transiciones()) {
            if (t == null) {
                continue;
            }
            String nodo = t.nombre() != null ? t.nombre() : "?";
            if (t.origen() == null || t.origen().isBlank()) {
                out.add(d("CF-021", "Transicao sem origem", nodo));
            } else if (!estados.contains(t.origen())) {
                out.add(d("CF-020", "Referencia a estado inexistente (origem): \"" + t.origen() + "\"", nodo));
            }
            if (t.destino() == null || t.destino().isBlank()) {
                out.add(d("CF-022", "Transicao sem destino", nodo));
            } else if (!estados.contains(t.destino())) {
                out.add(d("CF-020", "Referencia a estado inexistente (destino): \"" + t.destino() + "\"", nodo));
            }
            if (t.evento() == null || t.evento().isBlank()) {
                out.add(d("CF-026", "Transicao sem evento", nodo));
            }
            for (EfectoM ef : t.efectos()) {
                if (ef == null) {
                    continue;
                }
                if (ef.variable() == null || !variables.contains(ef.variable())) {
                    out.add(d("CF-023", "Efecto referencia variavel inexistente: \"" + ef.variable() + "\"", nodo));
                }
            }
            recorrerVars(t.guarda(), variables, out, nodo);
        }

        // invariantes
        for (InvarianteM inv : p.invariantes()) {
            if (inv == null) {
                continue;
            }
            String nodo = inv.nombre() != null ? inv.nombre() : "?";
            if (inv.expr() == null) {
                out.add(d("CF-025", "Invariante sem expressao", nodo));
            } else {
                recorrerVars(inv.expr(), variables, out, nodo);
            }
            if (inv.estado() != null && !inv.estado().isBlank() && !estados.contains(inv.estado())) {
                out.add(d("CF-020", "Invariante referencia estado inexistente: \"" + inv.estado() + "\"", nodo));
            }
        }
        return out;
    }

    public static boolean hasStructuralErrors(List<Diagnostico> diagnosticos) {
        return diagnosticos.stream().anyMatch(d -> CODIGOS_ESTRUCTURALES.contains(d.codigo()));
    }

    private static void recorrerVars(ExprM e, Set<String> variables, List<Diagnostico> out, String nodo) {
        if (e instanceof VarM v) {
            if (v.variable() == null || !variables.contains(v.variable())) {
                out.add(d("CF-023", "Expressao referencia variavel inexistente: \"" + v.variable() + "\"", nodo));
            }
        } else if (e instanceof CmpM c) {
            recorrerVars(c.izquierda(), variables, out, nodo);
            recorrerVars(c.derecha(), variables, out, nodo);
        }
    }

    private static Diagnostico d(String codigo, String mensagem, String nodo) {
        return new Diagnostico(Severidad.ERROR, codigo, mensagem, nodo);
    }
}
