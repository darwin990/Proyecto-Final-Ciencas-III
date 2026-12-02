# Próximos pasos en el IDE (trabajo manual)

Todo lo que **no** se puede hacer por CLI: wizards, celdas de editor, asignación de facets.
Cada tarea tiene estimación, responsable sugerido y evidencia de que está hecha.

**Estimación total: ~16 h de trabajo de IDE** (≈5 h por integrante) + 3 h de grabación.
No incluye el estudio previo ni la escritura del informe: eso ya está en `docs/`.

---

## 0. Antes de empezar (30 min, todo el equipo)

1. Instalar la **misma** versión de MPS en los tres equipos. Anotarla aquí:
   `MPS: ______  ·  JDK: ______`.
2. Clonar el repo y verificar la base:

   ```bash
   mvn -q -B -f runtime/pom.xml test     # debe dar 14 tests, 0 failures
   ```

3. Abrir `docs/hito2_mps_setup.md` y tenerlo a mano: es la receta de los pasos 1–8.

**Evidencia:** los tres equipos ejecutan `mvn test` en verde.

---

## 1. Proyecto y módulos — 1 h (A)

| # | Tarea | Tiempo |
|---|---|---|
| 1.1 | `File → New → Project` vacío en `mps/` | 15 min |
| 1.2 | Módulo Language `clinflow` | 15 min |
| 1.3 | Solución `clinflow.sandbox` | 10 min |
| 1.4 | Solución `clinflow.tests` + `jetbrains.mps.lang.test` | 20 min |

**Evidencia:** `mps/ClinFlow/languages/clinflow/language.mps` existe y `git status` no muestra
artefactos generados.

**Riesgo:** si el wizard crea el proyecto un nivel más abajo, ajustar las rutas de la receta.

---

## 2. Structure: 15 conceptos — 2 h (A)

| # | Tarea | Tiempo |
|---|---|---|
| 2.1 | Tipos base (`Tipo`, `Variable`, `ContextoClinico`) | 25 min |
| 2.2 | `Evento`, `Efecto` | 15 min |
| 2.3 | `Expr` (interfaz) + `VarRef`, `Literal`, `Comparacion` | 30 min |
| 2.4 | Jerarquía `Estado` → `EstadoInicial`/`EstadoFinal` | 20 min |
| 2.5 | `Transicion`, `Invariante` | 20 min |
| 2.6 | `Protocolo` raíz + cardinalidades | 10 min |

**Evidencia:** `Ctrl+F9` sin errores; `EstadoInicial` muestra `extends Estado`; `Expr` aparece
como `interface concept`.

**Riesgo alto:** `INamedConcept` exige propiedad `name` exacta. Es el error que más tiempo
cuesta descubrir.

---

## 3. Editor textual — 1.5 h (B)

| # | Tarea | Tiempo |
|---|---|---|
| 3.1 | `ConceptEditorDeclaration` de `Protocolo` | 30 min |
| 3.2 | `Transicion` con notación de flecha | 30 min |
| 3.3 | `Estado`/`EstadoFinal`/`Invariante` legibles | 30 min |

**Evidencia:** en el sandbox, `t2 Triaje --administrar--> Tratamiento [edad >= 18]` se lee
exactamente así (sin `null` ni corchetes literales).

---

## 4. Editor de tabla — 1.5 h (B)

| # | Tarea | Tiempo |
|---|---|---|
| 4.1 | Importar `jetbrains.mps.lang.editor.table` en el modelo `editor` | 10 min |
| 4.2 | `HorizontalTable` sobre `Protocolo.transiciones` | 40 min |
| 4.3 | Columnas Origen/Evento/Guarda/Destino/Efectos | 40 min |

**Evidencia:** la tabla se ve editable; añadir una fila crea una `Transicion` real (comprobar en
la vista textual).

**Riesgo:** si la opción de tabla no aparece, el lenguaje no está importado **en ese modelo**.

---

## 5. Constraints (scoping) — 45 min (A)

| # | Tarea | Tiempo |
|---|---|---|
| 5.1 | Scoping de `Transicion.origen`/`destino` | 15 min |
| 5.2 | Scoping de `evento` | 5 min |
| 5.3 | Scoping de `VarRef.variable`/`Efecto.variable` | 15 min |
| 5.4 | Scoping de `Variable.tipo`/`Invariante.estado` | 10 min |

**Evidencia:** con dos protocolos `A` y `B`, el completado de `origen` en `A` **no** muestra
estados de `B`.

---

## 6. Typesystem — 2 h (B)

| # | Tarea | Tiempo |
|---|---|---|
| 6.1 | `InferenceRule` de `VarRef` y `Literal` | 30 min |
| 6.2 | `InferenceRule` de `Comparacion` → BOOLEANO | 20 min |
| 6.3 | `CheckingRule` TS-01 (guarda booleana) | 30 min |
| 6.4 | `SubtypingRule` de `Tipo` | 20 min |
| 6.5 | Utilidad Java `tipoBooleano(node)` | 20 min |

**Evidencia:** `I5` (guarda `[edad]`) marca `TS-01` en el nodo guarda; `V1` no marca nada.

**Riesgo alto:** los operadores `:==`, `:!=`, `:<:` y la forma de `error` cambian entre
versiones. Si algo no compila, consultar `docs/hito2_mps_setup.md` §6 y el autocompletado.

---

## 7. Generator y TextGen — 2 h (C)

| # | Tarea | Tiempo |
|---|---|---|
| 7.1 | `MappingConfiguration` + `RootMappingRule` de `Protocolo` | 40 min |
| 7.2 | Salida JSON con `ClinFlow.json(MpsAdapter::aModelo, node)` | 30 min |
| 7.3 | `ConceptTextGenDeclaration` del informe | 30 min |
| 7.4 | Verificar artefactos en `source_gen/` | 20 min |

**Evidencia:** `Ctrl+F9` produce `protocolo.json` que empieza por `{` y contiene
`"protocolo": "Sepsis"`.

**Riesgo:** si `ClinFlow` no resuelve, falta la dependencia del módulo `clinflow.runtime`.

---

## 8. MpsAdapter — 1 h (C)

| # | Tarea | Tiempo |
|---|---|---|
| 8.1 | Crear la clase en la solución Java del lenguaje | 10 min |
| 8.2 | Traducir estados/transiciones/variables | 30 min |
| 8.3 | Traducir expresiones e invariantes | 20 min |

**Evidencia:** `ClinFlow.analizar(MpsAdapter::aModelo, v1)` devuelve `ok = true` desde un test
de `clinflow.tests`.

**Referencia:** `docs/hito3_razonador.md` §4 tiene el código completo.

---

## 9. Sandbox: V1 + I1–I4 — 1.5 h (A + B)

| # | Tarea | Tiempo |
|---|---|---|
| 9.1 | `V1` según `docs/sandbox/V1.md` | 30 min |
| 9.2 | `I1`–`I4` según sus documentos | 45 min |
| 9.3 | Comprobar diagnósticos contra `expected_outputs.md` | 15 min |

**Evidencia:** la tabla de `docs/sandbox/expected_outputs.md` coincide exactamente: `CF-004`,
`CF-001`, `CF-003` + testigo, `CF-002`.

---

## 10. Pruebas MPS — 1.5 h (B + C)

| # | Tarea | Tiempo |
|---|---|---|
| 10.1 | Crear `SandboxCfTest` (`docs/mps_tests_skeleton.md`) | 40 min |
| 10.2 | Resolver la referencia a los nodos del sandbox | 30 min |
| 10.3 | `SandboxTypesystemTest` (TS-01) | 20 min |

**Evidencia:** los 5 tests de `CF-00x` pasan; `I5` falla como se espera.

**Riesgo:** `@TestCase`/`checkForErrors` varían por versión. Si no se resuelven en 30 min,
dejarlo documentado como verificación manual y seguir: el valor está en el razonador, no en la
anotación.

---

## 11. Ensayo y grabación — 3 h (los tres)

| # | Tarea | Tiempo |
|---|---|---|
| 11.1 | Ensayo completo sin grabar | 45 min |
| 11.2 | Ajuste de tiempos por tramo | 15 min |
| 11.3 | Tres tomas (completa + demo + cierre) | 1 h |
| 11.4 | Revisión de audio y exportación | 1 h |

**Evidencia:** MP4 de 12:00–15:00 con `CF-003` y su testigo visibles.

---

## Orden crítico (no paralelizar)

```
Structure ──► Editor ──► Sandbox ──► MpsAdapter ──► Tests MPS
    │                        ▲
    └──► Constraints ────────┘
    └──► Typesystem ─────────┘
```

`MpsAdapter` no puede empezar hasta que Structure esté cerrado: depende de los nombres
generados por los *links*.

## Definición de terminado (global)

- [ ] `mvn -q -B -f runtime/pom.xml test` → `Tests run: 14, Failures: 0`.
- [ ] `Ctrl+F9` en MPS sin errores.
- [ ] `V1` válido y `I1`–`I4` con su `CF-00x` exacto.
- [ ] `I5` no compila (`TS-01`).
- [ ] `git status --short` limpio (sin `source_gen/`, `classes_gen/`, `test_gen/`).
- [ ] Video de 12:00–15:00 con testigo de `CF-003`.

## Bloqueos conocidos y a quién preguntar

| Bloqueo | Dónde está la respuesta |
|---|---|
| Nombre exacto de celdas de tabla | `docs/hito2_mps_setup.md` §4.2 + autocompletado |
| Operadores del typesystem | `docs/hito2_mps_setup.md` §6 |
| API de `@TestCase` | `docs/mps_tests_skeleton.md` §"Cómo descubrir la API" |
| Formato de salida del generator | `docs/hito2_mps_setup.md` §7 |
| Cálculo de `\|C\|` y complejidad | `docs/hito1_propuesta.md` §5.4 |
