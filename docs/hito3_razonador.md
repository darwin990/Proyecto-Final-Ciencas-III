# Hito 3 — Razonador, generación y pruebas

## 1. Arquitectura

```
modelo MPS (SNode)                librería Java pura                 salidas
┌──────────────────┐   adapter   ┌───────────────┐   analiza   ┌──────────────┐
│ Protocolo        │ ──────────► │ Modelo plano  │ ──────────► │ Resultado    │
│  (ClinFlow)      │             │ (records)     │             │ + testigo    │
└──────────────────┘             └───────────────┘             └──────┬───────┘
                                        ▲                             │
                                        │                        Generador
                                   JUnit (sin MPS)          JSON · PlantUML · MD
```

**Decisión de arquitectura:** el razonador **no depende de MPS**. `MpsAdapter` traduce los
`SNode` a records inmutables (`Modelo.ProtocoloM`). Consecuencias:

- los tests corren con `mvn test` en segundos, sin arrancar el IDE;
- el razonador se puede reutilizar desde una CLI o un servicio;
- una actualización de MPS solo afecta al adaptador (≈120 líneas).

Esta separación es, además, el argumento de la sección crítica del video: **el DSL aporta la
gramática y la semántica estática; el razonador aporta la semántica dinámica**, y ambos se
validan por separado.

---

## 2. Algoritmos

### 2.1 Búsqueda en anchura sobre configuraciones

```
analizar(P):
  indexar transiciones por estado de origen
  alcanzados ← ∅
  para cada contexto inicial c₀ ∈ C:          # |C| = Π |Dᵢ|
      BFS desde (s₀, c₀)
  reportar S \ alcanzados como CF-004

BFS(q₀):
  cola ← [q₀];  vistos ← {q₀}
  mientras cola ≠ ∅:
      q ← cola.desencolar()
      habilitadas ← { t ∈ T : origen(t) = q.estado ∧ γ(t)(q.ctx) }
      si habilitadas = ∅ ∧ q.estado ∉ F:  CF-001 (deadlock)
      agrupar habilitadas por evento; si |grupo| > 1:  CF-002 (conflicto)
      para cada φ ∈ Φ con alcance q.estado:
          si ¬φ(q.ctx):  CF-003 + testigo(camino BFS)
      para cada t ∈ habilitadas:
          q' ← (destino(t), δ(t)(q.ctx))
          si q' ∉ vistos: padre(q') ← q; cola.encolar(q')
```

### 2.2 Catálogo de diagnósticos

| Código | Propiedad | Significado |
|---|---|---|
| `CF-000` | — | El protocolo no declara estado inicial |
| `CF-001` | P2 | *Deadlock*: estado no final sin transiciones habilitadas |
| `CF-002` | P3 | No determinismo: dos transiciones habilitadas para el mismo evento |
| `CF-003` | P4 | Invariante violado, con **testigo de longitud mínima** |
| `CF-004` | P1 | Estado inalcanzable para todo contexto |
| `CF-010` | — | Análisis truncado por explosión de estados (advertencia) |

### 2.3 Complejidad

| Fase | Tiempo | Espacio |
|---|---|---|
| Construcción de `C` | `O(|C|)` | `O(|C|)` |
| BFS completo | `O(|C| · (|S| + |T|))` | `O(|S| · |C|)` |
| Invariantes | `O(|C| · |S| · |Φ|)` | `O(1)` |
| Testigo | `O(|S| · |C|)` | `O(|S| · |C|)` |

`|C|` es el producto de los dominios: **el riesgo real es la explosión de estados**. El
analizador corta a las 200 000 configuraciones y emite `CF-010` en vez de colgarse.

---

## 3. Código del razonador (extractos reales del repositorio)

### 3.1 Modelo plano

```java
public record ProtocoloM(String nombre, List<EstadoM> estados,
                         List<TransicionM> transiciones,
                         List<InvarianteM> invariantes,
                         List<VariableM> variables) {}

public record EstadoM(String nombre, boolean inicial, boolean esFinal) {}
public record VariableM(String nombre, List<String> dominio) {}
public record TransicionM(String nombre, String origen, String evento, String destino,
                          ExprM guarda, List<EfectoM> efectos) {}
public record InvarianteM(String nombre, String descripcion, String estado, ExprM expr) {}

public sealed interface ExprM permits VarM, LitM, CmpM {}
public record VarM(String variable) implements ExprM {}
public record LitM(String valor) implements ExprM {}
public record CmpM(String operador, ExprM izquierda, ExprM derecha) implements ExprM {}
```

`VariableM.dominio` es la materialización de la decisión de finitud: la lista **es** el
conjunto `Dᵢ`. Sin ella no hay decidibilidad.

### 3.2 Núcleo del BFS

```java
while (!cola.isEmpty()) {
    Config q = cola.poll();

    List<TransicionM> habilitadas = porOrigen.getOrDefault(q.estado(), List.of()).stream()
            .filter(t -> Evaluador.verdadero(t.guarda(), q.ctx()))
            .toList();

    if (habilitadas.isEmpty() && !esFinal(q.estado())) {
        registrar(ERROR, "CF-001", "Deadlock en \"" + q.estado() + "\" ...", q.estado());
    }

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
```

La configuración es un `record` con `Map` como campo: `equals`/`hashCode` estructurales, sin
claves concatenadas ni riesgo de colisión de nombres.

### 3.3 Testigo mínimo

```java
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
```

Salida real para el modelo inválido I3:

```
Ingreso
--evaluar--> Triaje
--administrar--> Tratamiento
```

Ese camino **es la demostración**: el razonador no dice "puede fallar", exhibe el fallo.

---

## 4. Adaptador MPS

> **Realidad del modelo (no diseño):** módulo `ClinFlow`, `Efecto.valor` es **hijo `Literal`**
> (`ef.getValor().getValor()`), `ContextoClinico.tipo[1]` (no `tipos`), `Invariante` **sin
> `descripcion`**, `Transicion.guarda`, `evento→Evento`. Detalle y discrepancias:
> `docs/MPS_REAL_STATUS.md`. Sintaxis `getX()` **[verificar con autocompletado]**.
> `MpsAdapter` **no compila aquí** (sin `MPS.OpenAPI` en el classpath); pendiente en MPS.

En `clinflow.runtime` (dependencia del lenguaje), una clase que traduce el `SNode`:

```java
public final class MpsAdapter {

    public static Modelo.ProtocoloM aModelo(Protocolo p) {
        List<Modelo.EstadoM> estados = p.getEstados().stream()
                .map(e -> new Modelo.EstadoM(
                        e.getName(),
                        e instanceof EstadoInicial,
                        e instanceof EstadoFinal))
                .toList();

        List<Modelo.VariableM> variables = p.getContexto().getVariables().stream()
                .map(v -> new Modelo.VariableM(v.getName(), dominio(v.getTipo())))
                .toList();

        List<Modelo.TransicionM> transiciones = p.getTransiciones().stream()
                .map(t -> new Modelo.TransicionM(
                        t.getName(),
                        t.getOrigen().getName(),
                        t.getEvento().getName(),
                        t.getDestino().getName(),
                        expr(t.getGuarda()),
                        t.getEfectos().stream()
                                .map(ef -> new Modelo.EfectoM(ef.getVariable().getName(), ef.getValor()))
                                .toList()))
                .toList();

        List<Modelo.InvarianteM> invariantes = p.getInvariantes().stream()
                .map(i -> new Modelo.InvarianteM(
                        i.getName(), i.getDescripcion(),
                        i.getEstado() == null ? null : i.getEstado().getName(),
                        expr(i.getExpr())))
                .toList();

        return new Modelo.ProtocoloM(p.getName(), estados, transiciones, invariantes, variables);
    }

    private static List<String> dominio(Tipo t) {
        // Tipo.valores es obligatorio: define D_i y con ello |C|
        return Arrays.stream(t.getValores().split(",")).map(String::trim).toList();
    }

    private static Modelo.ExprM expr(Expr e) {
        if (e == null) return null;
        if (e instanceof VarRef r) return new Modelo.VarM(r.getVariable().getName());
        if (e instanceof Literal l) return new Modelo.LitM(l.getValor());
        if (e instanceof Comparacion c) {
            return new Modelo.CmpM(c.getOperador(), expr(c.getIzquierda()), expr(c.getDerecha()));
        }
        throw new IllegalArgumentException("Expresion no soportada: " + e);
    }
}
```

> Los nombres `getEstados()`, `getContexto()`, etc. los genera MPS a partir de los *links* de
> Structure. Si cambias un nombre en Structure, el compilador del adaptador lo delata.

---

## 5. Generator y TextGen

### 5.1 Salidas

| Artefacto | Formato | Consumidor |
|---|---|---|
| `protocolo.json` | JSON | Backend / dashboard |
| `protocolo.puml` | PlantUML | Diagrama de estados en la documentación |
| `informe.md` | Markdown | Anexo del informe técnico |

### 5.2 Generación desde MPS

En el `generator` del lenguaje, una `MappingConfiguration` con una **root mapping rule**
`Protocolo → File`, cuyo cuerpo llama a la librería:

```java
String json = Generador.json(MpsAdapter.aModelo(node), new Analizador().analizar(...));
```

y escribe el contenido con el mecanismo de ficheros del generador. Para el informe legible se
usa `jetbrains.mps.lang.textGen`:

```
textGen for concept Protocolo

  append "protocolo " name " v" version newline
  append "estados: " estados.size newline
  append "transiciones: " transiciones.size newline
  append "configuraciones exploradas: " configuraciones newline
```

**Punto teórico:** el generador es una **traducción dirigida por sintaxis**. MPS separa el
*qué* (reglas de mapeo) del *cómo* (texto), igual que un esquema de traducción en teoría de
compiladores.

### 5.3 Ejemplo de salida PlantUML (real, generado por el código del repo)

```plantuml
@startuml
title Sepsis
[*] --> Ingreso
Ingreso --> Triaje : evaluar
Triaje --> Tratamiento : administrar [edad >= 18]
Triaje --> Derivacion : derivar [edad < 18]
Tratamiento --> Alta : mejorar
Derivacion --> [*]
Alta --> [*]
@enduml
```

---

## 6. Pruebas

### 6.1 Suite JUnit (verificación real, ejecutada)

`runtime/src/test/java/clinflow/runtime/AnalizadorTest.java` — 7 casos:

| Test | Modelo | Qué afirma |
|---|---|---|
| `protocoloValido` | V1 | `ok()`, 4 contextos, sin inalcanzables |
| `estadoInalcanzable` | I1 | `CF-004` y lista exacta `[Rehabilitacion]` |
| `deadlock` | I2 | `CF-001` y `!ok()` |
| `invariante` | I3 | `CF-003` y testigo exacto de 3 pasos |
| `conflicto` | I4 | `CF-002` |
| `efectos` | E1 | el efecto `alergia := NINGUNA` evita el falso positivo |
| `generadores` | V1 | PlantUML, JSON e informe bien formados |

Ejecución:

```bash
cd runtime
mvn test
```

Resultado obtenido en este repositorio:

```
Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
```

**El test `efectos` es el más importante:** demuestra que el razonador distingue "el invariante
se cumple porque el contexto evolucionó" de "se cumple por casualidad". Sin `δ` (efectos), el
análisis sería insonoro.

### 6.2 Pruebas dentro de MPS (`jetbrains.mps.lang.test`)

Para validar el **modelo** (no la librería) se usa el lenguaje de test de MPS:

1. Modelo `clinflow.sandbox.tests` con `jetbrains.mps.lang.test` en *Used Languages*.
2. Una clase `BaseLanguage` anotada con `@TestCase` (o una raíz `TestCase`, según versión).
3. Un método por escenario, que referencia el nodo raíz del sandbox y afirma el resultado:

```java
@TestCase
public class SandboxTest {

    @Test
    public void i5GuardaNoBooleanaDebeFallar() {
        Protocolo p = <Protocolo I5>;          // referencia al nodo del sandbox
        assertTrue(p.checkForErrors() > 0);
    }

    @Test
    public void v1NoDebeTenerErrores() {
        Protocolo p = <Protocolo V1>;
        assertEquals(0, p.checkForErrors());
    }
}
```

> Los nombres exactos de las operaciones (`checkForErrors`, `@TestCase`) cambian entre
> versiones de MPS. En 2023.3+ el patrón es: clase `BaseLanguage` + `@TestCase` + operaciones
> de nodo del lenguaje de test. Si el asistente no ofrece `checkForErrors`, usa
> `NodeTestOperation` con la comprobación de errores del nodo.

**Reparto de responsabilidades de prueba:**

| Nivel | Herramienta | Qué cubre |
|---|---|---|
| Modelo | `jetbrains.mps.lang.test` | errores de typesystem y *scoping* (I5, I6) |
| Razonador | JUnit 5 | propiedades P1–P4 y generadores |
| Integración | `Rebuild Project` + `mvn test` en CI | que el adaptador sigue compilando |

---

## 7. Limitaciones (material para el análisis crítico)

1. **Explosión de estados.** `|C|` crece como el producto de los dominios. 5 variables de 10
   valores son 100 000 configuraciones. Mitigación: tope + `CF-010`, no una solución.
2. **Abstracción de dominios.** El análisis es tan bueno como los valores elegidos en
   `Tipo.valores`. Si falta un umbral, la guarda puede ser inalcanzable y el verificador
   dirá "seguro" sin serlo (por eso existe TS-08).
3. **Sin concurrencia.** Un paciente por corrida; dos pacientes interactuando requieren redes
   de Petri, donde la alcanzabilidad es indecidible en general.
4. **Sin tiempo.** Un *timeout* clínico ("si no mejora en 24 h") no se expresa; requeriría
   autómatas temporizados.
5. **Invariantes sin cuantificadores.** "Ningún fármaco de la lista se administra dos veces"
   no se puede escribir con la gramática actual de `Expr`.

Cada limitación se corresponde con una extensión concreta: eso es el "trabajo futuro".
