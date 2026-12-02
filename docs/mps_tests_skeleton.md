# Esqueleto de pruebas MPS (`clinflow.tests`)

> ⚠️ **Aviso de versión.** `@TestCase`, `checkForErrors()`, `checkForWarnings()` y la forma de
> referenciar un nodo de otro modelo **varían entre versiones de MPS**. Todo lo marcado con
> **[verificar con autocompletado]** debe confirmarse en el IDE. La lógica de aserción, en
> cambio, es Java plano y no depende de la versión.

## Estrategia

Dos niveles, deliberadamente separados:

| Nivel | Dónde | Qué prueba |
|---|---|---|
| **Modelo** (typesystem, scoping) | `clinflow.tests` con `jetbrains.mps.lang.test` | que `I5` no compila y que el *scope* no cruza protocolos |
| **Razonador** (P1–P4) | `clinflow.tests` invocando `ClinFlow` | que cada modelo produce su `CF-00x` |

La segunda fila es la clave: **no se reimplementa el razonador dentro del lenguaje de test**.
Se llama a la fachada del runtime, que ya está cubierta por JUnit.

## Prerrequisitos

1. `clinflow.tests` tiene en `Used Languages`: `clinflow`, `jetbrains.mps.lang.test`
   **[verificar con autocompletado]** y `jetbrains.mps.baseLanguage`.
2. `clinflow.tests` tiene como **dependencia de módulo** a `clinflow.runtime`
   (`Module Properties → Dependencies → Add`).
3. `clinflow.tests` tiene importado el modelo del sandbox (`Model Properties → Imports`).
4. Existe `MpsAdapter` (ver `docs/hito3_razonador.md` §4).

## Esqueleto

```java
@TestCase                                            // [verificar con autocompletado]
public class SandboxCfTest {

    // Referencia a la raiz V1 del modelo clinflow.sandbox.
    // Se crea arrastrando el nodo con el modificador de referencia,
    // o con la expresion de referencia de nodo del lenguaje smodel.
    private final Protocolo v1 = <Protocolo V1>;     // [verificar con autocompletado]
    private final Protocolo i1 = <Protocolo I1>;
    private final Protocolo i2 = <Protocolo I2>;
    private final Protocolo i3 = <Protocolo I3>;
    private final Protocolo i4 = <Protocolo I4>;

    // ---------------------------------------------------------- P1..P4

    @Test
    public void v1_sinDiagnosticos() {
        var r = ClinFlow.analizar(MpsAdapter::aModelo, v1);
        assertTrue(r.ok(), () -> r.diagnosticos().toString());
    }

    @Test
    public void i1_estadoInalcanzable_CF004() {
        var r = ClinFlow.analizar(MpsAdapter::aModelo, i1);
        assertTrue(r.contiene("CF-004"));
        assertTrue(r.estadosInalcanzables().contains("Rehabilitacion"));
    }

    @Test
    public void i2_deadlock_CF001() {
        var r = ClinFlow.analizar(MpsAdapter::aModelo, i2);
        assertTrue(r.contiene("CF-001"));
    }

    @Test
    public void i3_invariante_CF003_conTestigo() {
        var r = ClinFlow.analizar(MpsAdapter::aModelo, i3);
        assertTrue(r.contiene("CF-003"));
        assertEquals(
                List.of("Ingreso", "--evaluar--> Triaje", "--administrar--> Tratamiento"),
                r.testigo());
    }

    @Test
    public void i4_conflicto_CF002() {
        var r = ClinFlow.analizar(MpsAdapter::aModelo, i4);
        assertTrue(r.contiene("CF-002"));
    }
}
```

## Pruebas de semántica estática

Estas sí dependen del lenguaje de test y de su API de comprobación de errores.

```java
@TestCase
public class SandboxTypesystemTest {

    // I5: guarda [edad] con variable ENTERO -> TS-01
    @Test
    public void i5_guardaNoBooleana_debeFallar() {
        Protocolo p = <Protocolo I5>;
        assertTrue(p.checkForErrors() > 0);          // [verificar con autocompletado]
    }

    // V1: no debe haber errores de typesystem
    @Test
    public void v1_sinErroresDeTipos() {
        Protocolo p = <Protocolo V1>;
        assertEquals(0, p.checkForErrors());         // [verificar con autocompletado]
    }
}
```

Si `checkForErrors()` no existe en tu versión, la alternativa documentada es una
`NodeTestOperation` que ejecute la comprobación de errores del nodo
**[verificar con autocompletado: nombre del concepto y de la operación]**.

## Prueba de scoping (la que casi nadie escribe)

El *scoping* no produce un "error" en el sentido del typesystem: produce una **ausencia** en el
completado. Por eso se prueba con dos protocolos:

```java
@Test
public void scoping_noCruzaProtocolos() {
    // A y B son dos raices distintas en el sandbox.
    // La transicion de A no debe poder apuntar a un estado de B.
    // Verificacion manual (no automatizable de forma estable):
    //   1. abrir el completado de Transicion.origen en A
    //   2. comprobar que los estados de B NO aparecen
    // Se documenta como criterio de aceptacion en docs/hito2_mps_setup.md, paso 5.
}
```

Automatizarlo requiere consultar el `Scope` del enlace por API
**[verificar con autocompletado]**. Si el tiempo aprieta, es aceptable dejarlo como
verificación manual documentada: es honesto y defendible en la defensa del proyecto.

## Cómo descubrir la API en tu versión

1. En `clinflow.tests`, escribe `@` en una clase y abre el completado: busca `TestCase`.
2. Abre el modelo de estructura de `jetbrains.mps.lang.test`
   (`Ctrl+Alt+S` sobre el lenguaje, o *Go to Structure*) y lista sus conceptos raíz.
3. Escribe `node.` sobre una variable `Protocolo` y busca `check` en el completado.
4. Anota el resultado en `docs/next_steps_ide.md` para que el resto del equipo no repita la
   búsqueda.

## Criterio de aceptación

- [ ] `clinflow.tests` compila con los dos `@TestCase`.
- [ ] Los 5 tests de `CF-00x` pasan contra el sandbox.
- [ ] `i5_guardaNoBooleana_debeFallar` pasa (el typesystem detecta `TS-01`).
- [ ] La prueba de *scoping* queda documentada como manual si no se automatiza.
- [ ] `mvn -q -B -f runtime/pom.xml test` sigue en verde (14 tests).
