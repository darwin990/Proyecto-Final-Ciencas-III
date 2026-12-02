package clinflow.runtime;

import clinflow.runtime.Modelo.EstadoM;
import clinflow.runtime.Modelo.InvarianteM;
import clinflow.runtime.Modelo.ProtocoloM;
import clinflow.runtime.Modelo.TransicionM;
import clinflow.runtime.Modelo.VariableM;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Razonador de ClinFlow.
 *
 * <p>Explora el grafo de configuraciones Q = S x C por búsqueda en anchura, para <b>todos</b>
 * los contextos iniciales posibles (semántica "el protocolo debe ser seguro para cualquier
 * paciente"). Calcula alcanzabilidad, deadlocks, conflictos de evento e invariantes.</p>
 *
 * <p>Complejidad: O(|C| · (|S| + |T|)) tiempo, O(|Q|) espacio, con |Q| = |S| · |C|.</p>
 */
public final class Analizador {

    public enum Severidad { ERROR, ADVERTENCIA, INFO }

    public record Diagnostico(Severidad severidad, String codigo, String mensaje, String nodo) {
    }

    public record Resultado(
            List<Diagnostico> diagnosticos,
            List<String> estadosInalcanzables,
            int configuraciones,
            int contextos,
            boolean truncado,
            List<String> testigo) {

        public boolean ok() {
            return diagnosticos.stream().noneMatch(d -> d.severidad() == Severidad.ERROR);
        }

        public long errores() {
            return diagnosticos.stream().filter(d -> d.severidad() == Severidad.ERROR).count();
        }

        public boolean contiene(String codigo) {
            return diagnosticos.stream().anyMatch(d -> d.codigo().equals(codigo));
        }
    }

    /** Tope de seguridad frente a la explosion de estados (|C| = producto de dominios). */
    public static final int MAX_CONFIGURACIONES = 200_000;

    public Resultado analizar(ProtocoloM p) {
        return new Sesion(p).ejecutar();
    }

    // ------------------------------------------------------------------ sesion

    private static final class Sesion {

        private final ProtocoloM p;
        private final Map<String, EstadoM> estados = new LinkedHashMap<>();
        private final Map<String, List<TransicionM>> porOrigen = new HashMap<>();
        private final Set<String> alcanzados = new LinkedHashSet<>();
        private final Map<String, Diagnostico> unicos = new LinkedHashMap<>();
        private final List<String> testigo = new ArrayList<>();

        private int configuraciones;
        private int contextos;
        private boolean truncado;

        Sesion(ProtocoloM p) {
            this.p = p;
        }

        Resultado ejecutar() {
            // boa-formacao ANTES do grafo: uma referencia pendente produziria
            // deadlock inventado ou guarda sempre falsa. Se ha erro estrutural, nao analisa.
            List<Diagnostico> problemas = WellFormedness.check(p);
            if (WellFormedness.hasStructuralErrors(problemas)) {
                problemas.sort(Comparator.comparing(Diagnostico::codigo).thenComparing(Diagnostico::nodo));
                return new Resultado(problemas, List.of(), 0, 0, false, List.of());
            }

            for (EstadoM e : p.estados()) {
                estados.put(e.nombre(), e);
            }
            for (TransicionM t : p.transiciones()) {
                porOrigen.computeIfAbsent(t.origen(), k -> new ArrayList<>()).add(t);
            }

            for (Map<String, String> c0 : contextosIniciales()) {
                if (truncado) {
                    break;
                }
                contextos++;
                recorrer(c0);
            }

            List<String> inalcanzables = estados.keySet().stream()
                    .filter(n -> !alcanzados.contains(n))
                    .toList();
            for (String n : inalcanzables) {
                registrar(Severidad.ERROR, "CF-004", "Estado inalcanzable: \"" + n + "\"", n);
            }

            List<Diagnostico> diags = new ArrayList<>(unicos.values());
            diags.sort(Comparator.comparing(Diagnostico::codigo).thenComparing(Diagnostico::nodo));
            return new Resultado(diags, inalcanzables, configuraciones, contextos, truncado, testigo);
        }

        /** Producto cartesiano de los dominios: |C| = prod |D_i|. */
        private List<Map<String, String>> contextosIniciales() {
            List<Map<String, String>> acc = new ArrayList<>();
            acc.add(new LinkedHashMap<>());
            for (VariableM v : p.variables()) {
                List<String> dom = v.dominio().isEmpty() ? List.of("0") : v.dominio();
                List<Map<String, String>> siguiente = new ArrayList<>();
                for (Map<String, String> base : acc) {
                    for (String valor : dom) {
                        Map<String, String> m = new LinkedHashMap<>(base);
                        m.put(v.nombre(), valor);
                        siguiente.add(m);
                    }
                }
                acc = siguiente;
                if (acc.size() > MAX_CONFIGURACIONES) {
                    truncado = true;
                    registrar(Severidad.ADVERTENCIA, "CF-010",
                            "Analisis truncado: |C| > " + MAX_CONFIGURACIONES, p.nombre());
                    return List.of();
                }
            }
            return acc;
        }

        private void recorrer(Map<String, String> c0) {
            String inicial = estadoInicial();
            if (inicial == null) {
                registrar(Severidad.ERROR, "CF-000", "El protocolo no declara estado inicial", p.nombre());
                return;
            }

            Map<Config, Config> padre = new HashMap<>();
            Map<Config, String> evento = new HashMap<>();
            Set<Config> vistos = new HashSet<>();
            Deque<Config> cola = new ArrayDeque<>();

            Config q0 = new Config(inicial, c0);
            vistos.add(q0);
            cola.add(q0);
            alcanzados.add(inicial);

            while (!cola.isEmpty()) {
                if (++configuraciones > MAX_CONFIGURACIONES) {
                    truncado = true;
                    registrar(Severidad.ADVERTENCIA, "CF-010",
                            "Analisis truncado tras " + MAX_CONFIGURACIONES + " configuraciones", p.nombre());
                    return;
                }
                Config q = cola.poll();

                List<TransicionM> habilitadas = porOrigen.getOrDefault(q.estado(), List.of()).stream()
                        .filter(t -> Evaluador.verdadero(t.guarda(), q.ctx()))
                        .toList();

                // P2: deadlock
                if (habilitadas.isEmpty() && !esFinal(q.estado())) {
                    registrar(Severidad.ERROR, "CF-001",
                            "Deadlock: \"" + q.estado() + "\" no es final y no tiene transiciones "
                                    + "habilitadas con contexto " + q.ctx(), q.estado());
                }

                // P3: no determinismo (dos transiciones para el mismo evento)
                Map<String, Long> porEvento = new java.util.HashMap<>();
                for (TransicionM t : habilitadas) {
                    porEvento.merge(t.evento(), 1L, Long::sum);
                }
                porEvento.forEach((ev, n) -> {
                    if (n > 1) {
                        registrar(Severidad.ERROR, "CF-002",
                                "Conflicto: " + n + " transiciones habilitadas para el evento \"" + ev
                                        + "\" en \"" + q.estado() + "\" (protocolo ambiguo)", q.estado());
                    }
                });

                // P4: invariantes
                for (InvarianteM inv : p.invariantes()) {
                    if (inv.estado() != null && !inv.estado().equals(q.estado())) {
                        continue;
                    }
                    if (!Evaluador.verdadero(inv.expr(), q.ctx())) {
                        boolean nuevo = registrar(Severidad.ERROR, "CF-003",
                                "Invariante " + inv.nombre() + " violado en \"" + q.estado()
                                        + "\": " + inv.descripcion(), inv.nombre());
                        if (nuevo && testigo.isEmpty()) {
                            testigo.addAll(camino(q, padre, evento));
                        }
                    }
                }

                // expansion
                for (TransicionM t : habilitadas) {
                    Config sig = new Config(t.destino(), aplicar(t, q.ctx()));
                    if (vistos.add(sig)) {
                        padre.put(sig, q);
                        evento.put(sig, t.evento());
                        cola.add(sig);
                        alcanzados.add(t.destino());
                    }
                }
            }
        }

        private Map<String, String> aplicar(TransicionM t, Map<String, String> ctx) {
            if (t.efectos().isEmpty()) {
                return ctx;
            }
            Map<String, String> out = new LinkedHashMap<>(ctx);
            t.efectos().forEach(ef -> out.put(ef.variable(), ef.valor()));
            return out;
        }

        private List<String> camino(Config q, Map<Config, Config> padre, Map<Config, String> evento) {
            LinkedList<String> pasos = new LinkedList<>();
            Config actual = q;
            while (padre.containsKey(actual)) {
                pasos.addFirst("--" + evento.get(actual) + "--> " + actual.estado());
                actual = padre.get(actual);
            }
            pasos.addFirst(actual.estado());
            return new ArrayList<>(pasos);
        }

        private String estadoInicial() {
            return estados.values().stream().filter(EstadoM::inicial).map(EstadoM::nombre)
                    .findFirst().orElse(null);
        }

        private boolean esFinal(String estado) {
            EstadoM e = estados.get(estado);
            return e != null && e.esFinal();
        }

        /** Devuelve true solo la primera vez que aparece (codigo, nodo). */
        private boolean registrar(Severidad s, String codigo, String mensaje, String nodo) {
            String clave = codigo + "|" + nodo;
            if (unicos.containsKey(clave)) {
                return false;
            }
            unicos.put(clave, new Diagnostico(s, codigo, mensaje, nodo));
            return true;
        }
    }

    /** Configuracion = (estado, contexto). Record: equals/hashCode estructurales. */
    private record Config(String estado, Map<String, String> ctx) {
    }
}
