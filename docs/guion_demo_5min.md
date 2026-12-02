# Guion de demostración — 5 minutos

> **Veracidad.** Separa **[VERIFICADO]** (ejecutado en este entorno) de **[REQUIERE MPS]**
> (necesita `mps64.exe` con display y `Ctrl+F9`; no se puede afirmar sin correrlo). No se
> improvisa. Fallback de seguridad al final.

## Preparación (antes de empezar)

- `mvn -q -B -f runtime/pom.xml test` ya ejecutado → **14 verde**.
- MPS 2026.2 con `mps/ClinFlow` abierto (si se usa track B).
- `docs/sandbox/expected_outputs.md`, `docs/MPS_REAL_STATUS.md`, `docs/hito3_razonador.md` en otra pestaña.

---

## Track A — VERIFICADO sin MPS (si no hay display)

| Tiempo | Acción | En pantalla |
|---|---|---|
| 0:00–0:30 | **Problema en una línea.** "Protocolo asistencial = autómata finito con guardas sobre contexto finito; el razonador demuestra alcanzabilidad, deadlocks, no determinismo e invariantes." | diapositiva / `README.md` |
| 0:30–1:30 | **Modelo formal.** `P=(S,s₀,F,Ev,T,C,γ,δ,Φ)`, `|Q|=|S|·|C|`, `O(|C|·(|S|+|T|))`. | `docs/hito1_propuesta.md` §5 |
| 1:30–2:30 | **15 conceptos reales.** MPS `ClinFlow`, `ClinFlow.structure`, `Estado→EstadoInicial/EstadoFinal`, `Expr`, `evento→Evento`. | `docs/MPS_REAL_STATUS.md` §3 |
| 2:30–3:30 | **Casos.** `V1` válido + `I1` inalcanzable + `I4` no determinismo; tabla `expected_outputs`. | `docs/sandbox/` |
| 3:30–4:30 | **Razonador VERIFICADO.** `cd runtime && mvn test` → `Tests run: 14, Failures: 0`. `CF-001..CF-004`, `CF-02x`, tri-valorado, `DeterminismAnalyzer`, testigo `Ingreso→Triaje→Tratamiento`. | terminal + `docs/hito3_razonador.md` |
| 4:30–5:00 | **Limitaciones honestas.** Constraints/Typesystem MPS vacíos; `MpsAdapter` pendiente; sandbox vacío; sin correr `Ctrl+F9`. | `docs/MPS_REAL_STATUS.md` §7 |

**Frase de cierre:** "El núcleo es una librería Java verificada; la parte MPS-nativa está
estructurada y verificada a nivel de serialización, con Constraints/Typesystem añadidos
explícitos. No se inventa API."

---

## Track B — con JetBrains MPS 2026.2  **[REQUIERE MPS; no verificado en este sandbox]**

| Tiempo | Acción | Esperado | Marca |
|---|---|---|---|
| 0:00 | `File → Open Project → mps/ClinFlow` | 3 módulos; `ClinFlow.mpl` | [REQUIERE MPS] |
| 0:30 | `Ctrl+F9` | sin errores; `evento→Evento` resuelto tras fix | [REQUIERE MPS] |
| 1:00 | `ClinFlow.structure`: 15 conceptos | `Protocolo` rootable, `Estado` abstract, `Expr` iface | [REQUIERE MPS] |
| 1:45 | `ClinFlow.editor`: `Transicion` | `name -- origen evento destino`; `guarda`/`efectos` pendiente | [REQUIERE MPS] |
| 2:15 | `ClinFlow.constraints` + `typesystem` | **vacíos**; añadir §MPS_REAL_STATUS §5 | [REQUIERE MPS] |
| 3:00 | Sandbox `clinflow.sandbox` | esqueleto vacío; crear `V1`; `Ctrl+F9` | [REQUIERE MPS] |
| 3:45 | `ClinFlow.analizar(MpsAdapter::aModelo, node)` | `MpsAdapter` pendiente; **fallback Track A** | [REQUIERE MPS] |
| 4:15 | Generador → JSON | artefacto en `source_gen/` (ignorado) | [REQUIERE MPS] |
| 4:45 | `mvn test` | 14 verde | [VERIFICADO] |

---

## Fallback (si MPS no abre o `Ctrl+F9` falla)

No se miente. Cambiar a **Track A**: `mvn test` + `docs/` + `docs/sandbox/`. Decir explícitamente
"MPS-nativo pendiente; núcleo verificado". El razonador no depende de MPS por diseño
(`AdaptadorProtocolo`).
