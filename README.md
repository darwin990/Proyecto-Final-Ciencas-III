# ClinFlow — DSL de protocolos asistenciales con razonador formal

Proyecto de Teoría de la Computación: un DSL implementado en **JetBrains MPS** para
especificar protocolos asistenciales (flujos de estados con guardas e invariantes) y un
**razonador** que demuestra propiedades sobre el modelo: alcanzabilidad, *deadlocks*,
no determinismo y violación de invariantes de seguridad.

## Por qué este dominio

Un protocolo asistencial es, formalmente, un **autómata finito con guardas sobre un
contexto finito**. Eso permite que el razonador no sea heurístico: es un recorrido en
anchura sobre el grafo de configuraciones, con garantía de **solidez y completitud**
respecto del modelo. Ver `docs/hito1_propuesta.md` §5.

## Estructura del repositorio

```
.
├─ .gitignore                  # artefactos MPS + estado local del IDE
├─ README.md
├─ guion_video.md              # guion del video técnico (12–15 min)
├─ docs/
│  ├─ hito1_propuesta.md       # problema, pregunta, gramática abstracta, semántica formal
│  ├─ hito2_mps.md             # Structure, Editor, Constraints, Typesystem, Sandbox
│  └─ hito3_razonador.md       # algoritmos, Generator/TextGen, pruebas
└─ mps/                        # proyecto MPS (se crea desde el IDE, ver abajo)
   ├─ languages/clinflow/      # el lenguaje
   ├─ solutions/clinflow.sandbox/   # modelos válidos e inválidos
   └─ solutions/clinflow.runtime/   # librería Java del razonador
```

> `mps/` se versiona completo **excepto** lo que excluye `.gitignore`.
> Nunca commitees `source_gen/`, `classes_gen/` ni `test_gen/`.

## Puesta en marcha

1. Instala **JetBrains MPS** (usa la misma versión en todo el equipo; fija la versión en
   el README del repo cuando la elijas).
2. `File → New Project` → *Empty project* dentro de `mps/`.
3. `File → New → Language` con nombre `clinflow` (namespace `clinflow`).
4. Crea la solución `clinflow.runtime` (Java) y la solución `clinflow.sandbox`.
5. Importa el lenguaje `clinflow` en `clinflow.sandbox` (`Model Properties → Used Languages`).
6. Genera con `Build → Rebuild Project` y verifica que `source_gen/` aparece **ignorado**
   por `git status`.

## Repositorio Git

```bash
git init -b main
git add -A
git commit -m "chore: estructura inicial del proyecto"
```

## Orden de lectura

1. `docs/hito1_propuesta.md` — qué se demuestra y por qué es decidible.
2. `docs/hito2_mps.md` — cómo se construye el lenguaje (con snippets).
3. `docs/hito3_razonador.md` — los algoritmos y las pruebas.
4. `guion_video.md` — qué decir y qué mostrar en cada minuto.
