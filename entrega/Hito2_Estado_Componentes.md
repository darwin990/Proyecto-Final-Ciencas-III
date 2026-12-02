# Hito 2 — Estado real de componentes

| Componente | Estado | Evidencia |
|---|---|---|
| MPS 2026.2 | IMPLEMENTADO Y VERIFICADO | `C:\Program Files\JetBrains\MPS 2026.2`; `mps(ClinFlow)` |
| Rebuild headless | IMPLEMENTADO Y VERIFICADO | `scripts/mps-rebuild.ps1`; `build.mps.xml`; **BUILD SUCCESSFUL** |
| Structure (15) | IMPLEMENTADO Y VERIFICADO | `ClinFlow.structure.mps`; `evento→Evento` |
| Editor `Estado` | IMPLEMENTADO Y VERIFICADO | `ConceptEditorDeclaration`, `<generate>`, `Estado_Editor` |
| Editor `Protocolo` | IMPLEMENTADO PARCIALMENTE | `CellModel_RefNodeList`; no jerárquico completo |
| Editor `Transicion` | IMPLEMENTADO PARCIALMENTE | sin `guarda`/`efectos`, `CellModel_RefNode` |
| `editor.table` | IMPLEMENTADO PARCIALMENTE | importado; no `table` |
| Constraints MPS | NO IMPLEMENTADO | `ClinFlow.constraints.mps` vacío |
| Typesystem MPS | NO IMPLEMENTADO | `ClinFlow.typesystem.mps` vacío |
| Behavior MPS | NO IMPLEMENTADO | `ClinFlow.behavior.mps` vacío |
| Generator MPS | IMPLEMENTADO PARCIALMENTE | `ClinFlow.generator`; no integrado; distinto del runtime |
| Sandbox MPS `ClinFlowDemo` | NO IMPLEMENTADO | `clinflow.sandbox.demo.mps` vacío; no se inventa `.mps`. **No** = `Fixtures` |
| `jetbrains.mps.lang.test` | NO IMPLEMENTADO / NO VERIFICADO | `clinflow.tests` vacío; `docs/mps_tests_skeleton.md`. **No** = JUnit Java |
| Runtime Java + `MpsAdapter` | PARCIAL | runtime verificado; `MpsAdapter` no compilado; integración pendiente |

**Verificación vs diseño.** `IMPLEMENTADO Y VERIFICADO` = ejecutado (`BUILD SUCCESSFUL`,`mvn 14`, XML). No se reclama lo `NO`. Ver `docs/ENTREGA_AUDITORIA.md`, `docs/GUIA_PRUEBAS_MPS.md`, `docs/MPS_REAL_STATUS.md`.
