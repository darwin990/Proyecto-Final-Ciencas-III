# Receta MPS paso a paso — ClinFlow

> **Alcance.** Todo lo que un wizard o un editor de celdas exige hacer a mano en el IDE.
> Lo que sí está en el repo y no hay que reescribir: el metamodelo exacto
> (`docs/hito2_mps.md` §1), el razonador Java (`runtime/`) y los modelos del sandbox
> (`docs/sandbox/`).
>
> **Versión.** La receta está escrita contra **MPS 2023.2.x (LTS)**. En 2024.x/2025.x los
> wizards cambian de sitio, no de concepto. Todo lo marcado con **[verificar con autocompletado]**
> debe confirmarse en el IDE: la API de MPS no es estable entre versiones y no se inventa aquí.
>
> **Convención de verificación.** Cada paso termina con algo observable: un mensaje, un color,
> un nodo generado o una acción que funciona. Si no se observa, el paso no está hecho.

---

## Paso 0 — Requisitos previos

1. JDK 17 o 21 instalado (el que requiera la versión de MPS elegida).
2. MPS descargado y arrancado una vez (crea `~/.MPS<versión>`).
3. El repo clonado; `runtime/` compila con `mvn -q test`.

**Verificación:** `mvn -q -B -f runtime/pom.xml test` termina con
`Tests run: 14, Failures: 0, Errors: 0`.

---

## Paso 1 — Crear el proyecto

1. `File → New → Project…`
2. Elegir la plantilla de **proyecto vacío** (en algunas versiones: *Empty Project*; en otras,
   la primera opción sin módulos).
3. **Location:** `<repo>/mps`. El nombre del proyecto será `ClinFlow` (el wizard lo deriva de la
   carpeta; si no, ponlo a mano).
4. **Project SDK / Java version:** el JDK del paso 0.
5. `Create`.

**Verificación:** en el árbol del proyecto aparece un nodo raíz `ClinFlow` y se ha creado
`mps/.mps/` (estado local del IDE, ignorado por Git).

**Si falla:** si el wizard insiste en crear dentro de una carpeta existente y no vacía, crea
`mps/ClinFlow/` como *Location* y deja el proyecto un nivel más abajo. Ajusta entonces las
rutas de esta receta.

**Comprobación Git inmediata:**

```bash
git status --short
```

No debe aparecer nada de `mps/`. Si aparece `mps/.mps/workspace.xml`, el `.gitignore` no está
aplicándose: revisa que estás en la raíz del repo.

---

## Paso 2 — Crear los tres módulos

En el árbol del proyecto, clic derecho sobre la raíz `ClinFlow`:

| # | Acción | Nombre | Tipo |
|---|---|---|---|
| 1 | `New → Language` | `clinflow` | Language (namespace `clinflow`) |
| 2 | `New → Solution` | `clinflow.sandbox` | Solution |
| 3 | `New → Solution` | `clinflow.tests` | Solution |

Deja las casillas opcionales del wizard por defecto (generador vacío, sin *facets* extra).
Después, abre `clinflow.tests` → `Model Properties → Used Languages` → añade
`jetbrains.mps.lang.test` **[verificar con autocompletado: el nombre exacto del lenguaje]**.

**Verificación:**

- `mps/ClinFlow/languages/clinflow/language.mps` existe y se abre sin errores.
- `mps/ClinFlow/solutions/clinflow.sandbox/clinflow.sandbox.msd` existe.
- En `clinflow.tests`, el checker no marca el lenguaje de test como desconocido.

**Si falla:** si `New → Language` no aparece, estás haciendo clic en un módulo y no en la raíz
del proyecto. La raíz es el nodo de nivel superior, no `languages/`.

---

## Paso 3 — Structure: los 15 conceptos

Abre `languages/clinflow/structure`. Añade una raíz `ConceptDeclaration` (menú contextual del
modelo → `New → Concept Declaration`, o escribe `concept` en el editor y acepta el completado).

**Orden de creación (respeta las dependencias):**

1. `Tipo`, `Variable`, `ContextoClinico`
2. `Evento`, `Efecto`
3. `Expr` (**interface concept**), `VarRef`, `Literal`, `Comparacion`
4. `Estado`, `EstadoInicial extends Estado`, `EstadoFinal extends Estado`
5. `Transicion`, `Invariante`
6. `Protocolo` (raíz)

**Miembros exactos:** copia de `docs/hito2_mps.md` §1. Resumen de lo que no puede faltar:

| Concepto | Clave |
|---|---|
| `Protocolo` | `instance can be root`; hijos `contexto[1]`, `estados[1..n]`, `eventos[1..n]`, `transiciones[1..n]`, `invariantes[0..n]` |
| `Estado` | `INamedConcept`; `EstadoInicial`/`EstadoFinal` lo extienden |
| `Transicion` | refs `origen[1]`, `destino[1]`, `evento[1]`; hijos `guarda[0..1]`, `efectos[0..n]` |
| `Expr` | **interface concept**; la implementan `VarRef`, `Literal`, `Comparacion` |
| `Invariante` | hijo `expr[1]`; ref `estado[0..1]` (alcance; vacío = global) |
| `Tipo` | propiedad `valores` (dominio finito, separado por comas) y ref `super[0..1]` |

**Detalles que se olvidan y rompen todo después:**

- `INamedConcept` exige que la propiedad se llame **`name`**, no `nombre` ni `id`.
- La cardinalidad se edita en el inspector del *link*, no escribiendo `[1..n]` a mano.
- El `alias` (nombre que se ve en el editor) se define en el **Inspector** del concepto.
- Una `interface concept` no puede ser raíz ni tener instancias.

**Verificación:** `Ctrl+F9` (`Build → Rebuild Project`). El checker de Structure no debe marcar
ningún concepto en rojo. En la vista de Structure, `EstadoInicial` muestra
`extends Estado` y `Expr` aparece como `interface concept`.

**Si falla:** "cyclic inheritance" ⇒ has creado `Estado extends EstadoInicial`. "unknown
concept" ⇒ el concepto referenciado aún no existe: crea primero los del paso 1 y 2.

---

## Paso 4 — Editor: proyección textual + una tabla

### 4.1 Textual de `Transicion`

1. En `languages/clinflow/editor`, añade una raíz `ConceptEditorDeclaration` para `Transicion`
   (`New → Concept Editor`, o `editor for concept` en el completado).
2. Escribe las celdas. En el editor de editores: `{` crea una **PropertyCell**, `[` crea una
   **NodeCell/ReferenceCell** (el enlace se elige en el completado).

```
{ name } [ origen ] [- -- -] [ evento ] [ [- [ -] guarda [- ] -] ] [- --> -] [ destino ]
{ efectos }
```

3. En el Inspector de la `NodeCell` de `efectos`, marca la colección como vertical si quieres
   una línea por efecto.

**Verificación:** en `clinflow.sandbox`, una `Transicion` se lee como
`t2 Triaje --administrar--> Tratamiento [edad >= 18]`. Si ves `null` o corchetes literales,
la celda es constante y no un enlace.

### 4.2 Tabla de transiciones con `jetbrains.mps.lang.editor.table`

1. En el modelo `editor`: `Model Properties → Used Languages` → añade
   `jetbrains.mps.lang.editor.table` **[verificar con autocompletado]**.
2. Abre el `ConceptEditorDeclaration` de `Protocolo`.
3. Coloca el cursor en la celda de `transiciones`, `Ctrl+Space` y elige la variante de tabla
   (`Horizontal Table`) **[verificar con autocompletado: el nombre de la celda varía]**.
4. Define las columnas como celdas sobre la fila `Transicion`:

| Columna | Celda | Enlace |
|---|---|---|
| Origen | ReferenceCell | `origen` |
| Evento | ReferenceCell | `evento` |
| Guarda | NodeCell | `guarda` |
| Destino | ReferenceCell | `destino` |
| Efectos | NodeCell | `efectos` |

**Verificación:** en el sandbox, `Protocolo` muestra una tabla con una fila por transición;
editar una celda cambia el modelo (comprueba en la vista textual). Añadir una fila crea una
`Transicion` real, no texto.

**Si falla:** si no aparece la opción de tabla, el lenguaje `editor.table` no está importado en
**ese** modelo (no basta con el módulo). Si la tabla sale vacía, la fila no está asociada al
concepto `Transicion`.

---

## Paso 5 — Constraints: scoping

Abre `languages/clinflow/constraints` y añade una raíz `Constraints` para `Protocolo`.
Dentro, una `ReferentConstraint` por referencia (el cuerpo es una expresión `SearchScope`; escribe
`ancestors<` y acepta el completado):

```
scoping rule for Transicion.origen:
  ancestors<Protocolo>.descendants<Estado>

scoping rule for Transicion.destino:
  ancestors<Protocolo>.descendants<Estado>

scoping rule for Transicion.evento:
  ancestors<Protocolo>.descendants<Evento>

scoping rule for VarRef.variable:
  ancestors<ContextoClinico>.descendants<Variable>

scoping rule for Efecto.variable:
  ancestors<ContextoClinico>.descendants<Variable>

scoping rule for Variable.tipo:
  ancestors<ContextoClinico>.descendants<Tipo>

scoping rule for Invariante.estado:
  ancestors<Protocolo>.descendants<Estado>
```

**Verificación (la buena):** crea dos protocolos en el sandbox, `A` y `B`. En una transición
de `A`, abre el completado de `origen`: **solo** deben aparecer estados de `A`. Si aparece un
estado de `B`, el scope es global y la regla no se aplicó.

**Verificación negativa:** intenta pegar una referencia a un estado de `B`; debe quedar en rojo
o rechazarse.

**Si falla:** si el completado no ofrece nada, el `ancestors<Protocolo>` no encuentra ancestro:
la transición no está dentro de un `Protocolo` en el modelo.

---

## Paso 6 — Typesystem

Abre `languages/clinflow/typesystem`.

### 6.1 `InferenceRule` para `Comparacion` y `VarRef`

```
inference rule for concept Comparacion
applicable for concept = Comparacion as node
do {
  typeof(node) :== tipoBooleano(node);
}
```

```
inference rule for concept VarRef
applicable for concept = VarRef as node
do {
  if (node.variable != null) {
    typeof(node) :== node.variable.tipo;
  }
}
```

`tipoBooleano(node)` es un método estático de una clase de utilidades Java del módulo
`clinflow` (resuelve el `Tipo` llamado `BOOLEANO` en el `ContextoClinico`). Evita duplicar
lógica dentro del lenguaje.

### 6.2 `CheckingRule` para `Transicion` (TS-01)

```
checking rule for concept Transicion
applicable for concept = Transicion as node
do {
  if (node.guarda != null) {
    if (typeof(node.guarda) :!= tipoBooleano(node)) {
      error "TS-01: la guarda debe ser BOOLEANO" -> node.guarda;
    }
  }
}
```

### 6.3 `SubtypingRule` para `Tipo`

```
subtyping rule for concept Tipo
applicable for concept = Tipo as node
do {
  if (node.super != null) {
    node :<: node.super;
  }
}
```

> **[verificar con autocompletado]** Los operadores `:==`, `:!=`, `:<:` y la forma
> `error "..." -> nodo;` son del lenguaje de typesystem, pero su disponibilidad exacta cambia
> entre versiones. Si `:!=` no existe, usa `if (!(typeof(a) :== b))`. Si `typeof` no acepta un
> nodo hijo directo, asígnalo a una variable local primero.

**Verificación:** en el sandbox, crea `I1` con guarda `[edad]` (un `VarRef` a una variable
`ENTERO`). Al reconstruir, el nodo guarda queda subrayado y el mensaje `TS-01` aparece en la
lista de problemas. Con `[edad >= 18]` desaparece.

**Si falla:** si no aparece ningún error, el `InferenceRule` de `VarRef` no está infiriendo el
tipo de la variable: comprueba que `Variable.tipo` apunta a un `Tipo` con `name = ENTERO`.

---

## Paso 7 — Generator y TextGen

### 7.1 Generación a JSON (Generator)

1. En `languages/clinflow/generator`, añade una `MappingConfiguration` y asígnala al módulo
   (`Module Properties → Facets → Generator`).
2. Añade una `RootMappingRule` para `Protocolo`.
3. En el cuerpo, una llamada a la fachada del runtime:

```java
String json = ClinFlow.json(MpsAdapter::aModelo, node);
```

4. Escribe el resultado como fichero de texto con el mecanismo de salida del generador
   **[verificar con autocompletado: `File`/`TextFile` según versión]**.

### 7.2 TextGen para el informe legible

1. Añade `jetbrains.mps.lang.textGen` a los lenguajes usados del módulo.
2. Crea un `ConceptTextGenDeclaration` para `Protocolo`.
3. Cuerpo:

```
append "protocolo " name " v" version newline
append "estados: " estados.size newline
append "transiciones: " transiciones.size newline
append "configuraciones exploradas: " configuraciones newline
```

**Verificación:** `Ctrl+F9` y localiza la salida en `source_gen/` (ignorada por Git):
`protocolo.json` debe empezar por `{` y contener `"protocolo"`, y el `.txt`/`.md` debe listar
estados y transiciones.

**Si falla:** si `ClinFlow` no resuelve, falta la dependencia del módulo `clinflow.runtime`
en el módulo del lenguaje (`Module Properties → Dependencies → Add`). Si el JSON sale vacío, el
`RootMappingRule` no está asociado a `Protocolo`.

---

## Paso 8 — Verificación integral

| # | Comprobación | Resultado esperado |
|---|---|---|
| 1 | `Build → Rebuild Project` | sin errores |
| 2 | `V1` en el sandbox | se edita en texto y en tabla |
| 3 | `I1`–`I4` | compilan; el razonador los diagnostica |
| 4 | `I5` (guarda no booleana) | **no** compila: `TS-01` |
| 5 | Dos protocolos `A`/`B` | el completado no cruza referencias |
| 6 | `Ctrl+F9` | genera `protocolo.json` y el informe |
| 7 | `git status --short` | no muestra `source_gen/`, `classes_gen/`, `test_gen/` |
| 8 | `mvn -q -B -f runtime/pom.xml test` | `Tests run: 14, Failures: 0` |

---

## Anexo A — Fijar la versión

En el README del repo (o en `docs/next_steps_ide.md`) anota la versión exacta:

```
MPS: 2023.2.x (build ####)
JDK: 17
```

Todo el equipo debe usar la misma: un proyecto abierto con una versión mayor puede migrar
archivos y romper la compatibilidad con la versión de los demás.

## Anexo B — Errores frecuentes

| Síntoma | Causa probable |
|---|---|
| `Concept ... is not a root` | falta `instance can be root` en `Protocolo` |
| El completado de `origen` muestra todo el modelo | la `ScopingRule` no está o está en el concepto equivocado |
| `typeof` no compila | el `InferenceRule` no cubre el concepto del hijo |
| La tabla no aparece | `editor.table` no está importado en el modelo `editor` |
| `ClinFlow` no resuelve | falta la dependencia del módulo `clinflow.runtime` |
| El generador no produce nada | `MappingConfiguration` no asignada al facet del módulo |
