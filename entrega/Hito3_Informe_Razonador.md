# Hito 3 — Razonador, generador y pruebas

Verificado `mvn -q -B -f runtime/pom.xml test` → **`Tests run: 14, Failures: 0, Errors: 0`**.
No se afirma `jetbrains.mps.lang.test`, `MpsAdapter`, integración MPS↔Java, `Ctrl+F9` GUI.

## Arquitectura (real)

```
SNode/Modelo MPS ──(MpsAdapter [PENDIENTE, no compilado])──► AdaptadorProtocolo<S>
                                                              │
                                                              ▼
                              Modelo plano (records, C finito) ──► Analizador (BFS S×C)
                                                              │      + Evaluador (tri-valorado)
                                                              │      + WellFormedness
                                                              │      + DeterminismAnalyzer
                                                              ▼
                              Analizador.Resultado ──► Generador (JSON / PlantUML / informe)
                                                    │
                                                    ▼   fachada ClinFlow.analizar / json / plantUml / informe
```
**Paquete** `clinflow.runtime`. Runtime Java **no acoplado a MPS**; `AdaptadorProtocolo` + `FakeAdapter`; `FakeAdapter` test. **Generator MPS distinto.**

**Componentes:** `Modelo`, `AdaptadorProtocolo`, `ClinFlow`, `Analizador`, `Evaluador`,
`WellFormedness`, `DeterminismAnalyzer`, `Generador`. 
- `ProtocolModel≡Modelo.ProtocoloM`, `State≡EstadoM`, `Transition≡TransicionM`, `Condition≡ExprM/CmpM`, `Variable≡VariableM`, `Invariant≡InvarianteM`, `ReachabilityAnalyzer+DeadlockAnalyzer+DeterminismAnalyzer+InvariantAnalyzer≡Analizador(+DeterminismAnalyzer)`, `AnalysisResult≡Analizador.Resultado`, `ReportGenerator≡Generador`. (Adapta nombres; no duplica.)
- `MpsAdapter` (doc `docs/hito3_razonador.md` §4) **no compilado** sin `MPS.OpenAPI`. Real `evento→Evento`,`Efecto.valor:Literal`,`ContextoClinico.tipo[1]`,`Invariante` no `descripcion`,`EstadoFinal` no `resultado`.

## Modelo + semántica (real)

`P=(S,s₀,F,Ev,T,C,γ,δ,Φ)`, `C=D₁×…×Dₙ` finito (`VariableM.dominio`,`Tipo.valores`), `γ`,`δ`,`φ`,`S×C`,`|Q|=|S|·|C|`. Paso `(s,c)--e-->(s',δ(t)(c))`. `Analizador` **BFS `S×C` para todo `c₀∈C`**; `Reach`. 

**Evaluador tri-valorado** `VERDADERO/FALSO/DESCONOCIDO`; `DESCONOCIDO` no habilita, no prueba exclusión, no viola invariante; **no inventa certeza**. `verdadero(null)=true`. Tipos numérico/booleano/texto. 

## Algoritmo BFS (pseudocódigo real)

```text
ejecutar(P):
  problemas = WellFormedness.check(P)
  si hasStructuralErrors: return Resultado(problemas)   # NO analizar grafo
  indexar T por origen; estados
  for c0 in productoCartesiano(C): recorrer(c0)         # |C|=Π|Dᵢ|
  inalcanzables = S \ alcanzados                         # CF-004
  return Resultado(...)

recorrer(q0=(s0,c0)):
  cola=[q0]; vistos={q0}
  while cola not empty:
    if ++config > MAX_CONFIGURACIONES(200k): truncado; CF-010; return  # CF-010
    q=poll; k=q.clave
    habilitadas = {t: origen==q.s AND Evaluador.verdadero(γ(t),q.c)}    # ==VERDADERO
    if habilitadas==[] AND s NOT IN F: CF-001 deadlock                 # no confunde EstadoFinal
    porEvento = agrupar habilitadas por evento; if n>1: CF-002          # (+DeterminismAnalyzer)
    for φ in Φ with alcance q.s: if NOT verdadero(φ,q.c): CF-003 + testigo BFS mínimo
    for t in habilitadas:
      sig=(destino(t), δ(t)(q.c)); if sig not in vistos: padre; push    # δ asignación
```
**DeterminismAnalyzer** independiente: por `(origen,evento)`, pares `t₁≠t₂`, enumera `C`, `compatible→CONFLICTO/EXCLUSIVAS/DESCONOCIDO`. 

**WellFormedness** (antes del grafo; omite grafo si error estructural; no *deadlock* inventado): `CF-000` sin inicial,`CF-020` ref inexistente,`CF-021` sin origen,`CF-022` sin destino,`CF-023` var inexistente,`CF-024` >1 inicial,`CF-025` invariante sin expr,`CF-026` sin evento,`CF-027` nombre duplicado. 

## Códigos diagnóstico REALES (verificado `grep`)

`CF-000`,`CF-001`,`CF-002`,`CF-003`,`CF-004`,`CF-010`,`CF-020`,`CF-021`,`CF-022`,`CF-023`,`CF-024`,`CF-025`,`CF-026`,`CF-027`. 
- `CF-000` sin inicial; `CF-001` *deadlock*; `CF-002` no determinismo; `CF-003` invariante + testigo; `CF-004` inalcanzable; `CF-010` truncado (`MAX_CONFIGURACIONES=200000`); `CF-02x` = `CF-020..CF-027`. 

## Complejidad (real)

BFS `O(|C|·(|S|+|T|))`,`O(|S|·|C|)`,`|C|=Π|Dᵢ|`,`O(|Q|)` testigo,`CF-010`. Determinism `O(|C|·(|T|+Σdeg²))`. Invariantes `O(|Q|·|Φ|)`. Simulación `O(k·max_deg)`. `C=ℕᵏ`→indecidible (Minsky); finitud. **Explosión de estados.** `docs/hito1_propuesta.md` §5.

## Pruebas automatizadas (14, JUnit 5, ejecutadas)

`mvn -q -B -f runtime/pom.xml test` → `Tests run: 14, Failures: 0`. **No** `jetbrains.mps.lang.test`. 

| Test | Qué comprueba | Entrada | Espera | Obtiene |
|---|---|---|---|---|
| `protocoloValido` | `ok`,`contextos==4`,inalcanzables∅,0 diag | `Fixtures.valido` | ok | ok |
| `estadoInalcanzable` | `CF-004`+`[Rehabilitacion]` | `Fixtures.estadoInalcanzable` | CF-004 | CF-004 |
| `deadlock` | `CF-001`,`!ok` | `Fixtures.deadlock` | CF-001 | CF-001 |
| `invariante` | `CF-003`+testigo `[Ingreso,--evaluar→Triaje,--administrar→Tratamiento]` | `Fixtures.invarianteViolado` | CF-003 | CF-003 |
| `conflicto` | `CF-002` | `Fixtures.conflicto` | CF-002 | CF-002 |
| `efectos` | `alergia:=NINGUNA`→`ok` | `Fixtures.conEfectos` | ok | ok |
| `generadores` | PlantUML+JSON+informe | `Fixtures.valido` | bien formados | ok |
| `contratoDelAdaptador` | `AdaptadorProtocolo`==modelo directo | `FakeAdapter V1` | ok | ok |
| `coberturaDeCodigos` | I1→CF-004,I2→CF-001,I3→CF-003,I4→CF-002 | `FakeAdapter` | CF | CF |
| `fachadaInforme` | `ClinFlow.informe` `CON ERRORES`+testigo | `FakeAdapter I3` | testigo | testigo |
| `cf020Dangling` | `CF-020`,no `CF-001` | ref inexistente | CF-020 | CF-020 |
| `cf000ycf024` | `CF-000`,`CF-024` | sin inicial/2 iniciales | CF | CF |
| `cf023` | `CF-023`,no `CF-003` | `VarRef` no declarada | CF-023 | CF-023 |
| `determinismAnalyzer` | `CONFLICTO` I4;∅ I3 | `DeterminismAnalyzer` | compat | compat |

**Pruebas MPS nativas:** `docs/mps_tests_skeleton.md`; **no verificado**; no se inventa. `docs/ENTREGA_AUDITORIA.md`.

## Generador (real) vs Generator MPS

**Runtime `Generador`:** `json` (nombre,estados,eventos,transiciones,inicial/final,alcanzables,inalcanzables,deadlocks,no determinismo,invariantes,resultado,diagnósticos), `plantUml`, `informe`. **Generator MPS incompleto** (`ClinFlow.generator`,1 nodo); no integrado; no confundir. 

## Comandos

```powershell
powershell -File scripts/mps-rebuild.ps1
```
```bash
mvn -q -B -f runtime/pom.xml test
```
`ClinFlow.analizar/json/plantUml/informe`. No se afirma otros comandos. Ver `entrega/Hito3_Demostracion.md`, `docs/GUIA_PRUEBAS_MPS.md`.
