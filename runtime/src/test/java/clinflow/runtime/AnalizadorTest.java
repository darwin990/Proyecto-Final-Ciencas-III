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
}
