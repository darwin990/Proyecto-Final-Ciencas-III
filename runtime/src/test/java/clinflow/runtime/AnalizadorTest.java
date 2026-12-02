package clinflow.runtime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnalizadorTest {

    private final Analizador analizador = new Analizador();

    @Test
    @DisplayName("V1: el protocolo valido no produce errores y explora los 4 contextos")
    void protocoloValido() {
        Analizador.Resultado r = analizador.analizar(Fixtures.valido());
        assertTrue(r.ok(), () -> "diagnosticos: " + r.diagnosticos());
        assertEquals(4, r.contextos());
        assertTrue(r.estadosInalcanzables().isEmpty());
        assertTrue(r.diagnosticos().isEmpty());
    }

    @Test
    @DisplayName("I1: detecta el estado inalcanzable (P1)")
    void estadoInalcanzable() {
        Analizador.Resultado r = analizador.analizar(Fixtures.estadoInalcanzable());
        assertTrue(r.contiene("CF-004"));
        assertEquals(List.of("Rehabilitacion"), r.estadosInalcanzables());
    }

    @Test
    @DisplayName("I2: detecta el deadlock (P2)")
    void deadlock() {
        Analizador.Resultado r = analizador.analizar(Fixtures.deadlock());
        assertTrue(r.contiene("CF-001"));
        assertFalse(r.ok());
    }

    @Test
    @DisplayName("I3: detecta la violacion de invariante y devuelve el testigo minimo (P4)")
    void invariante() {
        Analizador.Resultado r = analizador.analizar(Fixtures.invarianteViolado());
        assertTrue(r.contiene("CF-003"));
        assertEquals(
                List.of("Ingreso", "--evaluar--> Triaje", "--administrar--> Tratamiento"),
                r.testigo());
    }

    @Test
    @DisplayName("I4: detecta el no determinismo del evento (P3)")
    void conflicto() {
        Analizador.Resultado r = analizador.analizar(Fixtures.conflicto());
        assertTrue(r.contiene("CF-002"));
    }

    @Test
    @DisplayName("El efecto rompe el invariante solo si no se registra la alergia")
    void efectos() {
        Analizador.Resultado r = analizador.analizar(Fixtures.conEfectos());
        assertTrue(r.ok(), () -> "diagnosticos: " + r.diagnosticos());
    }

    @Test
    @DisplayName("El generador produce PlantUML y JSON bien formados")
    void generadores() {
        var p = Fixtures.valido();
        var r = analizador.analizar(p);

        String uml = Generador.plantUml(p);
        assertTrue(uml.startsWith("@startuml"));
        assertTrue(uml.contains("[*] --> Ingreso"));
        assertTrue(uml.contains("Triaje --> Tratamiento : administrar [edad >= 18]"));
        assertTrue(uml.trim().endsWith("@enduml"));

        String json = Generador.json(p, r);
        assertTrue(json.startsWith("{"));
        assertTrue(json.contains("\"protocolo\": \"Sepsis\""));
        assertTrue(json.contains("\"ok\": true"));
        assertTrue(json.trim().endsWith("}"));

        String md = Generador.informe(p, r);
        assertTrue(md.contains("# Informe de análisis — Sepsis"));
        assertTrue(md.contains("VÁLIDO"));
    }

    @Test
    @DisplayName("El contrato AdaptadorProtocolo desacopla el runtime de MPS")
    void contratoDelAdaptador() {
        Analizador.Resultado viaAdaptador = ClinFlow.analizar(new FakeAdapter(), "V1");
        Analizador.Resultado directo = analizador.analizar(Fixtures.valido());

        assertTrue(viaAdaptador.ok());
        assertEquals(directo.contextos(), viaAdaptador.contextos());
        assertEquals(directo.diagnosticos().size(), viaAdaptador.diagnosticos().size());
    }

    @Test
    @DisplayName("Cada modelo del sandbox produce su código CF esperado")
    void coberturaDeCodigos() {
        FakeAdapter adaptador = new FakeAdapter();
        Map<String, String> esperado = Map.of(
                "I1", "CF-004",
                "I2", "CF-001",
                "I3", "CF-003",
                "I4", "CF-002");

        esperado.forEach((modelo, codigo) ->
                assertTrue(ClinFlow.analizar(adaptador, modelo).contiene(codigo),
                        modelo + " debería producir " + codigo));
    }

    @Test
    @DisplayName("La fachada propaga el testigo de CF-003 al informe")
    void fachadaInforme() {
        String md = ClinFlow.informe(new FakeAdapter(), "I3");
        assertTrue(md.contains("CON ERRORES"));
        assertTrue(md.contains("--administrar--> Tratamiento"));
    }

    // ------------------------------------------------ boa-formacao (CF-02x)

    @Test
    @DisplayName("CF-020: referencia a estado inexistente no bloquea el grafo con deadlock inventado")
    void cf020Dangling() {
        var roto = new Modelo.ProtocoloM("X",
                java.util.List.of(Fixtures.ini("A"), Fixtures.est("B")),
                java.util.List.of(new Modelo.TransicionM("t", "A", "e", "NOPE", null, java.util.List.of())),
                java.util.List.of(), java.util.List.of());
        Analizador.Resultado r = analizador.analizar(roto);
        assertTrue(r.contiene("CF-020"));
        assertFalse(r.contiene("CF-001"));
        assertFalse(r.ok());
    }

    @Test
    @DisplayName("CF-000: protocolo sin estado inicial; CF-024: estados iniciales duplicados")
    void cf000ycf024() {
        var sinInicial = new Modelo.ProtocoloM("X",
                java.util.List.of(Fixtures.est("A")), java.util.List.of(),
                java.util.List.of(), java.util.List.of());
        assertTrue(analizador.analizar(sinInicial).contiene("CF-000"));

        var dosIniciales = new Modelo.ProtocoloM("X",
                java.util.List.of(Fixtures.ini("A"), Fixtures.ini("B")), java.util.List.of(),
                java.util.List.of(), java.util.List.of());
        assertTrue(analizador.analizar(dosIniciales).contiene("CF-024"));
    }

    @Test
    @DisplayName("CF-023: referencia invalida a variable")
    void cf023() {
        var m = new Modelo.ProtocoloM("X",
                java.util.List.of(Fixtures.ini("A"), Fixtures.fin("B")),
                java.util.List.of(new Modelo.TransicionM("t", "A", "e", "B",
                        Fixtures.cmp("=", Fixtures.v("nope"), Fixtures.lit("1")), java.util.List.of())),
                java.util.List.of(), java.util.List.of());
        Analizador.Resultado r = analizador.analizar(m);
        assertTrue(r.contiene("CF-023"));
        assertFalse(r.contiene("CF-003")); // no inventar violacion por variable no resoluble
    }

    // ------------------------------------------- no determinismo tri-valorado

    @Test
    @DisplayName("DeterminismAnalyzer: CONFLICTO probado en I4, sin inventar certeza")
    void determinismAnalyzer() {
        var det = new DeterminismAnalyzer();
        var conflictos = det.analizar(Fixtures.conflicto());
        assertTrue(conflictos.stream().anyMatch(c -> c.compat() == DeterminismAnalyzer.Compat.CONFLICTO));
        // I3 tiene una sola transicion desde cada estado con evento dado
        assertTrue(det.analizar(Fixtures.invarianteViolado()).isEmpty());
    }
}
