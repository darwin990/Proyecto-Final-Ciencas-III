# Hito 2 — Informe del prototipo del lenguaje

**Proyecto MPS 2026.2** `mps/ClinFlow`, lenguaje `ClinFlow`, 15 conceptos propios. Realidad
contrastada en `docs/ENTREGA_AUDITORIA.md`. **No** se reclama `Ctrl+F9` GUI; verificado
**headless** `scripts/mps-rebuild.ps1` → **BUILD SUCCESSFUL**. **No** se confunde runtime Java
con Constraints/Typesystem MPS.

## Repositorio Git

- rama `main`, remoto `origin https://github.com/darwin990/Proyecto-Final-Ciencas-III.git`.
- `.gitignore`: `classes_gen/`,`source_gen/`,`source_gen.caches/`,`test_gen/`,`test_gen.caches/`,
  `**/.mps/workspace.xml`,`*.iws`,`*.iml`,`target/`,`build/`,`out/`,`.gradle/`,`.idea/`. **No**
  ignora `*.mps`,`*.mpsr`,`*.msd`,`lib/*.jar`,`.mps/modules.xml`,`.mps/migration.xml`.
- No se versiona `Clinflow.zip`. Backup externo. **No se inventa `.mps`.**

## Structure (verificado)

| Concepto | Responsabilidad |
|---|---|
| Protocolo | Contenedor principal, `rootable`, `name` + hijos |
| Estado | Nodo del autómata, `name`, abstracta |
| EstadoInicial | Punto de inicio, `extends Estado` |
| EstadoFinal | Estado terminal, `extends Estado`, `name` (**no** `resultado`) |
| Transicion | Conexión, `name`,`origen`,`evento`,`destino`,`guarda[0..1]`,`efectos` |
| Evento | Suceso `evento`, `name`, `evento→Evento` (corregido) |
| ContextoClinico | Contexto, `name`,`tipo[1]`,`variables[1..n]` |
| Variable | Dato, `name`,`tipo[1]:Tipo` |
| Tipo | Tipo, `name`,`valores`,`super[0..1]` |
| Expr | Expresión, **interfaz** |
| Literal | Valor constante, `valor` |
| VarRef | Referencia a variable, `variable[1]` |
| Comparacion | Comparación, `operador`,`izquierda`,`derecha` |
| Efecto | Modificación de contexto, `variable`,`valor[1]:Literal` |
| Invariante | Condición, `name`,`estado[0..1]`,`expr[1]`, **no** `descripcion` |

## Editor (estado real, sin capturas falsas)

- **`Estado`: implementado + compilado** (`ConceptEditorDeclaration`, `name`, verificado `<generate>`; `Estado_Editor`).
- **`Transicion`:** parcial (`name -- origen evento destino`, refs `origen`/`evento`/`destino`); **no** muestra `guarda`/`efectos`.
- **`Protocolo`:** parcial (`transiciones` `CellModel_RefNodeList`; no jerárquico completo).
- `editor.table` importado; **no** se usa `table`. `EstadoInicial`/`EstadoFinal` sin propio editor (heredan `Estado`). Resto pendiente.

## Constraints y Typesystem (honesto)

- **MPS `ClinFlow.constraints`: NO implementado** (vacío). **No** se atribuye al runtime. Conceptos reales `ConceptConstraints`,`NodeProperty`,`NodeReferent`,`SearchScope`. Pendiente: nombre no vacío, unicidad, `EstadoInicial` único, `origen`/`destino`/`evento` válidos + mismo protocolo, `VarRef`/`Efecto`→`Variable`, `Invariante` válida. **Parte** ya cubierta por *scoping nativo* + **`WellFormedness` del runtime** (`CF-000,CF-020..CF-027`), no por `ClinFlow.constraints`.
- **MPS `ClinFlow.typesystem`: NO implementado** (vacío). Pendiente `CheckingRule`/`InferenceRule`/`SubtypingRule`; compatibilidad, guarda booleana, invariante booleana, asignación. **No** simular; runtime tri-valorado.
- `docs/GUIA_PRUEBAS_MPS.md`, `docs/MPS_REAL_STATUS.md`.

## Verificación

`powershell -File scripts\mps-rebuild.ps1` **BUILD SUCCESSFUL**; `mvn -q -B -f runtime/pom.xml test` **14/14**; `.mps` XML válido sin `<ref node>` pendentes/duplicados. **No** `jetbrains.mps.lang.test`. Ver `entrega/Hito2_Casos_Prueba.md`, `docs/ENTREGA_AUDITORIA.md`.
