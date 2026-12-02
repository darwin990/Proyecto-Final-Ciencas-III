# Auditoría de entrega — ClinFlow

> Auditoría contrastada con los archivos reales (no se da por implementado lo que solo
> figura en README). Verificado ejecutando: `scripts/mps-rebuild.ps1` → **BUILD SUCCESSFUL**
> y `mvn -q -B -f runtime/pom.xml test` → **`Tests run: 14, Failures: 0`**.
> Clasificación: **IMPLEMENTADO Y VERIFICADO** / **IMPLEMENTADO PARCIALMENTE** /
> **DOCUMENTADO, NO VERIFICADO** / **NO IMPLEMENTADO**.

## Proyecto MPS

| Requisito académico | Estado | Evidencia | Archivo | Qué falta |
|---|---|---|---|---|
| Proyecto MPS 2026.2 funcional | IMPLEMENTADO Y VERIFICADO | `Build → Rebuild` headless `BUILD SUCCESSFUL`; `mps(ClinFlow)` | `mps/ClinFlow`, `scripts/mps-rebuild.ps1`, `mps/ClinFlow/build.mps.xml` | `Ctrl+F9` GUI no ejecutado; verificado headless |
| 15 conceptos propios | IMPLEMENTADO Y VERIFICADO | 15 `ConceptDeclaration`; `Expr` interfaz | `mps/ClinFlow/languages/ClinFlow/models/ClinFlow.structure.mps` | `EstadoFinal` sin `resultado`; `Efecto.valor:Literal`; `ContextoClinico.tipo[1]`; `evento→Evento` (corregido) |
| Structure | IMPLEMENTADO Y VERIFICADO | herencia, cardinalidades, refs, `INamedConcept` | `ClinFlow.structure.mps` | — |
| Editor | IMPLEMENTADO PARCIALMENTE | `Estado`,`Transicion`,`Protocolo`,`CellModel_*`,`editor.table`; **`Estado` verificado** | `ClinFlow.editor.mps` | `guarda`/`efectos`, `CellModel_RefNode`, tabla `editor.table`, `EstadoInicial/Final` propios, resto editores |
| Constraints | NO IMPLEMENTADO | modelo **vacío** `<registry/>` | `ClinFlow.constraints.mps` | `ConceptConstraints`,`NodeProperty`,`NodeReferent` (reales) + `SearchScope`; no se implementó |
| Typesystem | NO IMPLEMENTADO | modelo **vacío** | `ClinFlow.typesystem.mps` | `CheckingRule`/`InferenceRule`/`SubtypingRule`; no se implementó |
| Behavior | NO IMPLEMENTADO | modelo vacío | `ClinFlow.behavior.mps` | no exigido; no implementado |
| Generator MPS | IMPLEMENTADO PARCIALMENTE | `ClinFlow.generator`, 1 nodo, `ClinFlow.generator.templates@generator.mps`; `build.mps.xml` dispara `<generate>` | `ClinFlow.mpl`, `.../generator/...` | salida JSON/texto MPS; distinto del runtime Java |
| Sandbox MPS | NO IMPLEMENTADO | modelo `clinflow.sandbox.demo.mps` vacío | `solutions/clinflow.sandbox/...` | `ClinFlowDemo`; no se falsifica `.mps`. **Pero** hay casos ejecutables en `docs/sandbox/` + `Fixtures` |
| Pruebas `jetbrains.mps.lang.test` | NO IMPLEMENTADO / NO VERIFICADO | `clinflow.tests` `tests@tests.mps` sin `<node>`; `docs/mps_tests_skeleton.md` | `solutions/clinflow.tests`, `docs/mps_tests_skeleton.md` | **no son** las 14 pruebas Java |
| Rebuild headless | IMPLEMENTADO Y VERIFICADO | `<generate>`, `BUILD SUCCESSFUL` | `scripts/mps-rebuild.ps1`, `mps/ClinFlow/build.mps.xml` | no es `Ctrl+F9` GUI; `mpsant` no usado |

## Razonador Java (verificado)

| Requisito | Estado | Evidencia | Archivo |
|---|---|---|---|
| Modelo formal (finito) | IMPLEMENTADO Y VERIFICADO | `Modelo`, `P=(S,s₀,F,Ev,T,C,γ,δ,Φ)`, `|C|=Π|Dᵢ|`; `docs/hito1_propuesta.md` §5 | `runtime/.../Modelo.java`, `docs/hito1_propuesta.md` |
| Adaptador | IMPLEMENTADO PARCIALMENTE | `AdaptadorProtocolo<S>`; `FakeAdapter`; `ClinFlow.*`. **`MpsAdapter` no compilado** | `runtime/.../AdaptadorProtocolo.java`, `ClinFlow.java`, `FakeAdapter.java`, `docs/hito3_razonador.md` §4 |
| BFS `S×C`, todo `c₀∈C` | IMPLEMENTADO Y VERIFICADO | `Analizador`, `O(|C|·(|S|+|T|))`, tope 200k `CF-010` | `Analizador.java` |
| Alcanzabilidad | IMPLEMENTADO Y VERIFICADO | `CF-004`; test `estadoInalcanzable` | `Analizador.java`, `AnalizadorTest` |
| Deadlock | IMPLEMENTADO Y VERIFICADO | `CF-001`, no confunde `EstadoFinal`; test | `Analizador.java` |
| No determinismo | IMPLEMENTADO Y VERIFICADO | `CF-002` + `DeterminismAnalyzer` `CONFLICTO/EXCLUSIVAS/DESCONOCIDO` | `Analizador.java`, `DeterminismAnalyzer.java` |
| Invariantes | IMPLEMENTADO Y VERIFICADO | `CF-003` + testigo BFS; alcance `Invariante.estado` | `Analizador.java` |
| Evaluación tri-valorada | IMPLEMENTADO Y VERIFICADO | `Evaluador.Tri`; `DESCONOCIDO≠FALSO`; no inventa certeza | `Evaluador.java` |
| WellFormedness | IMPLEMENTADO Y VERIFICADO | `CF-000,CF-020..CF-027`, omite grafo si error estructural | `WellFormedness.java` |
| Generador | IMPLEMENTADO Y VERIFICADO | JSON + PlantUML + informe; test | `Generador.java` |
| 14 pruebas Java | IMPLEMENTADO Y VERIFICADO | `Tests run: 14, Failures: 0` | `runtime/.../AnalizadorTest.java`, `Fixtures.java` |

**CF reales:** `CF-000,CF-001,CF-002,CF-003,CF-004,CF-010,CF-020,CF-021,CF-022,CF-023,CF-024,CF-025,CF-026,CF-027` (+`CF-02x`). Verificado en código.

## Integración MPS↔Java

**INTEGRACIÓN PENDIENTE** (no reclamar): `MpsAdapter` no compilado sin `MPS.OpenAPI` en classpath; Generator MPS no llama al runtime verificado; `jetbrains.mps.lang.test` no corre.

## Casos de prueba

**PARCIAL:** `docs/sandbox/` V1/I1/I2/I3/I4 + `expected_outputs`; `Fixtures` V1/I1/I2/I3/I4/E1; **no** son modelos `.mps` de Sandbox. `docs/MPS_REAL_STATUS` no es modelo.
