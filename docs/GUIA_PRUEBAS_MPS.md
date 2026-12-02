# Guía de pruebas manuales en JetBrains MPS 2026.2

> **Objetivo.** Que una persona que no conoce MPS pueda abrir, reconstruir, probar y provocar
> errores en `ClinFlow`. **No se inventa sintaxis.**
>
> **Honestidad.** En este entorno (sin display) se verificó **XML bien formado + referencias
> `<ref node>` sin pendientes + `<node id>` sin duplicados + no ignorado por Git**. **No** se
> ejecutó `Ctrl+F9`; **no** se afirma que MPS compile. Las rutas/menús pueden variar ligeramente
> por versión; los nombres de concepto/celda son reales de MPS 2026.2. **[verificar con
> autocompletado]** donde se indique. La instalación trae `jetbrains.mps.lang.*` como JARs.
>
> **Lo ya verificado y aplicado:** `Transicion.evento → Evento`. **No** se hicieron ediciones
> a mano en `constraints.mps`/`typesystem.mps`/`editor.mps` porque no pueden verificarse sin
> round-trip en MPS; los pasos exactos están abajo. (Fallback aceptado por la tarea.)

## 0. Copia de seguridad

```bash
cp -r mps/ClinFlow /tmp/ClinFlow.bak     # o copiar la carpeta en el explorador
```
Ya existe `Clinflow.zip` y un backup del agente; no los borres.

---

## 1. Abrir `mps/ClinFlow` (MPS 2026.2)

1. Abrir MPS 2026.2 (`C:\Program Files\JetBrains\MPS 2026.2\bin\mps64.exe`).
2. `File → Open Project…`.
3. Seleccionar la carpeta `mps/ClinFlow`. (**No** `New Project`.)
4. Esperar a que MPS termine de cargar módulos (ver log en *Messages*). No interrumpir.
5. En *Project View / Logical View*, verás 3 módulos:
   `ClinFlow` (Language), `clinflow.sandbox`, `clinflow.tests`.
6. Confirma `ClinFlow.structure`, `ClinFlow.editor`, `ClinFlow.constraints`,
   `ClinFlow.typesystem`, `ClinFlow.behavior`, `ClinFlow.generator`.

## 2. Reconstruir

1. `Build → Rebuild Project` (o `Ctrl+F9`).
2. En *Messages*, identificar errores. Causas típicas:
   - `unknown concept` / `unresolved reference`: falta `Ctrl+F9` tras el fix `evento→Evento`, o
     una referencia pendiente; rehacer `Rebuild`.
   - `ClinFlow.constraints` / `typesystem` vacíos no es error; son pendientes (§4–§5).
3. `git status`: `classes_gen/`, `source_gen/`, `test_gen/`, `**/.mps/workspace.xml` ignorados;
   `*.mps`, `*.msd`, `*.mpl`, `.mps/modules.xml`, `.mps/migration.xml` versionados.

---

## 3. Completar el **Editor** (PRIORIDAD 1)

El editor actual (`ClinFlow.editor`, `ConceptEditorDeclaration`) para `Transicion` muestra
`name -- origen evento destino`, pero **no** `guarda`/`efectos`. `Protocolo.transiciones` usa
`CellModel_RefNodeList`. Hacer **en el IDE** (no a mano en XML):

### 3.1 Protocolo (3.1)
1. `ClinFlow.editor` → `ConceptEditorDeclaration` for `Protocolo`. Si no existe, `New`.
2. `CellModel_Collection` (vertical). Celdas: `CellModel_Constant "protocolo"`,
   `CellModel_Property name`, `CellModel_Constant "v"`, propiedad `version`.
3. Sub-colección `CellModel_Constant "contexto"` + `CellModel_RefNode contexto` +
   `CellModel_Constant "estados"` + `CellModel_RefNodeList estados` +
   `CellModel_Constant "eventos"` + `CellModel_RefNodeList eventos` +
   `CellModel_Constant "transiciones"` + `CellModel_RefNodeList transiciones` +
   `CellModel_Constant "invariantes"` + `CellModel_RefNodeList invariantes`.
4. `Ctrl+Space` en cada `[…]`; MPS sugiere `CellModel_RefNode` (single) / `CellModel_RefNodeList`.
   **[verificar con autocompletado]** el nombre exacto.

### 3.2 Estado / EstadoInicial / EstadoFinal (3.2)
- `Estado`: `CellModel_Property name`.
- `EstadoInicial` (`extends Estado`): + `CellModel_Constant "«inicial»"`. Distinguir visualmente.
- `EstadoFinal` (`extends Estado`): + `CellModel_Constant "«final»"`. (`name`; `resultado` NO existe en `EstadoFinal` real � solo `name`. `resultado` no
  existe en `EstadoFinal` real; solo `name`.)
- Registrar `ConceptEditorDeclaration` para `EstadoInicial`/`EstadoFinal`.

### 3.3 Transición (3.3)
`CellModel_Collection`:
`CellModel_Property name`, `CellModel_Constant "--"`, `CellModel_RefNode origen` (o `RefCell`
si se prefiere, referencia→`Estado`), `CellModel_RefNode evento` (→`Evento`, **no** `Estado`),
`CellModel_Constant "["`, `CellModel_RefNode guarda` (→`Expr`, `guarda[0..1]`), `CellModel_Constant "]"`,
`CellModel_Constant "/"`, `CellModel_RefNodeList efectos`, `CellModel_Constant "-->"`,
`CellModel_RefNode destino` (→`Estado`).
Objetivo visual: `EstadoOrigen -- Evento [Guarda] / Efectos --> EstadoDestino`.
**Guarda y efectos editables sin navegar por referencias internas.**

### 3.4 Expresiones (3.4)
- `Literal`: `CellModel_Property valor`.
- `VarRef`: `CellModel_RefNode variable` (→`Variable`). 
- `Comparacion`: `CellModel_RefNode izquierda`, `CellModel_Constant operador`/`CellModel_Property
  operador`, `CellModel_RefNode derecha`. `operador` es `string` real (`<,<=,=,!=,>,>=`).
- `Expr` es `interface concept`; los editores van en los conceptos concretos.
Objetivo `edad >= 18`.

### 3.5 Efecto (3.5)
**Estructura real:** `Efecto` no tiene propiedad `valor`; tiene **`valor[1] : Literal`** (hijo)
+ referencia `variable[1] : Variable`. Editor: `CellModel_RefNode variable`, `CellModel_Constant
":="`, `CellModel_RefNode valor` (→`Literal`). (`Efecto.valor` es `Literal`, no string.)

### 3.6 Criterios (3.6)
Campos visibles; referencias por mecanismos MPS; listas `+`/`-`; no editores vacíos; no solo
referencias; estilos `IndentLayout*`. No añadir conceptos si `Efecto`/`Literal` bastan.

---

## 4. Implementar **Constraints** (PRIORIDAD 2)

`ClinFlow.constraints` está vacío. Usar `jetbrains.mps.lang.constraints` **real**. **No se
escribe XML a mano.** Crear `ConceptConstraints` root por concepto; `ReferentConstraint`, `PropertyConstraint`,
`NodeConstraint` según autocompletado; `SearchScope` (`ancestors<C>`, `descendants<C>`,
`parent`, `model`, `+`,`-`) **[verificar con autocompletado]**. Confirmar conceptos desde
`jetbrains.mps.lang.constraints.jar` en `...\languages\languageDesign\`.

### Separación Constraints vs Typesystem
- **Constraints:** estructura/ámbito/referencias/unicidad (CF-C05..CF-C09,CF-C11,CF-C13,CF-C14).
- **Typesystem:** tipos/literales/operandos/booleano/asignación (CF-C10, CF-C12, §5). *CF-C10
  puede estar en Typesystem; documentar la separación.*

### Tabla de restricciones

| ID | Regla | Mensaje esperado | Cómo provocar |
|---|---|---|---|
| **CF-C01** | Nombre de `Protocolo` no vacío | `El protocolo debe tener nombre` | protocolo sin `name` |
| **CF-C02** | Nombre de `Estado` no vacío | `El estado debe tener nombre` | estado sin `name` |
| **CF-C03** | **Exactamente un `EstadoInicial`** | `...exactamente un estado inicial (hay N)` | 0 ó 2 `EstadoInicial` |
| **CF-C04** | `EstadoFinal` distinto de normal | `...` | usar `EstadoFinal` vs `Estado` |
| **CF-C05** | `Transicion.origen` existe en mismo `Protocolo` | `origen no válido` | apuntar a estado inexistente/otro protocolo |
| **CF-C06** | `Transicion.destino` existe en mismo `Protocolo` | `destino no válido` | idem |
| **CF-C07** | `Transicion.evento` válido | `evento obligatorio` | `evento` vacío. (conserva `evento→Evento`) |
| **CF-C08** | `guarda[0..1]`; referencias válidas | `...` | guarda con `VarRef` a variable no declarada |
| **CF-C09** | `VarRef.variable` declarada en `ContextoClinico` | `variable no declarada` | `VarRef` a `Variable` no existente |
| **CF-C10** | Tipos compatibles | `tipo incompatible` | `edad < "x"`. (TS/Constraints, §5) |
| **CF-C11** | `Transicion.evento` ∈ `Protocolo.eventos` | `evento no pertenece...` | usar `Evento` de otro protocolo |
| **CF-C12** | `Efecto` modifica variable existente + tipo ok | `...` | `Efecto.variable` no declarada / `valor` no `Literal` |
| **CF-C13** | Nombres únicos (`Estado`,`Variable`,`Evento`) | `nombre duplicado` | dos `Estado` `X` |
| **CF-C14** | Referencias internas al protocolo | `referencia entre protocolos` | `origen`/`variable` de otro `Protocolo` |
| **CF-C15** | `Invariante` usa variables + `expr[1]` | `invariante incorrecta` | `Invariante` sin `expr` / var no declarada |

**Además, el razonador Java verificado** independientemente rechaza: `CF-000`,`CF-020`,`CF-021`,
`CF-022`,`CF-023`,`CF-024`,`CF-025`,`CF-026`,`CF-027`. No sustituye Constraints nativas.

### Scoping (referencias internas) — añadir como `ScopingRule` **[verificar con autocompletado]**
```
Transicion.origen  → ancestors<Protocolo>.descendants<Estado>
Transicion.destino → ancestors<Protocolo>.descendants<Estado>
Transicion.evento  → ancestors<Protocolo>.descendants<Evento>     (no Estado)
VarRef.variable    → ancestors<ContextoClinico>.descendants<Variable>
Efecto.variable    → ancestors<ContextoClinico>.descendants<Variable>
Variable.tipo      → ancestors<ContextoClinico>.descendants<Tipo>
Invariante.estado  → ancestors<Protocolo>.descendants<Estado>
```
CF-C14 (`ancestors<Protocolo>`) + ámbito impiden cruzar protocolos.

---

## 5. **Typesystem** (vacío `ClinFlow.typesystem`)

Usar `jetbrains.mps.lang.typesystem` real. `CheckingRule`, `InferenceRule`, `SubtypingRule`.
Operadores `:==`,`:!=`,`:<:`,`error "…" -> node;`, `typeof(...)`. **[verificar con
autocompletado]**; nada inventado. (No se escribió XML a mano.)

**Inferencia:** `Literal` booleano/numérico/texto; `VarRef`→`Variable.tipo`; `Comparacion`→
BOOLEANO. **Comprobación:** operandos compatibles; **`guarda` booleana**; asignación `Efecto`
a variable con `Literal` compatible; invariante booleana. **Subtipado** `Tipo.super`.

Si una regla no puede implementarse con las capacidades reales, documentar la limitación; no
simular. (El runtime ya aplica boa-formacao + tri-valorado independientemente.)

---

## 6. Sandbox: `ClinFlowDemo` (PRIORIDAD 2 + §Caso A/B/C/D)

`clinflow.sandbox` existe; modelo vacío. **No se inyecta `.mps` a mano.** Crear en MPS:

1. `clinflow.sandbox` → `models` → `New → Model`. Nombre `ClinFlowDemo`.
2. `Model Properties → Used Languages` → `ClinFlow`. `Add`.
3. Nueva raíz `Protocolo`. `name=ClinFlowDemo`.
4. `contexto` `ContextoClinico` + `tipo[1]` `Tipo` (`name=ENTERO`, `valores="0,17,18,65"`; otro
   `Tipo BOOLEANO valores="false,true"`) + `variables`:
   `edad:ENTERO`, `alergia:BOOLEANO` (≥2; aquí 2), p. ej. `registrado:BOOLEANO`.
5. `eventos`: `evaluar`,`administrar`,`derivar`,`mejorar`,... (`Evento`).
6. `estados`: `EstadoInicial Ingreso`; `Estado Triaje`; `Estado Tratamiento`;
   `EstadoFinal Alta`. (≥3; inicial + 2 + final.)
7. `transiciones`: `t1 Ingreso--evaluar->Triaje`; `t2 Triaje--administrar->Tratamiento`
   `guarda [edad >= 18]` `efectos registrado:=Literal true`; `t3 Triaje--derivar->...`;
   `t4 Tratamiento--mejorar->Alta`. `origen/destino`→`Estado`, `evento`→`Evento`.
8. `invariantes`: `Invariante` `expr` booleana sobre variables (`estado[0..1]`).
9. `Ctrl+F9`. Sin referencias pendientes (tras `evento→Evento`).

**Caso A** válido (sin `CF-*`). **Caso B:** añadir `Estado Rehabilitacion` sin entrada →
`CF-004`/inalcanzable. **Caso C:** estado no final sin salida → `CF-001`. **Caso D:** dos
`Transicion` mismo `origen`+`evento` con `guarda` solapadas → `CF-002`/no determinismo. La
versión ejecutable para el runtime está en `docs/sandbox/` + `Fixtures.java`. Si no puedes
generar `.mps`, usar los pasos manuales.

---

## 7. Crear un protocolo nuevo desde el IDE

1. `ClinFlowDemo` (o nuevo `Protocolo`). `name`. `Ctrl+F9`.
2. `contexto` + `Tipo` + `Variable`s. `Ctrl+F9`.
3. `EstadoInicial`, `Estado`s, `EstadoFinal`. `name`. `Ctrl+F9`.
4. `Evento`s. `Ctrl+F9`.
5. `Transicion`s; `origen/destino`→`Estado`, `evento`→`Evento`; `guarda[0..1]`; `efectos`; refs
   de `VarRef`/`Efecto`→`Variable`. `Ctrl+F9`.
6. `Invariante`. `Ctrl+F9`.

## 8. Provocar errores (verificar Constraints/Typesystem)

Sin `name`; 2 `EstadoInicial`; 0 `EstadoInicial`; `origen`/`destino` inexistente; `evento`
vacío/no perteneciente; `VarRef` a `Variable` no declarada; `guarda` no booleana (`[edad]`);
`edad < "x"`; `Efecto` a variable no existente / `valor` no `Literal`; nombres duplicados;
referencia entre protocolos; `Invariante` sin `expr`. Esperar el mensaje de la tabla §4.

## 9. Razonador (verificado, no MPS)

```bash
cd runtime && mvn -q -B test    # 14 verde
```
`ClinFlow.analizar(MpsAdapter::aModelo, node)`; `MpsAdapter` **pendiente** de compilar contra
`ClinFlow.structure.*`; `Efecto.valor:Literal`; `ContextoClinico.tipo[1]`; `evento→Evento`;
`Invariante` sin `descripcion`. `docs/MPS_REAL_STATUS.md`.

## 10. Qué tengo que abrir/probar (resumen para el usuario)

Abrir `mps/ClinFlow` (MPS 2026.2) → `Ctrl+F9`. Abrir `ClinFlow.structure` (15 conceptos;
`evento→Evento`), `ClinFlow.editor`, completar §3. `ClinFlow.constraints` vacío → §4.
`ClinFlow.typesystem` vacío → §5. `ClinFlowDemo` → §6. `mvn test`. **No se afirma `Ctrl+F9`
ni compilación MPS sin ejecutarlo.**
