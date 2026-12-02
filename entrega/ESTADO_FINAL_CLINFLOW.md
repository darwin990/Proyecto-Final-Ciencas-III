# Estado final — ClinFlow

## Resumen ejecutivo

ClinFlow es un DSL en **JetBrains MPS 2026.2** (`mps/ClinFlow`, lenguaje `ClinFlow`, **15 conceptos**)
para protocolos asistenciales modelados como **autómata finito con guardas sobre contexto
finito**, más un **razonador Java formal** verificado. **Rebuild headless** `scripts/mps-rebuild.ps1`
→ **BUILD SUCCESSFUL**; `mvn -q -B -f runtime/pom.xml test` → **`Tests run: 14, Failures: 0`**.
**Honestidad:** Constraints/Typesystem MPS vacíos, Sandbox MPS vacío, `MpsAdapter`, Generator
MPS, `jetbrains.mps.lang.test`, integración MPS↔Java **pendientes**. Ver `docs/ENTREGA_AUDITORIA.md`.

## Cumplimiento por hito

| Hito | Entregable | Estado |
|---|---|---|
| **Hito 1** | `entrega/Hito1_Propuesta_ClinFlow.{md,pdf}` (≤4 páginas reales; **2**) | HECHO + verificado PDF |
| **Hito 2** | `entrega/Hito2_Informe_Prototipo`, `entrega/Hito2_Casos_Prueba`, `entrega/Hito2_Estado_Componentes` | HECHO; **Constraints/Typesystem/Sandbox MPS NO** |
| **Hito 3** | `entrega/Hito3_Informe_Razonador`, `entrega/Hito3_Guion_Video`, `entrega/Hito3_Demostracion` | HECHO; **MPS-tests/integración NO** |
| Sustentación | `entrega/ClinFlow_Sustentacion.{pptx,pdf}` | HECHO (sin capturas MPS; diagramas propios) |
| Auditoría | `docs/ENTREGA_AUDITORIA.md` | HECHO |

## Componentes implementados

- MPS Structure 15; Editor `Estado` verificado + `Transicion`/`Protocolo` parcial; rebuild headless; `evento→Evento`. 
- Runtime `Analizador` BFS `S×C`,`CF-*`,`Evaluador` tri-valorado,`WellFormedness`,`DeterminismAnalyzer`,`Generador`,`ClinFlow`,`AdaptadorProtocolo`,`FakeAdapter`. **14 tests.** 

## Componentes parciales

MPS Editor, Generator MPS; runtime `MpsAdapter`. 

## Componentes pendientes

MPS `Constraints` (`ConceptConstraints`,`NodeProperty`,`NodeReferent`), `Typesystem`, `Behavior`, `jetbrains.mps.lang.test`, `ClinFlowDemo`, `MpsAdapter`+integración, Generator MPS→JSON, tabla `editor.table`, `EstadoFinal`... no `resultado`. 

## Resultados de pruebas

`BUILD SUCCESSFUL`; `Tests run: 14, Failures: 0`. `.mps` XML válido sin pendentes/duplicados. `git check-ignore`. **No** `jetbrains.mps.lang.test`. No se afirma lo no ejecutado. 

## Limitaciones

Finitud `C`; explosión `|C|=Π|Dᵢ|`,`CF-010`; sin `ℕᵏ`,concurrencia,tiempo,cuantificadores; solidez/completitud **relativa al modelo**; `DESCONOCIDO` no es `FALSO`; `Tipo.valores` debe incluir umbrales; Constraints/Typesystem MPS vacíos; sandbox MPS vacío; no integración; no capturas MPS. 

## Instrucciones de ejecución

```powershell
powershell -File scripts\mps-rebuild.ps1
```
```bash
mvn -q -B -f runtime/pom.xml test
```
Abrir `mps/ClinFlow`. `docs/GUIA_PRUEBAS_MPS.md`,`docs/MPS_REAL_STATUS.md`. 

## Campos a completar manualmente

`[COMPLETAR POR EL EQUIPO]`,`[Integrante 1..4]`,`[NO VERIFICADO]`,`[PENDIENTE DE IMPLEMENTACIÓN]`. Nombres reales. 

## Lista de archivos de entrega

Ver `entrega/` + `docs/ENTREGA_AUDITORIA.md`. 
