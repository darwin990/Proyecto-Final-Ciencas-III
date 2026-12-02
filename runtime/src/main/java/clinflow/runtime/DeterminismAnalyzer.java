package clinflow.runtime;

import clinflow.runtime.Modelo.EstadoM;
import clinflow.runtime.Modelo.ProtocoloM;
import clinflow.runtime.Modelo.TransicionM;
import clinflow.runtime.Modelo.VariableM;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * No determinismo (P3), con logica tri-valorada.
 *
 * <p>Para cada par de transiciones desde o mesmo estado com o mesmo evento, decide se as
 * duas condicoes podem ser verdadeiras <b>simultaneamente</b>. Como o dominio de cada
 * variavel e finito e declarado, a resposta e DECIDIVEL por enumeracao de `C`:</p>
 *
 * <ul>
 *   <li>{@link Compat#CONFLICTO} — existe `c` provavelmente verdadeiro para ambas;</li>
 *   <li>{@link Compat#EXCLUSIVAS} — provavelmente mutuamente exclusivas;</li>
 *   <li>{@link Compat#DESCONOCIDO} — nao se pode provar; NAO se inventa certeza.</li>
 * </ul>
 *
 * <p>Independente de alcancabilidade (a propriedade e sobre a estrutura da transicao,
 * nao sobre o estado inicial). CF-002 do {@link Analizador} e a variante restrita a
 * configuracoes alcancaveis.</p>
 */
public final class DeterminismAnalyzer {

    public enum Compat { CONFLICTO, EXCLUSIVAS, DESCONOCIDO }

    public record ParConflicto(String estado, String evento, String t1, String t2, Compat compat) {
    }

    public List<ParConflicto> analizar(ProtocoloM p) {
        List<ParConflicto> out = new ArrayList<>();
        List<Map<String, String>> dominio = contextos(p);

        // agrupar por (origen, evento)
        record Grupo(String estado, String evento) { }
        Map<Grupo, List<TransicionM>> porGrupo = new LinkedHashMap<>();
        for (TransicionM t : p.transiciones()) {
            if (t == null || t.origen() == null || t.evento() == null) {
                continue;
            }
            porGrupo.computeIfAbsent(new Grupo(t.origen(), t.evento()), k -> new ArrayList<>()).add(t);
        }

        porGrupo.forEach((grupo, ts) -> {
            String estado = grupo.estado();
            String evento = grupo.evento();
            for (int i = 0; i < ts.size(); i++) {
                for (int j = i + 1; j < ts.size(); j++) {
                    TransicionM a = ts.get(i);
                    TransicionM b = ts.get(j);
                    Compat c = compatible(a.guarda(), b.guarda(), dominio);
                    if (c != Compat.EXCLUSIVAS) {
                        out.add(new ParConflicto(estado, evento, nome(a), nome(b), c));
                    }
                }
            }
        });
        return out;
    }

    private static Compat compatible(clinflow.runtime.Modelo.ExprM g1, clinflow.runtime.Modelo.ExprM g2,
                                     List<Map<String, String>> dominio) {
        boolean ambos = false;
        boolean dudoso = false;
        for (Map<String, String> c : dominio) {
            Evaluador.Tri a = Evaluador.evaluarTri(g1, c);
            Evaluador.Tri b = Evaluador.evaluarTri(g2, c);
            if (a == Evaluador.Tri.VERDADERO && b == Evaluador.Tri.VERDADERO) {
                ambos = true;
            }
            if (a == Evaluador.Tri.DESCONOCIDO || b == Evaluador.Tri.DESCONOCIDO) {
                dudoso = true;
            }
        }
        if (ambos) {
            return Compat.CONFLICTO;
        }
        return dudoso ? Compat.DESCONOCIDO : Compat.EXCLUSIVAS;
    }

    private static String nome(TransicionM t) {
        return t.nombre() != null ? t.nombre() : "?";
    }

    /** Produto cartesiano dos dominios declarados em Tipo (modelo plano: VariableM.dominio). */
    private static List<Map<String, String>> contextos(ProtocoloM p) {
        List<Map<String, String>> acc = new ArrayList<>();
        acc.add(new LinkedHashMap<>());
        for (VariableM v : p.variables()) {
            List<String> dom = v.dominio().isEmpty() ? List.of("0") : v.dominio();
            List<Map<String, String>> sig = new ArrayList<>();
            for (Map<String, String> base : acc) {
                for (String valor : dom) {
                    Map<String, String> m = new LinkedHashMap<>(base);
                    m.put(v.nombre(), valor);
                    sig.add(m);
                }
            }
            acc = sig;
        }
        return acc;
    }
}
