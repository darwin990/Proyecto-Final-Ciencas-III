# Hito 2 — Prototipo del lenguaje y semántica estática

Todo el contenido de este documento se escribe **dentro de MPS**, en los aspectos
`structure`, `editor`, `constraints` y `typesystem` del lenguaje `clinflow`.

> **Convención de notación.** Los bloques de Structure usan una forma compacta: cada línea
> corresponde a una celda del editor de Structure (`properties`, `children`, `references`,
> `implements`, `instance can be root|child`). En el Editor, `{ x }` denota una
> `PropertyCell`, `[ x ]` una `NodeCell`/`ReferenceCell` y el texto sin marcas es constante.
> Al escribir en MPS, esas celdas se insertan desde el menú de completado (`Ctrl+Space`).

---

## 1. Structure — los 15 conceptos

### 1.1 Raíz y contexto

```
concept Protocolo extends BaseConcept
  implements INamedConcept
  instance can be root
  alias(protocolo)

  properties:
    string name
    string version

  children:
    ContextoClinico[1] contexto
    Estado[1..n] estados
    Evento[1..n] eventos
    Transicion[1..n] transiciones
    Invariante[0..n] invariantes
```

```
concept ContextoClinico extends BaseConcept
  instance can be child

  children:
    Tipo[0..n] tipos
    Variable[1..n] variables
```

```
concept Tipo extends BaseConcept
  implements INamedConcept
  instance can be child

  properties:
    string name
    string valores          // dominio finito obligatorio: "0,17,18,65"

  references:
    Tipo[0..1] super
```

```
concept Variable extends BaseConcept
  implements INamedConcept
  instance can be child

  properties:
    string name

  references:
    Tipo[1] tipo
```

### 1.2 Jerarquía de estados (herencia)

```
concept Estado extends BaseConcept
  implements INamedConcept
  instance can be child

  properties:
    string name
```

```
concept EstadoInicial extends Estado
  instance can be child
```

```
concept EstadoFinal extends Estado
  instance can be child

  properties:
    string resultado        // ALTA | DERIVACION | EXITUS
```

> **Por qué `Estado` es concreto y no abstracto:** un estado "normal" no necesita concepto
> propio; `EstadoInicial` y `EstadoFinal` son especializaciones. Así la jerarquía demuestra
> herencia con 3 conceptos en lugar de 4, y el presupuesto de 15 se mantiene.

### 1.3 Transiciones y efectos

```
concept Transicion extends BaseConcept
  implements INamedConcept
  instance can be child

  properties:
    string name

  children:
    Expr[0..1] guarda
    Efecto[0..n] efectos

  references:
    Estado[1] origen
    Estado[1] destino
    Evento[1] evento
```

```
concept Efecto extends BaseConcept
  instance can be child

  properties:
    string valor

  references:
    Variable[1] variable
```

```
concept Evento extends BaseConcept
  implements INamedConcept
  instance can be child

  properties:
    string name
```

### 1.4 Expresiones: una **interfaz de concepto**

```
interface concept Expr extends BaseConcept
  instance can be child
```

```
concept VarRef extends BaseConcept
  implements Expr
  instance can be child

  references:
    Variable[1] variable
```

```
concept Literal extends BaseConcept
  implements Expr
  instance can be child

  properties:
    string valor
```

```
concept Comparacion extends BaseConcept
  implements Expr
  instance can be child

  properties:
    string operador         // < | <= | = | != | > | >=

  children:
    Expr[1] izquierda
    Expr[1] derecha
```

```
concept Invariante extends BaseConcept
  implements INamedConcept
  instance can be child

  properties:
    string name
    string descripcion

  children:
    Expr[1] expr

  references:
    Estado[0..1] estado       // alcance: null = invariante global
```

**Punto teórico:** la interfaz `Expr` es la gramática abstracta de la sub-lengua de guardas.
Al ser una interfaz, `Transicion.guarda` y `Invariante.expr` aceptan cualquier implementación
presente o futura (`And`, `Not`, `Exists`…) sin tocar el metamodelo — esto es *open
recursion* en el sentido de los lenguajes de DSL.

---

## 2. Editor — proyección textual + proyección tabular

### 2.1 Proyección textual de `Protocolo`

```
[- protocolo -] { name } [- v -] { version } \n
\n
[- contexto { -] \n
  [ tipos ] \n
  [ variables ] \n
[- } -] \n
\n
[- estados { -] \n
  [ estados ] \n
[- } -] \n
\n
[- eventos -] [ eventos ] \n
\n
[- transiciones { -] \n
  [ transiciones ] \n
[- } -] \n
\n
[- invariantes { -] \n
  [ invariantes ] \n
[- } -]
```

### 2.2 Editor de `Transicion` (notación de flecha)

```
{ name } [ origen ] [- -- -] [ evento ] [ [- [ -] guarda [- ] -] ] [- --> -] [ destino ]
{ efectos }
```

Resultado en pantalla:

```
t2 Triaje --administrar--> Tratamiento [edad >= 18]
{ alergia := "PENICILINA" }
```

### 2.3 Proyección no textual: tabla de transiciones

Se implementa con `jetbrains.mps.lang.editor.table` sobre el *link* `Protocolo.transiciones`:

1. En el editor de `Protocolo`, sustituir la `NodeCell` de `transiciones` por una
   **`HorizontalTable`** (menú de completado → *table*).
2. Declarar la fila como `Transicion` y las columnas:

| Columna | Celda | Contenido |
|---|---|---|
| Origen | `ReferenceCell` | `origen` |
| Evento | `ReferenceCell` | `evento` |
| Guarda | `NodeCell` | `guarda` |
| Destino | `ReferenceCell` | `destino` |
| Efectos | `NodeCell` (colección) | `efectos` |

**Punto teórico:** una misma gramática abstracta con dos gramáticas concretas. MPS no parsea
texto: la proyección *es* la sintaxis, por eso ambas vistas coexisten sin ambigüedad ni
pérdida de información (no hay *round-trip* que falle).

---

## 3. Constraints — gramática sensible al contexto

Aspecto `constraints` del lenguaje. Todas las reglas usan `SearchScope`; el efecto es que el
menú de completado **solo ofrece** nodos válidos y una referencia imposible no se puede
escribir.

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

scoping rule for Tipo.super:
  ancestors<ContextoClinico>.descendants<Tipo>
```

**Por qué `ancestors<Protocolo>.descendants<Estado>` y no `model`:** el *scope* global
permitiría conectar una transición del protocolo A con un estado del protocolo B. La regla
materializa la condición de buena formación "las transiciones son internas al protocolo",
que en teoría de lenguajes es una **restricción sensible al contexto** (el tipo del nodo
depende de su entorno, no solo de su propia forma).

`Tipo.super` no puede excluirse a sí mismo desde `SearchScope` de forma portable; el ciclo
`T <: T` se prohíbe en el typesystem (§4, regla TS-03).

---

## 4. Typesystem — comprobación e inferencia

### 4.1 Inferencia del tipo de una expresión

```
inference rule for concept VarRef
applicable for concept = VarRef as node
do {
  if (node.variable != null) {
    typeof(node) :== node.variable.tipo;
  }
}
```

```
inference rule for concept Literal
applicable for concept = Literal as node
do {
  typeof(node) :== tipoDeLiteral(node);
}
```

```
inference rule for concept Comparacion
applicable for concept = Comparacion as node
do {
  typeof(node) :== tipoBooleano(node);
}
```

`tipoDeLiteral` y `tipoBooleano` son métodos de una clase de utilidades en
`clinflow.runtime` (Java), invocados desde la regla. Evitan duplicar la lógica de resolución
de tipos dentro del lenguaje.

### 4.2 Subtipado

```
subtyping rule for concept Tipo
applicable for concept = Tipo as node
do {
  if (node.super != null) {
    node :<: node.super;
  }
}
```

Con `Tipo ALERGIA super BOOLEANO`, se cumple `ALERGIA :<: BOOLEANO` y una guarda
`alergia = "PENICILINA"` es válida. La relación `:<:` es el cierre transitivo de `super`; el
typesystem lo calcula, no hace falta declararlo.

### 4.3 Reglas de comprobación

| ID | Regla | Qué detecta |
|---|---|---|
| TS-01 | La guarda de una transición debe ser de tipo `BOOLEANO` | `[edad]` como guarda (entero usado como booleano) |
| TS-02 | Los operandos de una `Comparacion` deben ser comparables | `edad < "PENICILINA"` |
| TS-03 | `Tipo.super` no puede formar ciclos | `A super B`, `B super A` |
| TS-04 | Todo `Protocolo` tiene exactamente un `EstadoInicial` | 0 o 2 estados iniciales |
| TS-05 | Todo `EstadoFinal` es alcanzable | estado final huérfano |
| TS-06 | Nombres únicos de estado, evento y transición | dos estados "Triaje" |
| TS-07 | Un `Efecto` solo asigna valores admitidos por el tipo de la variable | `alergia := "IBUPROFENO"` |
| TS-08 | *(advertencia)* Todo umbral numérico de una guarda pertenece al dominio de la variable | `edad >= 18` con dominio `{0, 65}`: la guarda nunca se cumple, el análisis es insonoro |

```
checking rule for concept Transicion
applicable for concept = Transicion as node
do {
  if (node.guarda != null) {
    if (typeof(node.guarda) :!= tipoBooleano(node)) {
      error "TS-01: la guarda debe ser BOOLEANO, se obtuvo " + nombreTipo(node.guarda)
        -> node.guarda;
    }
  }
}
```

```
checking rule for concept Protocolo
applicable for concept = Protocolo as node
do {
  nIniciales = node.estados.count({~it => it :is InstanceOf EstadoInicial;});
  if (nIniciales != 1) {
    error "TS-04: el protocolo debe tener exactamente un estado inicial (hay "
          + nIniciales + ")" -> node;
  }
}
```

```
checking rule for concept Tipo
applicable for concept = Tipo as node
do {
  if (esAlcanzablePorSuper(node, node)) {
    error "TS-03: ciclo en la jerarquía de tipos" -> node;
  }
}
```

> **Nota de implementación:** los operadores `:!=`, `:is InstanceOf` y `count({~it => …})`
> pertenecen a los lenguajes `typesystem` y `smodel`. Si tu versión de MPS no expone
> `:!=`, escribe `if (!(typeof(a) :== b))`. Los mensajes concatenados se construyen con
> `StringBuilder` en una utilidad Java si el editor de typesystem se queja del `+`.

**Punto teórico:** el typesystem es un **sistema de tipos** en el sentido formal: la
inferencia construye el juicio `Γ ⊢ e : τ` y la comprobación rechaza los programas que no
derivan. `CheckingRule` es una regla de la forma `Γ ⊢ e : τ  ⇒  condición(τ)`.

---

## 5. Sandbox — 3 modelos válidos y 6 inválidos

Cada modelo es una raíz `Protocolo` en `clinflow.sandbox`.

### 5.1 Válidos

**V1 — Sepsis (mínimo).** `Ingreso →(evaluar) Triaje →(administrar, edad>=18) Tratamiento
→(mejorar) Alta`. Sin deadlocks, un inicial, un final alcanzable.
→ *Esperado: 0 diagnósticos.*

**V2 — Sepsis con rama de alergia.** Dos finales (`Alta`, `Derivacion`) y una guarda
`alergia != "PENICILINA"` que desvía a `Derivacion`.
→ *Esperado: 0 diagnósticos; 2 estados finales alcanzables.*

**V3 — Protocolo pediátrico.** Contexto `{edad: ENTERO, peso: ENTERO, fiebre: BOOLEANO}`,
`|C| = 3 · 2 · 2 = 12` configuraciones; invariante `I1` que se cumple en todo el alcance.
→ *Esperado: 0 diagnósticos; el informe lista 12 configuraciones exploradas.*

### 5.2 Inválidos (uno por mecanismo)

| Modelo | Error introducido | Mecanismo | Diagnóstico esperado |
|---|---|---|---|
| **I1** | Estado `Rehabilitacion` sin transición entrante | Razonador (P1) | `CF-004: estado inalcanzable "Rehabilitacion"` |
| **I2** | `Observacion` sin salida y sin ser final | Razonador (P2) | `CF-001: deadlock en "Observacion"` |
| **I3** | Camino `Ingreso → Tratamiento` que salta el triaje | Razonador (P4) | `CF-003: invariante I1 violado` + testigo `Ingreso → Tratamiento` |
| **I4** | Dos transiciones con evento `evaluar` desde `Triaje`, guardas `edad>=18` y `edad<65` | Razonador (P3) | `CF-002: conflicto de evento "evaluar" en "Triaje"` |
| **I5** | Guarda `[edad]` (entero como booleano) | Typesystem (TS-01) | error de compilación en el nodo guarda |
| **I6** | Transición que referencia un estado de **otro** protocolo | Constraints (scoping) | la referencia no aparece en el completado; si se fuerza, error de *scope* |

**I6 es el caso que demuestra el *scoping*:** con `model` como scope el error sería imposible
de expresar; con `ancestors<Protocolo>.descendants<Estado>` es imposible de cometer.

---

## 6. Checklist de aceptación del Hito 2

- [ ] `Build → Rebuild Project` sin errores en el lenguaje.
- [ ] V1–V3 abren en las dos proyecciones (texto y tabla) sin perder información.
- [ ] I1–I4 compilan (son modelos bien formados) y el razonador los diagnostica.
- [ ] I5 e I6 **no compilan**, con el mensaje indicado.
- [ ] `git status` no muestra `source_gen/`, `classes_gen/` ni `test_gen/`.
