# Hito 2 — Casos de prueba (3 válidos + 3 inválidos)

Realidad verificada. **No se inventa `.mps` de Sandbox.** `clinflow.sandbox` MPS está **vacío**;
estos casos **no** son modelos `.mps`. Son **especificaciones coherentes con ClinFlow** y se
distinguen las versiones ejecutables:

- **Ejecutable runtime (Java):** `runtime/.../Fixtures.java` + `AnalizadorTest`. **no es MPS**.
- **Especificación sandbox:** `docs/sandbox/V1.md`, `docs/sandbox/I1..I4.md`, `expected_outputs`.
- **Rechazado por MPS `Constraints`:** **NO** (Constraints vacías). **Rechazado por Typesystem:** **NO**.
- **Detectado por runtime Java verificado:** como abajo (`mvn test` 14/14).

## Resumen

| Caso | Tipo | Mecanismo real | Resultado esperado | Resultado realmente obtenido | Estado |
|---|---|---|---|---|---|
| V1 básico | válido | ninguno / BFS ok | sin `CF-*`, alcanzables | `ok=true`,0 diag (`protocoloValido`,`Fixtures.valido`; sandbox V1) | **VERIFICADO runtime**; MPS no verificado |
| V2 condicionado | válido | guarda `edad>=18`/`<18`, BFS `∀c₀∈C` | sin `CF-*`; rama por edad | `CF` ninguno; caso `docs/sandbox/V1`,`Fixtures.valido`; `|C|=4`,14 configs | **VERIFICADO runtime**; MPS no verificado |
| V3 efectos+invariante | válido | `Efecto`, invariante; efecto desactiva | `ok=true` | `Fixtures.conEfectos` test `efectos`; `|C|=2`,8 | **VERIFICADO runtime**; MPS no verificado |
| I1 sin estado inicial | inválido | `WellFormedness` | `CF-000`; no grafo | `CF-000`,test `cf000ycf024` | **VERIFICADO runtime**; MPS **no** rechaza |
| I2 ref a estado inexistente | inválido | `WellFormedness`, scoping nativo | `CF-020`; no *deadlock* inventado | `CF-020`,no `CF-001`,test `cf020Dangling`; sandbox `docs/sandbox/I1` es estado inalcanzable **no** dangling | **VERIFICADO runtime**; MPS no rechaza |
| I3 invariante/incompatible | inválido | `CF-003`+testigo; `CF-023` | `CF-003`+testigo | `CF-003`,`Ingreso→Triaje→Tratamiento`,test `invariante`; `Fixtures.invarianteViolado`; `docs/sandbox/I3`; `CF-023` `cf023`. **No** `CF-002`. | **VERIFICADO runtime**; MPS typesystem **no** |

**Distinción solicitada:** los 3 inválidos **no** se reclaman rechazados por MPS `Constraints`/
`Typesystem`; se detectan por **runtime Java verificado**. `CF-004` inalcanzable, `CF-001`
*deadlock*, `CF-002` no determinismo: ver `docs/sandbox/I1/I2/I4`,`docs/ENTREGA_AUDITORIA.md`.
`I3` no se reclama incompatibilidad de tipos MPS (typesystem vacío); se muestra `CF-003`.

## Detalle por caso

### V1 — Protocolo básico *(válido; real `Fixtures.valido`)*
`Sepsis`,`Ingreso(inicial)→evaluar→Triaje→administrar→Tratamiento→mejorar→Alta(final)`, `+Derivacion`,
`edad∈{0,17,18,65}`, `guarda edad>=18`/`edad<18`. **`ok=true`, 0, 4 contextos, 14.** También `docs/sandbox/V1.md`. *(MPS no verificado.)*

### V2 — Protocolo condicionado *(válido; `docs/sandbox/V1` + `Fixtures.valido`)*
Variables `edad:ENTERO`. `t2[edad>=18]`,`t3[edad<18]`. BFS todo `c₀`. Sin `CF-*`. *(MPS no verificado; no se inventa `.mps`.)*

### V3 — Efectos e invariantes *(válido; `Fixtures.conEfectos` E1)*
`alergia∈{PENICILINA,NINGUNA}`; `Efecto alergia:=Literal NINGUNA`; `Invariante` en `Tratamiento`
`alergia != "PENICILINA"`. **efecto hace `ok=true`**. `|C|=2`,8. *(MPS no verificado.)*

### I1 — Ausencia de estado inicial *(inválido; `CF-000`)*
`Protocolo` sin `EstadoInicial`. `WellFormedness` `CF-000`, **no grafo**. test. **No MPS.** (Real: `CF-024` >1 inicial; `CF-004` inalcanzable es otro caso `docs/sandbox/I1`.)

### I2 — Referencia a estado inexistente *(inválido; `CF-020`)*
`Transicion.origen/destino`→`Estado` no existente. `CF-020`,**no `CF-001` inventado**. test `cf020Dangling`. *Scoping nativo MPS ayudaría pero no se reclama; `CF-021/022` sin origen/destino; `CF-023` variable inexistente.* **No MPS.**

### I3 — Violación de invariante / incompatibilidad semántica *(inválido; `CF-003`)*
`Fixtures.invarianteViolado`,`docs/sandbox/I3`. `Invariante I1 en Tratamiento alergia != "PENICILINA"`,`t2` sin guarda. `CF-003`,testigo. **No reclama typesystem MPS.** *(Si "incompatibilidad semántica" sin `CF-003` → `CF-023`/pendiente Typesystem, marcado.)*

## Formatos

No se inventa sintaxis `.mps`. **Ejecutable:** `Fixtures`/`Modelo`; **especificación:** `docs/sandbox`. Sandbox MPS `ClinFlowDemo` **pendiente**; no se presenta fixture Java como `.mps`.
