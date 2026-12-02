---
title: "ClinFlow: DSL para protocolos asistenciales con razonador formal"
subtitle: "Hito 1 — Propuesta de investigación y diseño formal"
author: "[COMPLETAR POR EL EQUIPO]"
date: "2026"
lang: es
geometry: margin=2cm
fontsize: 10pt
numbersections: true
---

# Problema y justificación

Los protocolos asistenciales y flujos de trabajo clínicos se especifican hoy en prosa,
documentos genéricos y diagramas sin semántica formal. Cuatro riesgos son concretos:
(1) **transiciones inválidas** (origen/destino/evento no existentes o no pertenecientes al
protocolo); (2) **referencias inconsistentes** a variables/tipos no declarados; (3) **estados
inaccesibles** desde el inicial; (4) **bloqueos** (`deadlock`: estado no final sin salida);
y además **conflictos de transición** (no determinismo) y **violación de invariantes**.
Herramientas genéricas (Java, BPMN, texto) no construyen el grafo ni razonan sobre todos
los caminos; validan forma, no propiedades lógicas.

Un **lenguaje específico de dominio (DSL)** es adecuado porque (a) aporta *sintaxis concreta*
centrada en el dominio (`Protocolo`, `Estado`, `Transicion`, `guarda`, `Efecto`, `Invariante`)
que oculta ruido técnico; (b) permite *validación estática* (Constraints/Typesystem); (c)
define *semántica propia* que un razonador aprovecha; (d) la **sintaxis específica hace los
protocolos más comprensibles** (proyección legible) *y verificables*. ClinFlow elige un
núcleo formal pequeño y cerrado: **autómata finito con guardas sobre contexto finito**.

# Pregunta de investigación

> **¿Cómo puede un DSL basado en autómatas finitos y contextos clínicos finitos facilitar la
> detección, en tiempo de modelado y con garantía de solidez respecto del modelo, de estados
> inalcanzables, bloqueos, conflictos de transición y violaciones de invariantes en
> protocolos asistenciales?**

# Objetivo general y específicos

**General.** Diseñar e implementar en JetBrains MPS 2026.2 un DSL (ClinFlow) que represente
protocolos asistenciales como autómatas finitos y un **razonador formal** que demuestre
propiedades.

**Específicos.** (1) Diseñar el DSL y su gramática abstracta. (2) Definir semántica estática
(Constraints/Typesystem; estado real documentado). (3) Construir el razonador formal (BFS
sobre `S×C`, deadlocks, no determinismo, invariantes, evaluación tri-valorada,
`WellFormedness`). (4) Producir artefactos (JSON/PlantUML; Generator MPS pendiente). (5)
Evaluar mediante 14 pruebas automatizadas y 3 válidos + 3 inválidos; no reclamar lo no
verificado.

# Especificación formal de la gramática abstracta

Verificado contra `ClinFlow.structure.mps` (15 conceptos propios; **no** se inventa; `name`
común `INamedConcept`; `EstadoFinal` **no** tiene `resultado`; `Efecto.valor` es hijo
`Literal`, no propiedad; `ContextoClinico.tipo[1]`; `Transicion.evento→Evento`; `guarda[0..1]`;
`Invariante` no `descripcion`; `Tipo.valores`,`Tipo.super`).

```text
Protocolo (root, name)
 ├─ contexto : ContextoClinico[1] { name, tipo[1]:Tipo, variables[1..n]:Variable }
 │      Variable { name, tipo[1]:Tipo } ;  Tipo { name, valores, super[0..1]:Tipo }
 ├─ estados : Estado[1..n] (name) ;  EstadoInicial extends Estado ; EstadoFinal extends Estado
 ├─ eventos : Evento[1..n] (name)
 ├─ transiciones : Transicion[1..n]
 │     { name, origen[1]:Estado, evento[1]:Evento, destino[1]:Estado,
 │       guarda[0..1]:Expr, efectos[0..n]:Efecto }
 │     Efecto { variable[1]:Variable, valor[1]:Literal }
 └─ invariantes : Invariante[0..n] { name, estado[0..1]:Estado, expr[1]:Expr }
Expr(interface) ; Literal { valor } ; VarRef { variable[1]:Variable }
Comparacion { operador, izquierda[1]:Expr, derecha[1]:Expr }
```

# Modelo matemático del razonador (implementado)

Protocolo `P=(S, s₀, F, Ev, T, C, γ, δ, Φ)`. `S` finito; `s₀∈S`; `F⊆S`; `Ev` finito;
`T⊆S×Ev×S`; `C=D₁×…×Dₙ` **producto de dominios finitos** (`Tipo.valores`; runtime
`VariableM.dominio`); `γ:T→(C→𝔹)` guarda; `δ:T→(C→C)` efecto (asignación `Efecto`); `Φ`
invariantes (`φ:C→𝔹`, alcance `Invariante.estado` o global). Configuración `q=(s,c)∈S×C`;
`|Q|=|S|·|C|<∞` ⇒ **decidible** (no `ℕᵏ`; si `C` fuera infinito → máquina de contadores /
indecidible, Minsky). **Paso:** `(s,c)--e-->(s',δ(t)(c))` si `∃t=(s,e,s')∈T` con `γ(t)(c)=1`.
**Sin guarda** = siempre habilitada.

**Espacio de exploración `S × C`.** **BFS** desde `(s₀,c₀)` para **todo** `c₀∈C`;
`Reach`=clausura reflexiva-transitiva; testigo mínimo por padres BFS. Sólido+completo
**relativo al modelo**. Coste `O(|C|·(|S|+|T|))`, `O(|S|·|C|)`, `|C|=Π|Dᵢ|`, tope `CF-010`.

**Propiedades** (implementadas en runtime; verificado `docs/ENTREGA_AUDITORIA.md`):

- **Alcanzabilidad.** `s` alcanzable si `∃c,(s,c)∈Reach`. *Inalcanzable* `s∉Reach` → `CF-004`.
- **Deadlock.** `(s,c)∈Reach`, `s∉F`, ninguna `t` con origen `s` habilitada por `γ` → `CF-001`.
  `EstadoFinal` no es *deadlock*.
- **No determinismo.** `∃(s,c)∈Reach`, `∃e`, `t₁≠t₂` origen `s` evento `e`, `γ(t₁)(c)∧γ(t₂)(c)`
  → `CF-002`; `DeterminismAnalyzer` `CONFLICTO/EXCLUSIVAS/DESCONOCIDO`, **no inventa certeza**.
- **Violación de invariante.** `∃(s,c)∈Reach`, `φ∈Φ` alcanzante `s`, `¬φ(c)` → `CF-003`+testigo.

**Boa-formación.** `CF-000` sin inicial; `CF-024` >1 inicial; `CF-020` ref a estado inexistente;
`CF-021/022` sin origen/destino; `CF-023` var inexistente; `CF-025` invariante sin expr;
`CF-026` sin evento; `CF-027` nombre duplicado; `CF-010` truncado. **Evaluación tri-valorada**
`VERDADERO/FALSO/DESCONOCIDO`; `DESCONOCIDO` no habilita ni se afirma. **MPS-nativas
Constraints/Typesystem no implementadas**; lo anterior es el runtime verificado.
**Diagnóstico vs diseño.** El resto (Constraints/Typesystem/Sandbox MPS/Generator
MPS/`MpsAdapter`/`jetbrains.mps.lang.test`) = **diseño/pendiente**.

# Roles del equipo (propuesta editable; no inventa participación)

| Integrante | Responsabilidad |
|---|---|
| [Integrante 1] | Diseño formal y gramática del DSL |
| [Integrante 2] | Implementación MPS y editores |
| [Integrante 3] | Razonador y pruebas |
| [Integrante 4 - opcional] | Documentación, validación y sustentación |

*Roles propuestos; ajustar a la participación real.*

# Verificación

`scripts/mps-rebuild.ps1` **BUILD SUCCESSFUL**; `mvn -q -B -f runtime/pom.xml test`
**`Tests run: 14, Failures: 0`**; no se afirma `Ctrl+F9` GUI; no `jetbrains.mps.lang.test`;
no integración MPS↔Java. Ver `docs/ENTREGA_AUDITORIA.md`, `docs/MPS_REAL_STATUS.md`.
