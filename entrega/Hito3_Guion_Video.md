# Hito 3 — Guion del video de sustentación (12–15 min, objetivo 13:30)

**Participantes (3; roles editables, no nombres inventados).** No se afirma `Ctrl+F9` GUI ni
Constraints/Typesystem MPS; se muestra **lo verificado**. Comandos reales; no se inventa otro.

**Preparación.** `mps/ClinFlow` (MPS 2026.2); `scripts/mps-rebuild.ps1`; `runtime/`; no ejecutar nada sin preparar; `docs/ENTREGA_AUDITORIA.md`; `docs/sandbox/V1.md`,`docs/sandbox/I3.md`; `docs/MPS_REAL_STATUS.md`. Fallback §.

| Tiempo | Contenido | Qué decir / en pantalla | Comandos/archivos | Esperado | Fallback |
|---|---|---|---|---|---|
| **00:00–01:30** | **Introducción y problema** (Integrante 1) | `[texto]` "Protocolos asistenciales; transiciones inválidas, referencias inconsistentes, estados inaccesibles, *deadlocks*, no determinismo, invariantes; herramientas genéricas no razonan sobre todos los caminos." | `docs/hito1_propuesta.md`; `docs/ENTREGA_AUDITORIA.md` | — | diapositiva `entrega/ClinFlow_Sustentacion` |
| **01:30–03:30** | **Justificación del DSL** (Integrante 1→2) | `[texto]` "DSL ClinFlow; sintaxis del dominio más comprensible + verificable; autómata finito con guardas sobre contexto finito." **Honesto:** Constraints/Typesystem MPS vacíos; verificado runtime + `BUILD SUCCESSFUL`. | `README.md`; `docs/MPS_REAL_STATUS.md` | — | no reclamar MPS-nativo |
| **03:30–05:30** | **Estructura del lenguaje** (Integrante 2) | `[texto]` "15 conceptos; `Protocolo`,`Estado`,`EstadoInicial/Final`,`Transicion`,`Evento`,`ContextoClinico`,`Variable`,`Tipo`,`Expr`,`Literal`,`VarRef`,`Comparacion`,`Efecto`,`Invariante`." Real `evento→Evento`,`EstadoFinal` no `resultado`,`Efecto.valor:Literal`,`guarda[0..1]`. | `mps/ClinFlow/.../ClinFlow.structure.mps`; `ClinFlow.editor.mps`; editor `Estado` | no errores `<ref>` | `docs/ENTREGA_AUDITORIA.md` |
| **05:30–07:30** | **Arquitectura** (Integrante 3) | `[texto]` "MPS DSL + runtime Java; `AdaptadorProtocolo`; `Analizador` BFS `S×C`; `Evaluador` tri-valorado; `WellFormedness`; `DeterminismAnalyzer`; `Generador`. `MpsAdapter` pendiente; Generator MPS distinto." | `docs/hito3_razonador.md`; `runtime/` | diagrama | `entrega/Hito3_Informe_Razonador.md` |
| **07:30–10:30** | **Demostración del razonador** (Integrante 3 + rol) | `[texto]` "Rebuild; caso válido; caso inválido detectado por runtime; JSON/PlantUML." **No** reclamar MPS rejection. | `scripts/mps-rebuild.ps1`,`mvn -q -B -f runtime/pom.xml test`,`docs/sandbox/V1.md`,`docs/sandbox/I3.md`,`Generador` | `BUILD SUCCESSFUL`;`CF-003`+testigo;`ok`;`mvn 14` | `entrega/Hito3_Demostracion.md`; si falla **no** improvisar: `mvn test` + `docs` |
| **10:30–12:00** | **Pruebas y resultados** (Integrante 3) | `[texto]` "14 JUnit; CF-000,001,002,003,004,010,020-027; tri-valorado; `WellFormedness`. No `jetbrains.mps.lang.test`. No integración MPS-Java." | `mvn -q -B -f runtime/pom.xml test`,`AnalizadorTest`,`docs/ENTREGA_AUDITORIA.md` | `Tests run: 14, Failures: 0` | `docs/ENTREGA_AUDITORIA.md` |
| **12:00–13:30** | **Conclusiones y trabajo futuro** (Integrante 4 / todos) | `[texto]` conclusiones reales. **Futuro:** Constraints/Typesystem MPS; `MpsAdapter`; Sandbox `ClinFlowDemo`; `jetbrains.mps.lang.test`; Generator MPS; `C=ℕᵏ`/LTL/concurrencia/temporal; explosión `|C|`. | `entrega/ESTADO_FINAL_CLINFLOW.md`,`docs/next_steps_ide.md` | — | diapositiva final |

## Participación

**Integrante 1** problema/justificación/investigación; **Integrante 2** DSL/Structure/editor; **Integrante 3** razonador/algoritmos/pruebas; **Integrante 4** demostración/conclusiones/futuro. **3 integrantes:** distribuir demo. No inventar nombres/voces/participaciones. 

## Fallback si la demo falla

No improvisar. (1) `git checkout`? no `reset --hard`; modelo roto→usar `docs/sandbox`. (2) `powershell -File scripts\mps-rebuild.ps1`; si `Ctrl+F9` GUI falla, `scripts/mps-rebuild.ps1`. (3) `mvn -q -B -f runtime/pom.xml test` `14`. (4) `docs/ENTREGA_AUDITORIA.md`,`entrega/`. No afirmar lo no verificado. Tiempo `13:30`. `docs/guion_video.md` alternativo 4-tramos.
