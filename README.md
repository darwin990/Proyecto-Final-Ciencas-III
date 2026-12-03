# ClinFlow — DSL de protocolos asistenciales con razonador formal


## Autores

- **Julián Olaya** — código 20181020070 
- **Néstor Alejandro Morales Martínez** — código 20212020065 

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
├─ Clinflow.zip                # snapshot de respaldo (no es fuente)
├─ guion_video.md              # guion del video técnico (12–15 min)
├─ docs/
│  ├─ MPS_REAL_STATUS.md       # estado REAL del proyecto MPS + verificacion
│  ├─ hito1_propuesta.md
│  ├─ hito2_mps.md
│  ├─ hito3_razonador.md
│  └─ ...
├─ mps/ClinFlow/               # proyecto MPS REAL (JetBrains MPS 2026.2)
│  ├─ .mps/                    # modules.xml + estado local (workspace.xml ignorado)
│  ├─ languages/ClinFlow/      # módulo Language "ClinFlow"
│  └─ solutions/clinflow.sandbox/ + solutions/clinflow.tests/
└─ runtime/                    # librería Java del razonador (Maven, verificada)
```

> `mps/` se versiona completo **excepto** lo que excluye `.gitignore`.
> Nunca commitees `source_gen/`, `classes_gen/`, `test_gen/`, `**/.mps/workspace.xml`.
> `*.mps`, `*.mpsr`, `*.msd` y `lib/*.jar` SÍ son fuente.

## Puesta en marcha (proyecto MPS ya existente)

1. Instala **JetBrains MPS 2026.2** (la versión usada por el proyecto).
2. `File → Open Project` y elige `mps/ClinFlow`.   *(No hay que crear nada.)*
3. `Build → Rebuild Project`; verifica que `source_gen/` y `classes_gen/` aparecen **ignorados**
   por `git status`.
4. Abre `solutions/clinflow.sandbox`.
5. Detalle honesto del estado real (qué está implementado, qué falta, discrepancias):
   **`docs/MPS_REAL_STATUS.md`**.

**Estado real (no hipotético):** Structure (15 conceptos) completa; Editor parcial;
**Constraints, Typesystem y Behavior vacíos**; Generator stub; sandbox incompleto.
El razonador funciona como biblioteca Java verificada (`mvn test`, 14 tests).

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

## Autores

- **Julián Olaya** — código 20181020070 
- **Néstor Alejandro Morales Martínez** — código 20212020065 
