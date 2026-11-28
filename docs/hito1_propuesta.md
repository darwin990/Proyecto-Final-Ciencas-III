# Hito 1 — Propuesta de investigación y diseño formal

**Proyecto:** `ClinFlow`, DSL de protocolos asistenciales con razonador formal
**Curso:** Teoría de la Computación — Proyecto final
**Equipo:** 3 integrantes (roles en §7)

---

## 1. Problema y justificación

Los protocolos asistenciales (triaje → observación → tratamiento → alta) se especifican
hoy en prosa, tablas y diagramas de flujo. Esa representación tiene tres defectos
verificables:

1. **No es ejecutable ni verificable.** Nada impide escribir un estado sin salida, un paso
   inalcanzable o una regla de seguridad que contradice a otra.
2. **Los errores se descubren tarde.** Se detectan en auditoría o en incidentes reales, no
   en el momento de escribir el protocolo.
3. **Las herramientas generales no razonan.** BPMN y las hojas de cálculo validan forma,
   no propiedades lógicas: no responden "¿existe un camino que administre antibiótico sin
   registrar la alergia?".

Un DSL resuelve el problema de representación (notación propia del dominio, validación
estática), pero **por sí solo no resuelve el problema lógico**. Ese es el papel del
razonador: responder consultas sobre *todos* los caminos posibles, no sobre el ejemplo que
el autor tuvo en mente.

**Justificación de la elección:** el dominio tiene un núcleo formal pequeño y cerrado
—estados, eventos, guardas— y a la vez propiedades de seguridad reales. Eso permite
profundidad lógica con pocos conceptos, que es exactamente el criterio del proyecto.

---

## 2. Pregunta de investigación

> **¿Qué restricciones debe imponer un DSL de protocolos asistenciales para que la
> verificación de alcanzabilidad, ausencia de *deadlocks* y cumplimiento de invariantes sea
> decidible y completa, sin renunciar a expresividad útil para el dominio?**

**Hipótesis:** si el contexto clínico se restringe a un **dominio finito** (variables
enumeradas o acotadas) y los efectos de las transiciones son **asignaciones de constantes**,
entonces el protocolo es un autómata finito de hasta `|S|·|C|` configuraciones y las tres
propiedades se deciden por búsqueda en anchura en tiempo lineal en el tamaño de ese grafo.

**Hipótesis rival (a refutar):** permitir variables enteras sin cota (dosis acumulada)
aportaría expresividad, pero convierte el modelo en una máquina de contadores y la
alcanzabilidad pasa a ser indecidible (Minsky, 1967). El experimento consiste en medir qué
se pierde al imponer la finitud.

---

## 3. Decisiones de acotación (y su coste)

| Decisión | Qué se gana | Qué se pierde |
|---|---|---|
| Contexto finito (`|C| < ∞`) | Decidibilidad, análisis lineal | No se modelan acumulaciones sin cota |
| Un paciente por ejecución | Grafo de configuraciones manejable | No hay concurrencia entre pacientes |
| Sin relojes ni tiempo real | Autómata puro, sin autómatas temporizados | No se expresan *timeouts* |
| Guardas sin cuantificadores | Evaluación O(1) por transición | No se expresan "para todo fármaco administrado" |
| Efectos = asignación de constante | `δ: C → C` total y calculable | No hay aritmética sobre variables |

Estas restricciones son **decisiones de diseño documentadas**, no limitaciones ocultas: son
el objeto del análisis crítico del video (§12:00–15:00 del guion).

---

## 4. Gramática abstracta (15 conceptos)

`Expr` es una **interfaz de concepto** (sin estado propio); `Estado` es un concepto concreto
del que heredan los estados especiales.

| # | Concepto | Tipo | Extiende / implementa | Propiedades | Hijos (cardinalidad) | Referencias |
|---|---|---|---|---|---|---|
| 1 | `Protocolo` | concreto, **raíz** | `BaseConcept`, `INamedConcept` | `name`, `version` | `contexto[1]`, `estados[1..n]`, `eventos[1..n]`, `transiciones[1..n]`, `invariantes[0..n]` | — |
| 2 | `Estado` | concreto | `BaseConcept`, `INamedConcept` | `name` | — | — |
| 3 | `EstadoInicial` | concreto | `Estado` | — | — | — |
| 4 | `EstadoFinal` | concreto | `Estado` | `resultado` (`ALTA`\|`DERIVACION`\|`EXITUS`) | — | — |
| 5 | `Transicion` | concreto | `BaseConcept`, `INamedConcept` | `name` | `guarda[0..1] : Expr`, `efectos[0..n] : Efecto` | `origen[1] : Estado`, `destino[1] : Estado`, `evento[1] : Evento` |
| 6 | `Evento` | concreto | `BaseConcept`, `INamedConcept` | `name` | — | — |
| 7 | `Efecto` | concreto | `BaseConcept` | `valor` | — | `variable[1] : Variable` |
| 8 | `Expr` | **interfaz** | `BaseConcept` | — | — | — |
| 9 | `VarRef` | concreto | `BaseConcept` | — | — | `variable[1] : Variable` · *implementa* `Expr` |
| 10 | `Literal` | concreto | `BaseConcept` | `valor` | — | *implementa* `Expr` |
| 11 | `Comparacion` | concreto | `BaseConcept` | `operador` (`<`,`<=`,`=`,`!=`,`>`,`>=`) | `izquierda[1] : Expr`, `derecha[1] : Expr` | *implementa* `Expr` |
| 12 | `Invariante` | concreto | `BaseConcept`, `INamedConcept` | `name`, `descripcion` | `expr[1] : Expr` | `estado[0..1] : Estado` (alcance; `null` = global) |
| 13 | `ContextoClinico` | concreto | `BaseConcept` | — | `tipos[0..n] : Tipo`, `variables[1..n] : Variable` | — |
| 14 | `Variable` | concreto | `BaseConcept`, `INamedConcept` | `name` | — | `tipo[1] : Tipo` |
| 15 | `Tipo` | concreto | `BaseConcept`, `INamedConcept` | `name`, `valores` (**dominio finito obligatorio**, ej. `"0,17,18,65"`) | — | `super[0..1] : Tipo` |

**Nota de diseño:** la *traza de simulación* **no** es un concepto del metamodelo. Es un
artefacto que produce el razonador a partir del modelo; modelarla sería duplicar información
derivable y abriría la puerta a inconsistencias entre protocolo y traza.

### Ejemplo mínimo (sandbox)

```
protocolo Sepsis v1

contexto {
  tipo ENTERO valores "0,17,18,65"

  variable edad : ENTERO
}

estadoinicial Ingreso
estado Triaje
estado Tratamiento
estadofinal Derivacion resultado DERIVACION
estadofinal Alta resultado ALTA

evento evaluar
evento administrar
evento derivar
evento mejorar

transicion t1 Ingreso --evaluar--> Triaje
transicion t2 Triaje --administrar--> Tratamiento [edad >= 18]
transicion t3 Triaje --derivar--> Derivacion [edad < 18]
transicion t4 Tratamiento --mejorar--> Alta
```

Este es el modelo `V1` del sandbox (`docs/sandbox/V1.md`): válido para los cuatro perfiles de
edad del dominio `{0, 17, 18, 65}`.

---

## 5. Semántica formal y propiedades que demuestra el razonador

### 5.1 Definiciones

**Definición 1 (protocolo).** Un protocolo es una tupla

```
P = (S, s₀, F, Ev, T, C, γ, δ, Φ)
```

donde `S` es un conjunto finito de estados, `s₀ ∈ S` el estado inicial, `F ⊆ S` los finales,
`Ev` un conjunto finito de eventos, `T ⊆ S × Ev × S` las transiciones, `C = D₁ × … × Dₙ` el
contexto (producto de dominios finitos), `γ : T → (C → 𝔹)` la guarda, `δ : T → (C → C)` el
efecto y `Φ = {φ₁,…,φₘ}` con `φⱼ : C → 𝔹` los invariantes.

**Definición 2 (configuración).** Una configuración es un par `q = (s, c) ∈ S × C`.
El conjunto de configuraciones es `Q = S × C`, con `|Q| = |S| · |C| < ∞`.

**Definición 3 (paso).** Para `t = (s, e, s') ∈ T`:

```
(s, c) --e--> (s', δ(t)(c))    si y solo si   γ(t)(c) = verdadero
```

**Definición 4 (alcanzabilidad).** `Reach` es la clausura reflexiva-transitiva de `-->`
desde `q₀ = (s₀, c₀)`.

### 5.2 Propiedades

| ID | Propiedad | Enunciado |
|---|---|---|
| **P1** | Estado inalcanzable | `∃ s ∈ S : ∀ c ∈ C, (s,c) ∉ Reach` |
| **P2** | *Deadlock* | `∃ (s,c) ∈ Reach : s ∉ F ∧ ¬∃ t ∈ T con origen s y γ(t)(c)` |
| **P3** | No determinismo | `∃ (s,c) ∈ Reach, ∃ e ∈ Ev, ∃ t₁ ≠ t₂ con origen s y evento e, γ(t₁)(c) ∧ γ(t₂)(c)` |
| **P4** | Violación de invariante | `∃ (s,c) ∈ Reach, ∃ φ ∈ Φ` con alcance `s` (o global) `: ¬φ(c)` |
| **P5** | Simulación | dada una palabra `w = e₁…eₖ ∈ Ev*`, calcular la única corrida (o reportar bloqueo) |

`P3` es el detector de **protocolos ambiguos**: dos transiciones que el mismo evento puede
disparar dejan la decisión clínica al azar.

### 5.3 Teoremas

**Teorema 1 (finitud y decidibilidad).** `|Q| = |S|·|C| < ∞`. Por tanto `Reach` se calcula
por BFS en `O(|C|·(|S| + |T|))` tiempo y `O(|Q|)` espacio, y P1–P4 son decidibles.

*Demostración.* `S` y `C` son finitos por construcción (`Def. 1`), luego `Q` es finito.
BFS explora cada configuración una vez; indexando las transiciones por estado de origen, el
número total de aristas examinadas es `Σ_{s∈S} |C| · deg(s) = |C| · |T|`. ∎

**Teorema 2 (solidez y completitud del verificador).** Sea `A(P)` el procedimiento de
`docs/hito3_razonador.md` §2. Entonces:

- *(Solidez)* si `A(P)` no reporta violación de `φ`, ninguna configuración alcanzable viola `φ`;
- *(Completitud)* si existe una configuración alcanzable que viola `φ`, `A(P)` la reporta y
  devuelve un **testigo de longitud mínima**.

*Demostración.* BFS desde `q₀` visita exactamente `Reach` (corrección estándar de BFS sobre
grafo finito). El procedimiento emite un diagnóstico si y solo si encuentra `q ∈ Reach` con
`¬φ(q)`; de ahí ambas direcciones. Los punteros de predecesor del árbol BFS reconstruyen un
camino de longitud mínima. ∎

**Corolario (límite del resultado).** La garantía es **relativa al modelo**: si la
abstracción finita no captura una condición clínica, el verificador no puede detectarla.
Esto se discute explícitamente en el análisis crítico.

### 5.4 Complejidad

| Análisis | Tiempo | Espacio | Nota |
|---|---|---|---|
| Alcanzabilidad (P1) | `O(|C|·(|S|+|T|))` | `O(|Q|)` | BFS con índice por estado de origen |
| *Deadlock* (P2) | incluido en el BFS | `O(|Q|)` | se evalúa al expandir cada configuración |
| No determinismo (P3) | `O(|C|·(|T| + Σ_s deg(s)²))` | `O(|Q|)` | agrupar transiciones habilitadas por evento |
| Invariantes (P4) | `O(|Q|·|Φ|)` | `O(1)` extra | evaluación por configuración |
| Simulación (P5) | `O(k · max_s deg(s))` | `O(k)` | `k` = longitud de la traza |
| Testigo mínimo | `O(|Q|)` | `O(|Q|)` | punteros de predecesor |

**Riesgo principal: explosión de estados.** `|C| = Πᵢ |Dᵢ|` crece exponencialmente con el
número de variables. Mitigación implementada: tope configurable (`MAX_CONFIGURACIONES`) y
diagnóstico `CF-010` de análisis truncado, en lugar de un *timeout* silencioso.

---

## 6. Correspondencia con Teoría de la Computación

| Componente MPS | Concepto teórico |
|---|---|
| **Structure** (conceptos, herencia, cardinalidades) | Gramática abstracta: define el conjunto de árboles sintácticos válidos |
| **Editor** (proyección textual y tabla) | Gramática concreta; MPS es *projectional*, así que no hay *parser*: la proyección es la sintaxis |
| **Constraints** (scoping) | Gramática sensible al contexto / atributos heredados: restringe referencias según el entorno |
| **Typesystem** | Sistema de tipos: juicios `Γ ⊢ e : τ` materializados como `InferenceRule` y `CheckingRule` |
| **Razonador** | Semántica operacional de un autómata finito; BFS = cálculo de la clausura reflexiva-transitiva |
| **Generator / TextGen** | Traducción dirigida por sintaxis (*scheme-based translation*) |

---

## 7. Roles y planificación

| Rol | Responsable | Entregables |
|---|---|---|
| **Structure + Constraints** | Integrante A | 15 conceptos, jerarquías, *scoping* de referencias, unicidad de nombres |
| **Editor + Typesystem** | Integrante B | Proyección textual, tabla de transiciones, `CheckingRule`s, inferencia de tipos |
| **Razonador + Generator + Pruebas** | Integrante C | BFS, deadlocks, invariantes, simulador, generación JSON/PlantUML, JUnit |
| **Documentación y video** | rotativo | Hito 1, guion, grabación |

| Semana | Hito | Criterio de aceptación |
|---|---|---|
| 1 | Hito 1 | Documento ≤ 4 páginas aprobado |
| 2 | Structure + Editor | El sandbox parsea y se edita en ambas proyecciones |
| 3 | Constraints + Typesystem | Los 3 modelos inválidos producen exactamente los errores esperados |
| 4 | Razonador + Generator + Pruebas | `Rebuild` verde y suite JUnit en verde |
| 5 | Video | 12–15 min, demo en vivo sin improvisación |

---

## 8. Alcance, limitaciones y trabajo futuro

**Dentro del alcance:** un paciente por análisis, contexto enumerado, guardas booleanas sin
cuantificadores, efectos de asignación constante, salida JSON + PlantUML + informe.

**Fuera del alcance (trabajo futuro):**
- variables con aritmética (dosis acumulada) → requiere model checking con abstracción o
  *bounded model checking*;
- concurrencia entre pacientes → redes de Petri, alcanzabilidad indecidible en general;
- tiempo real → autómatas temporizados (Alur–Dill), decidibles pero con coste exponencial;
- invariantes temporales (`LTL`) → *model checking* explícito de estados.

---

## 9. Referencias

- Minsky, M. (1967). *Computation: Finite and Infinite Machines*. Prentice-Hall. — máquinas
  de contadores e indecidibilidad de la alcanzabilidad.
- Baier, C. & Katoen, J.-P. (2008). *Principles of Model Checking*. MIT Press. — BFS,
  alcanzabilidad, testigos.
- Hopcroft, Motwani & Ullman (2006). *Introduction to Automata Theory*. — autómatas finitos.
- JetBrains (2024). *MPS User's Guide*: Structure, Editor, Constraints, Typesystem, Generator.
