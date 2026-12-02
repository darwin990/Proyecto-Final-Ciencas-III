# Estado real del proyecto MPS — ClinFlow

> **Corrección honesta.** Una nota previa mía indicaba que no existía proyecto MPS. **Es
> incorrecto.** El repositorio contiene un proyecto **JetBrains MPS real**, válido y
> serializado, que **no se reconstruyó**. Lo que sigue describe lo que **hay en disco**,
> separado de lo que se **puede verificar en este entorno**.

---

## 1. Ubicación y versión

| Dato | Valor (leído del disco) |
|---|---|
| Proyecto | `mps/ClinFlow` (nombre `ClinFlow`, `.mps/.name`) |
| Abrir en MPS | `File → Open Project → mps/ClinFlow` |
| Módulo Language | `ClinFlow` (`mps/ClinFlow/languages/ClinFlow/ClinFlow.mpl`) |
| UUID del lenguaje | `172cad9c-e12a-49dc-861c-0ecf911ec1dd` |
| `projectModules` | `.mps/modules.xml`: `ClinFlow.mpl`, `clinflow.sandbox.msd`, `clinflow.tests.msd` |
| Solución sandbox | `mps/ClinFlow/solutions/clinflow.sandbox` |
| Solución tests | `mps/ClinFlow/solutions/clinflow.tests` (modelo `tests@tests.mps`) |
| MPS instalado | **JetBrains MPS 2026.2** en `C:\Program Files\JetBrains\MPS 2026.2` (`bin\mps64.exe`, `bin\mps.bat`) |
| Persistence | `persistence version="9"`, `project version="4"`, `languageVersion="0"` |
| MPS project `.mps/` | `modules.xml`, `migration.xml`, `.name`, `.gitignore`, `vcs.xml`; `workspace.xml` ignorado |

**Fantasma git corregido:** un `mps/Project/...` quedó solo en el índice (sin contenido en
disco ni en HEAD). Fue des-stageado (`git restore --staged`). El proyecto real es
`mps/ClinFlow`. Se hizo **backup** en `C:\Users\moral\AppData\Local\Temp\opencode\clinflow-backup-*`
(`mps/`, `runtime/`, `docs/`, `.gitignore`, `Clinflow.zip`) antes de cualquier cambio.
`Clinflow.zip` (snapshot con `classes_gen`/`source_gen`, **no** es fuente y no se commitea)
está intacto.

**Git:** `.gitignore` restaurado a la versión versionada; `*.mps`, `*.mpsr`, `*.msd`,
`mps/ClinFlow/.mps/modules.xml`, `.mps/migration.xml`, `.mps/.name`, `.mps/vcs.xml`,
`.mps/.gitignore`, `lib/*.jar` **no** ignorados; `classes_gen/`, `source_gen/`,
`source_gen.caches/`, `test_gen/`, `test_gen.caches/`, `**/.mps/workspace.xml`, `**/target/`,
`**/build/`, `.idea/`, `*.iws`, `*.iml` ignorados (`git check-ignore`, case-sensitive).

---

## 2. Qué está realmente implementado en MPS

| Aspecto | Estado en disco | Fichero |
|---|---|---|
| **Structure** | **Completo: 15 conceptos propios**, sin errores | `ClinFlow.structure.mps` (51 `<node>`) |
| **Editor** | **Parcial**: `ConceptEditorDeclaration` para `Transicion` (name `--` origen evento destino, refs con `InlineEditorComponent`/`CellModel_ReferencePresentation`) + `CellModel_RefNodeList` + `CellModel_Horizontal` para `Protocolo.transiciones`. `jetbrains.mps.lang.editor.table` **importado** pero **no** se usa `table`. **No** muestra `guarda`/`efectos`. | `ClinFlow.editor.mps` (23 `<node>`) |
| **Constraints** | **VACÍO** (`<registry/>` sin `<node>`) | `ClinFlow.constraints.mps` |
| **Typesystem** | **VACÍO** | `ClinFlow.typesystem.mps` |
| **Behavior** | **VACÍO** | `ClinFlow.behavior.mps` |
| **Generator** | **Stub**: 1 `<node>`, mapping básico | `ClinFlow.generator.templates@generator.mps`; `generator/`; `ClinFlow.mpl` `<generator namespace="ClinFlow.generator">` |
| **Sandbox** | **Esqueleto vacío**: `Protocolo` sin `name`, `ContextoClinico` con 1 `Variable` sin `name` y `tipo[1]` no fijado, 1 `Estado` sin `name` (no inicial/final), 1 `Evento`, 1 `Transicion`. **No** es Caso A. | `clinflow.sandbox.demo.mps` (6 `<node>`) |
| **Tests MPS** | `tests@tests.mps` sin `<node>` | `clinflow.tests` |

---

## 3. `ClinFlow.structure` — inventario exacto (realidad, no diseño)

15 conceptos propios. **Módulo `ClinFlow`, no `clinflow`.**

| # | Concepto | `extends` / `implements` | Propiedades | Hijos | Referencias |
|---|---|---|---|---|---|
| 1 | `Protocolo` | `BaseConcept`, `INamedConcept`; **rootable** | `name` | `contexto[1]`, `estados[1..n]`, `eventos[1..n]`, `transiciones[1..n]`, `invariantes[0..n]` | — |
| 2 | `Estado` | `BaseConcept`, `INamedConcept`; **abstract** | `name` | — | — |
| 3 | `EstadoInicial` | `Estado` | — | — | — |
| 4 | `EstadoFinal` | `Estado`, `INamedConcept` | `name` | — | — |
| 5 | `Transicion` | `BaseConcept`, `INamedConcept` | `name` | `guarda[0..1] : Expr`, `efectos[0..n] : Efecto` | `origen[1] : Estado`, `destino[1] : Estado`, `evento[1] : Evento` |
| 6 | `Evento` | `BaseConcept`, `INamedConcept` | `name` | — | — |
| 7 | `Efecto` | `BaseConcept` | — | `valor[1] : Literal` | `variable[1] : Variable` |
| 8 | `Expr` | **`InterfaceConceptDeclaration`** | — | — | — |
| 9 | `VarRef` | `BaseConcept`; implements `Expr` | — | — | `variable[1] : Variable` |
| 10 | `Literal` | `BaseConcept`; implements `Expr` | `valor : string` | — | — |
| 11 | `Comparacion` | `BaseConcept`; implements `Expr` | `operador : string` | `izquierda[1] : Expr`, `derecha[1] : Expr` | — |
| 12 | `Invariante` | `BaseConcept`, `INamedConcept` | `name` | `expr[1] : Expr` | `estado[0..1] : Estado` |
| 13 | `ContextoClinico` | `BaseConcept`, `INamedConcept` | `name` | `tipo[1] : Tipo`, `variables[1..n] : Variable` | — |
| 14 | `Variable` | `BaseConcept`, `INamedConcept` | `name` | — | `tipo[1] : Tipo` |
| 15 | `Tipo` | `BaseConcept`, `INamedConcept` | `name`, `valores : string` | — | `super[0..1] : Tipo` |

### Corrección aplicada (bug concreto encontrado)

`Transicion.evento` referenciaba **`Estado`** en vez de **`Evento`**:

```xml
<!-- ANTES -->
<ref role="20lvS9" node="3YNif6y0$d1" resolve="Estado" />
<!-- DESPUÉS (ids verificados dentro del mismo fichero; sin inventar formato) -->
<ref role="20lvS9" node="3YNif6y0zPy" resolve="Evento" />
```

Sin ese fix, `evento` no resolvería. **Verificar en MPS con `Ctrl+F9`.**

### Discrepancias reales vs. diseño previo en `docs/`

No se reescriben `hito1-3`; estas notas son la verdad del disco. El adaptador real debe
ajustarse aquí (no al diseño idealizado):

1. **Módulo `ClinFlow`**, no `clinflow`. Paquete `ClinFlow.structure`, `ClinFlow.*`.
2. **`Efecto.valor` es hijo `Literal`**, no propiedad `valor` string. Adaptador:
   `ef.getValor().getValor()`. (`Efecto` no tiene propiedad `valor`.)
3. **`ContextoClinico.tipo[1]`**, no `tipos[0..n]`. Hoy **solo un `Tipo` por contexto**.
   El runtime `Modelo` sí admite múltiples `VariableM` con dominio; el adaptador extrae el
   dominio del `Tipo` referenciado por cada `Variable`. *Recomendado en MPS (no aplicado,
   no verificable sin IDE):* `tipo[1]` → `tipos[0..n]` para varios `Tipo`, o `Tipo` global.
4. **`Invariante` no tiene `descripcion`.** El runtime `InvarianteM.descripcion` recibe
   `null`. (Si se quiere, añadir propiedad en MPS; no aplicado.)
5. **`Transicion.guarda`** es el nombre del *link* (no `expr`). `guarda[0..1]` en disco;
   el razonador usa **una** condición.
6. **`Tipo.valores`** es `string` (dominio finito, ej. `"0,17,18,65"`); `Tipo.super`.
   Sin `valores`, el dominio del runtime cae a `["0"]` → la propiedad de finitud depende de
   rellenarla. *Pendiente en MPS.*
7. **`Transicion.evento`** ahora `Evento` (fix #3.1). **Editor no muestra `guarda`.**
8. **`ClinFlow.editor` importa `editor.table`** pero usa `CellModel_RefNodeList`, no `table`.
9. **`Constraints`/`Typesystem`/`Behavior` vacíos.** Ver §5.
10. **Sandbox vacío.** Ver §6.

---

## 4. Mapeo exigido §8 → lo que existe (no se duplica)

| §8 nombre sugerido | Equivalente real |
|---|---|
| `ProtocolModel` | `ClinFlow.structure.Protocolo` ≡ `clinflow.runtime.Modelo.ProtocoloM` |
| `State` | `Estado`/`EstadoInicial`/`EstadoFinal` ≡ `EstadoM` |
| `Transition` | `Transicion` ≡ `TransicionM` |
| `Condition` | `Expr`(iface)/`VarRef`/`Literal`/`Comparacion` ≡ `ExprM`/`VarM`/`LitM`/`CmpM` |
| `Variable` | `Variable` ≡ `VariableM` |
| `Invariant` | `Invariante` ≡ `InvarianteM` |
| `ReachabilityAnalyzer` | `Analizador` (BFS sobre `S×C`) |
| `DeadlockAnalyzer` | `Analizador` `CF-001` |
| `DeterminismAnalyzer` | `clinflow.runtime.DeterminismAnalyzer` (CONFLICTO/EXCLUSIVAS/DESCONOCIDO) |
| `InvariantAnalyzer` | `Analizador` `CF-003` |
| `AnalysisResult` | `Analizador.Resultado` (+`WellFormedness`, `CF-02x`) |
| `ReportGenerator` | `clinflow.runtime.Generador` (JSON/PlantUML/informe) |

**Razonador real (verificado):** `runtime/`, `mvn test` → **14 tests, 0 failures**. Núcleo
BFS `O(|C|·(|S|+|T|))`, `|C|=Π|Dᵢ|`, `CF-000..CF-004` + `CF-010` + **`CF-02x` boa-formacao**
(`WellFormedness`, se omite el grafo si hay error estructural, no se inventa *deadlock*),
`CF-001`, `CF-002`, `CF-003`+testigo, `CF-004`, **lógica tri-valorada `DESCONOCIDO`, no se
inventa certeza**. `ClinFlow` facade + `AdaptadorProtocolo` + `FakeAdapter`.
Contrato `AdaptadorProtocolo<S>`; `MpsAdapter` (§hito3) **pendiente** de compilar contra
`ClinFlow.structure.*`.

---

## 5. Constraints y Typesystem (§6/§7): vacíos → receta exacta (no se inventa)

`ClinFlow.constraints.mps` y `ClinFlow.typesystem.mps` están vacíos. No se rellena a mano
XML sin verificar. En MPS (`Ctrl+F9` después):

**Constraints** (`ClinFlow.constraints`, `ScopingRule`; `SearchScope`; confirmar sintaxis con
autocompletado; base en `docs/hito2_mps.md` §3):
- `Transicion.origen/destino` → `ancestors<Protocolo>.descendants<Estado>`
- `Transicion.evento` → `ancestors<Protocolo>.descendants<Evento>`
- `VarRef.variable` / `Efecto.variable` → `ancestors<ContextoClinico>.descendants<Variable>`
- `Variable.tipo` / `ContextoClinico.tipo(s)` → `ancestors<ContextoClinico>.descendants<Tipo>`
- `Invariante.estado` → `ancestors<Protocolo>.descendants<Estado>`
- Reglas que prohíben: referencias a estado inexistente, transición sin origen/destino,
  referencia a variable inexistente, **más de un `EstadoInicial`**, **`Protocolo` sin
  `EstadoInicial`**, invariante sin `expr`. *(Además, el runtime `WellFormedness` los
  detecta: `CF-000/020/021/022/023/024/025/026/027`.)*

**Typesystem** (`ClinFlow.typesystem`; `CheckingRule`, `InferenceRule`, `SubtypingRule`;
operadores `:==`,`:!=`,`:<:`,`error "…" -> node;`; confirmar con autocompletado; base en
`docs/hito2_mps.md` §4 + `docs/hito2_mps_setup.md` §6):
- Literales booleanos/numéricos/texto; `VarRef`→`Variable.tipo`; `Comparacion`→BOOLEANO.
- Compatibilidad entre operandos; **condición de transición booleana** (`guarda` : BOOLEANO).
- Operaciones booleanas; `SubtypingRule` `Tipo.super`. `TS-01..TS-08`.
- **Además**, el runtime aplica boa-formacao + tri-valorado independientemente del typesystem.

---

## 6. Sandbox (§10) — pendiente en MPS + receta

`clinflow.sandbox.demo.mps` es un esqueleto vacío. No se inyecta XML `.mps` a mano. Casos
listos como **especificación verificable** en `docs/sandbox/` (V1/I1/I4) y como **modelo
plano ejecutable** en `runtime/.../Fixtures.java`. Receta MPS para Caso A (PRIORIDAD 2):

1. Raíz `Protocolo`, `name=Sepsis`, `contexto` con `Tipo` `ENTERO` `valores="0,17,18,65"`
   + `Variable edad.tipo→ENTERO`, `eventos`, `transiciones`, `invariantes`.
2. ≥3 estados: `EstadoInicial Ingreso`, `Estado Triaje`, `EstadoFinal Alta`. (Caso A base
   del runtime: `Ingreso,Triaje,Tratamiento,Derivacion,Alta`.)
3. `Transicion`s con `origen`/`destino` → estados, `evento` → `Evento`, `guarda`,`efectos`.
4. `Ctrl+F9`. Verificar no aparecen referencias pendientes tras el fix `evento→Evento`.
Casos B/C/D (`docs/sandbox/I1/I2/I4`): añadir estado sin entrada; estado no final sin salida;
dos `evento` iguales con condiciones solapadas. Equivalentes ejecutables en `Fixtures`.

---

## 7. Qué se VERIFICÓ en este entorno y qué NO

**Verificado (evidencia reproducible):**
- `mvn -q -B -f runtime/pom.xml test` → `Tests run: 14, Failures: 0, Errors: 0`. (Java puro.)
- XML **bien formado** de los 17 ficheros `.mps/.mpl/.msd` (parser XML, sin errores).
- **Sin referencias `<ref node=X>` pendentes**, **sin `<node id>` duplicados**, análisis
  **case-sensitive** (MPS lo es), sobre los **8 modelos fuente**, `classes_gen`/`source_gen`
  excluidos → `problems=0`.
- `git check-ignore` (case-sensitive): fuente no ignorada; artefactos ignorados.
- `ClinFlow.structure` no tenía `evento→Evento`; aplicado el fix y re-escaneado sin pendientes.
- MPS **2026.2 instalado** en `C:\Program Files\JetBrains\MPS 2026.2`.

**NO verificado (honesto; requiere MPS con display y `Ctrl+F9`):**
- **Que MPS abra `mps/ClinFlow`**, cargue todos los modelos y no marque errores. No hay
  display en este sandbox; `mps.bat`/`mps64.exe` lanzan GUI; no se puede ejecutar `Ctrl+F9`
  ni regenerar `classes_gen`/`source_gen`. **No se afirma que MPS reconozca el modelo.**
- Que `ClinFlow.constraints`/`ClinFlow.typesystem` (vacíos) impongan las reglas de §5. Por
  eso hay boa-formacao + tri-valorado en el runtime.
- Que `MpsAdapter` **compile** contra `ClinFlow.structure.*` (no se añade `MPS.OpenAPI` al
  classpath aquí). Sintaxis `getX()` **[verificar con autocompletado]**.
- Sintaxis de `SearchScope`, `typeof :==/:!=/:<:`, `error ->`, `@TestCase`/`checkForErrors`,
  `CellModel` de `editor.table`, **salida de `Generator`** → **[verificar con autocompletado]**;
  nada se inventa.

---

## 8. Pasos exactos en MPS (verificación de PRIORIDAD 1–5)

1. `File → Open Project → mps/ClinFlow` (MPS 2026.2). No recrear.
2. `Ctrl+F9`. **Esperado:** sin errores; referencia `evento→Evento` resuelta.
   Si hay migración, revisar `.mps/migration.xml`, no borrar `.mps/modules.xml`.
3. `git status`: `classes_gen`, `source_gen`, `**/.mps/workspace.xml` ignorados; `.mps/modules.xml`,
   `.mps/migration.xml`, `*.mps`, `*.msd`, `*.mpl` presentes.
4. Completar `ClinFlow.constraints` + `ClinFlow.typesystem` con §5. `Ctrl+F9`.
5. Completar editor `guarda`/`efectos` + tabla `editor.table`. 
6. Sandbox Caso A + B + C + D (§6). `Ctrl+F9`. Sin pendientes.
7. Generator → artefacto; `mvn -q test`; `ClinFlow.analizar(MpsAdapter::aModelo, node)`.
