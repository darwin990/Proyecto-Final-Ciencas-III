# Guion del video técnico — ClinFlow

**Duración objetivo:** 13:30 (margen 12:00–15:00)
**Formato:** 1080p, pantalla completa del IDE, voz en off + cámara opcional en las transiciones
**Software:** JetBrains MPS (versión fijada por el equipo), terminal, navegador de archivos
**Regla de oro:** nada se improvisa. Todo lo que aparece en pantalla está preparado y ensayado.

---

## 0. Ficha y reparto

| Integrante | Rol | Aparece en |
|---|---|---|
| **A** | Structure + Constraints | 0:00–1:30 · 3:00–4:20 · 12:00–12:45 |
| **B** | Editor + Typesystem | 1:30–2:20 · 4:20–5:40 · 12:45–13:20 |
| **C** | Razonador + Generator + Pruebas | 2:20–3:00 · 5:40–7:00 · 7:00–12:00 · 13:20–14:30 |

---

## 1. Estructura obligatoria

| Minutos | Sección | Contenido |
|---|---|---|
| 0:00–3:00 | Planteamiento y teoría | Dominio, pregunta de investigación, relación entre componentes de MPS y Teoría de la Computación (AST, gramáticas, lógica/autómatas). |
| 3:00–7:00 | Arquitectura en MPS | Recorrido por Structure, proyecciones del Editor, reglas de Typesystem y lógica interna del razonador. |
| 7:00–12:00 | Demostración en vivo (Sandbox) | Creación/edición en tiempo real de un caso de estudio; detección de inconsistencias, inferencias y generación de salida. |
| 12:00–15:00 | Análisis crítico y conclusiones | Complejidad computacional del razonador, limitaciones encontradas y trabajo futuro. |

---

## 2. Preparación antes de grabar (checklist)

- [ ] MPS abierto con el proyecto `mps/` y `Build → Rebuild Project` ya ejecutado (en verde).
- [ ] Pestañas abiertas en este orden: `V1`, `I1`, `I2`, `I3`, `I4`, `Structure/Protocolo`,
      `Editor/Protocolo`, `Constraints`, `Typesystem`.
- [ ] Terminal en `runtime/` con `mvn test` ya ejecutado una vez (dependencias descargadas).
- [ ] Fuente del editor a 16–18 pt; tema claro (se ve mejor en video).
- [ ] Notificaciones del sistema desactivadas; barra de tareas limpia.
- [ ] `guion_video.md` visible en un segundo monitor o impreso.
- [ ] Micrófono probado; una toma de 20 s de prueba antes de la definitiva.

**Modelos que se van a mostrar (todos ya creados):**

| Modelo | Qué contiene | Diagnóstico esperado |
|---|---|---|
| `V1` | Sepsis válido, 5 estados, guardas por edad | ninguno |
| `I1` | Estado `Rehabilitacion` sin entrada | `CF-004` |
| `I2` | `Observacion` sin salida y no final | `CF-001` |
| `I3` | Invariante de alergia violado | `CF-003` + testigo |
| `I4` | Dos transiciones para el evento `evaluar` | `CF-002` |

---

## 3. Guion detallado

### 3.1 Planteamiento y teoría — 0:00–3:00

#### 0:00–0:40 · Apertura (A)

**En pantalla:** diapositiva 1 — título, nombres, dominio en una línea.

**Qué decir (literal):**
> "Un protocolo asistencial dice qué hacer con un paciente en cada momento. Hoy se escribe en
> prosa y se descubre que está mal cuando ya se aplicó. Nuestro proyecto construye un lenguaje
> específico de dominio, ClinFlow, y un razonador que demuestra propiedades sobre el protocolo
> **antes** de ejecutarlo."

#### 0:40–1:30 · Problema y justificación (A)

**Puntos clave:**
1. Tres defectos de la especificación en prosa: no verificable, errores tardíos, herramientas
   generales que no razonan.
2. Por qué un DSL y no código general: notación del dominio + validación estática.
3. Por qué hace falta un razonador: la propiedad es sobre **todos** los caminos, no sobre el
   ejemplo que el autor tenía en mente.

**En pantalla:** diapositiva 2 — los tres defectos y un ejemplo de deadlock real.

#### 1:30–2:20 · Pregunta de investigación (B)

**Qué decir (literal):**
> "La pregunta es: ¿qué restricciones debe imponer el lenguaje para que verificar
> alcanzabilidad, deadlocks e invariantes sea **decidible y completo**, sin perder
> expresividad útil? Nuestra hipótesis: si el contexto clínico es finito, el protocolo es un
> autómata finito y todo se decide recorriendo su grafo de configuraciones."

**En pantalla:** diapositiva 3 — pregunta e hipótesis, con la tupla
`P = (S, s₀, F, Ev, T, C, γ, δ, Φ)`.

#### 2:20–3:00 · Teoría: por qué es decidible (C)

**Puntos clave:**
1. `|Q| = |S| · |C|` es finito ⇒ BFS termina.
2. BFS sobre el grafo de configuraciones = clausura reflexiva-transitiva de la relación de paso.
3. Si `C` fuera `ℕᵏ` (dosis acumulada), sería una máquina de contadores y la alcanzabilidad
   sería **indecidible** (Minsky, 1967). Esa es la razón formal de la restricción.

**En pantalla:** diapositiva 4 — grafo `S × C` y la frontera decidible/indecidible.

**Transición:** "Veamos cómo se materializa esto en MPS."

---

### 3.2 Arquitectura en MPS — 3:00–7:00

#### 3:00–4:20 · Structure y Constraints (A)

**En pantalla:** `Structure/Protocolo` en el editor de estructura.

**Recorrido (no leer todo, señalar):**
- `Protocolo` como raíz con 5 *links*; cardinalidades `[1]`, `[1..n]`, `[0..1]`.
- Herencia: `Estado` → `EstadoInicial`, `EstadoFinal`.
- Interfaz `Expr` implementada por `VarRef`, `Literal`, `Comparacion`.
- `Invariante.estado[0..1]`: invariante con alcance.

**Qué decir (literal):**
> "Esto es la gramática abstracta: define qué árboles son válidos. La interfaz `Expr` es
> deliberadamente abierta: mañana añadimos `And` o `Not` sin tocar el resto del metamodelo."

**En pantalla:** cambiar a `Constraints`.

**Qué decir:**
> "Las referencias no son globales. `Transicion.origen` solo puede apuntar a estados del mismo
> protocolo, porque el *scope* es `ancestors<Protocolo>.descendants<Estado>`. Eso es una
> gramática sensible al contexto: la validez de un nodo depende de su entorno."

**Acción en vivo:** abrir el completado de `origen` y mostrar que **solo** aparecen los estados
de ese protocolo.

#### 4:20–5:40 · Editor y Typesystem (B)

**En pantalla:** `V1` en proyección textual.

**Qué decir:**
> "La misma gramática abstracta tiene dos proyecciones. Esta es la textual: se lee como un
> protocolo. Y esta es la tabla de transiciones, generada con el lenguaje de tablas de MPS."

**Acción:** cambiar a la vista de tabla (`HorizontalTable`) y volver.

**En pantalla:** abrir `I5` (guarda `[edad]`, un entero usado como booleano).

**Qué decir:**
> "El typesystem es un sistema de tipos en el sentido formal. La regla de inferencia calcula
> `Γ ⊢ edad : ENTERO`; la regla de comprobación exige `BOOLEANO` en la guarda. El error
> aparece **mientras se escribe**, no al ejecutar."

**Acción:** `Ctrl+F9` / rebuild y señalar el mensaje `TS-01` subrayado en rojo.

#### 5:40–7:00 · Razonador: arquitectura y algoritmos (C)

**En pantalla:** diagrama de arquitectura (`docs/hito3_razonador.md` §1).

**Qué decir (literal):**
> "El razonador no depende de MPS. Un adaptador traduce el modelo a records inmutables y el
> análisis corre en Java puro. Eso nos da dos cosas: pruebas en segundos y un razonador
> reutilizable fuera del IDE."

**Puntos clave:**
1. BFS sobre `S × C` para **todos** los contextos iniciales.
2. Cuatro diagnósticos: `CF-001` deadlock, `CF-002` conflicto, `CF-003` invariante, `CF-004`
   inalcanzable.
3. El testigo: no dice "puede fallar", exhibe el camino.

**Transición:** "Vamos a romperlo en vivo."

---

### 3.3 Demostración en vivo — 7:00–12:00

> **Regla:** cada paso tiene una acción, un resultado esperado y una frase. Si algo no sale en
> 5 segundos, se pasa a la pestaña preparada y se sigue (ver plan B).

#### 7:00–7:40 · Caso válido (C)

**Acción:** abrir `V1`, mostrar el diagrama PlantUML generado (`protocolo.puml`).
**Resultado:** 5 estados, 4 transiciones, 2 finales.
**Frase:** "Este protocolo es válido: ningún estado queda sin salida y ningún invariante se
viola para ningún perfil de edad del dominio."

#### 7:40–8:30 · Edición en vivo: estado inalcanzable (C)

**Acción:** en `V1`, añadir un estado `Rehabilitacion` y **no** conectarlo.
**Acción:** `Rebuild` → ejecutar el analizador.
**Resultado esperado:** `CF-004: Estado inalcanzable: "Rehabilitacion"`.
**Frase:** "El lenguaje lo acepta sintácticamente; el razonador demuestra que es inalcanzable."

#### 8:30–9:10 · Deadlock (C)

**Acción:** abrir `I2` (pestaña preparada).
**Resultado:** `CF-001: Deadlock: "B" no es final y no tiene transiciones habilitadas`.
**Frase:** "Un estado intermedio sin salida es un paciente abandonado por el protocolo."

#### 9:10–9:50 · No determinismo (C)

**Acción:** abrir `I4`.
**Resultado:** `CF-002: Conflicto: 2 transiciones habilitadas para el evento "evaluar"`.
**Frase:** "El mismo evento puede disparar dos caminos: el protocolo es ambiguo. Eso no lo
detecta ningún diagrama de flujo."

#### 9:50–10:50 · Invariante + testigo (C, con intervención de A)

**Acción:** abrir `I3`, ejecutar el analizador.
**Resultado:** `CF-003` + testigo:
```
Ingreso
--evaluar--> Triaje
--administrar--> Tratamiento
```
**Frase (C):** "No dice 'podría fallar'. Devuelve el camino mínimo que viola la regla de
seguridad."
**Intervención (A):** "Y el invariante está acotado al estado `Tratamiento` con la referencia
`estado[0..1]`; si fuera global, el diagnóstico sería otro."

#### 10:50–11:30 · Corrección y generación (C)

**Acción:** en `I3`, añadir la guarda `alergia != "PENICILINA"` a `t2`.
**Resultado:** 0 diagnósticos.
**Acción:** mostrar `informe.md` y `protocolo.json` generados.
**Frase:** "El mismo modelo produce el diagrama, el JSON para el backend y el informe con las
deducciones."

#### 11:30–12:00 · Pruebas automatizadas (C)

**Acción:** terminal, `mvn test`.
**Resultado:** `Tests run: 14, Failures: 0, Errors: 0`.
**Frase:** "Catorce pruebas cubren las cuatro propiedades, boa-formación, no determinismo tri-valorado, el contrato de adaptación y los
generadores. El caso `efectos`
es el importante: demuestra que el razonador no da falsos positivos cuando el contexto
evoluciona."

---

### 3.4 Análisis crítico y conclusiones — 12:00–15:00

#### 12:00–12:45 · Complejidad (A)

**Puntos clave:**
1. `O(|C| · (|S| + |T|))` tiempo, `O(|S| · |C|)` espacio.
2. `|C| = Π |Dᵢ|`: **exponencial** en el número de variables. 5 variables de 10 valores =
   100 000 configuraciones.
3. Mitigación: tope de 200 000 + `CF-010`; no es una solución, es un límite honesto.
4. Comparación: si `C` fuera infinito, la alcanzabilidad sería indecidible.

**Frase:** "Nuestro razonador es lineal en el grafo, pero el grafo es exponencial en el modelo.
Ese es el precio exacto de la decidibilidad."

#### 12:45–13:20 · Limitaciones (B)

**Puntos clave:**
1. La abstracción depende de `Tipo.valores`: si falta un umbral, el análisis es insonoro
   (por eso TS-08 avisa).
2. Sin concurrencia entre pacientes (redes de Petri ⇒ indecidible en general).
3. Sin tiempo real (autómatas temporizados).
4. Invariantes sin cuantificadores.
5. La garantía es **relativa al modelo**, no a la realidad clínica.

#### 13:20–14:20 · Conclusiones y trabajo futuro (C)

**Qué decir (literal):**
> "Cumplimos el objetivo: un DSL pequeño, quince conceptos, con un razonador que es sólido y
> completo respecto del modelo. La contribución no es la cantidad de conceptos, es que cada
> propiedad que afirmamos tiene una demostración y un testigo."

**Trabajo futuro (una frase cada uno):**
- variables con aritmética → *bounded model checking*;
- concurrencia → redes de Petri con abstracción;
- tiempo → autómatas temporizados;
- invariantes con cuantificadores → LTL y *model checking* explícito.

#### 14:20–14:45 · Cierre (los tres)

**Frase final:** "ClinFlow: un lenguaje que no solo describe protocolos, sino que **demuestra**
que son seguros."

---

## 4. Plan B (grabación sin sustos)

| Riesgo | Mitigación |
|---|---|
| MPS tarda en reconstruir | `Rebuild` ejecutado antes de grabar; si falla, cambiar a la pestaña ya generada |
| El completado no muestra lo esperado | mostrar el `.gif`/captura pregrabada del *scoping* |
| `mvn test` falla por red | ejecutar antes; mostrar la salida real guardada en `runtime/target/surefire-reports/` |
| Se cae el IDE | tener `informe.md` y `protocolo.puml` abiertos en el explorador de archivos |
| Se excede el tiempo | recortar 9:10–9:50 (conflicto) y 11:30–12:00 (tests); el resto es obligatorio |

---

## 5. Errores que hay que evitar

- **No leer diapositivas.** Las diapositivas tienen 5 líneas como máximo; el texto está aquí.
- **No escribir un modelo desde cero.** Se edita `V1` y se abren `I1`–`I4` preparados.
- **No decir "creo que" ni "debería".** Cada afirmación se respalda con la pantalla.
- **No saltarse el testigo.** Es la evidencia más fuerte del video: 9:50–10:50.
- **No cerrar sin la frase de complejidad.** Es el criterio de "profundidad lógica" del curso.

---

## 6. Checklist de grabación

### 6.1 Formato técnico

- [ ] **1080p** (1920×1080), 30 fps, H.264.
- [ ] **Micrófono** dedicado o diadema; prueba de 20 s y escucha antes de la toma buena.
- [ ] Audio a 48 kHz, sin clipping; nivel medio entre −18 y −12 dB.
- [ ] Fuente del editor a 16–18 pt; zoom del sistema al 100 %.
- [ ] Notificaciones, Slack, correo y actualizaciones **desactivadas**.
- [ ] Fondo sin ventanas personales; barra de tareas limpia.

### 6.2 Material en pantalla

- [ ] `V1` abierto y en verde.
- [ ] `I1`, `I2`, `I3`, `I4` en pestañas, ya creados (no se escriben desde cero).
- [ ] `I3` con el invariante `I1` visible.
- [ ] Terminal en `runtime/` con `mvn test` ya ejecutado una vez.
- [ ] `informe.md` y `protocolo.puml` generados y localizables.

### 6.3 Tomas obligatorias

- [ ] **Toma 1 — completa** (13:30). Es la que se entrega.
- [ ] **Toma 2 — solo demo** (7:00–12:00). Respaldo si la toma 1 falla en el medio.
- [ ] **Toma 3 — solo cierre** (12:00–14:45). Respaldo si se acaba el tiempo.
- [ ] **Captura de seguridad** del diagnóstico `CF-003` con su testigo, en imagen fija.

### 6.4 Contenido irrenunciable

- [ ] **`CF-003` mostrado con el testigo completo** (`Ingreso → Triaje → Tratamiento`).
      Es la evidencia más fuerte del video: no se recorta ni se resume.
- [ ] La frase de complejidad (`O(|C|·(|S|+|T|))` y `|C| = Π|Dᵢ|`) dicha en voz alta.
- [ ] La frontera decidible/indecidible (contexto finito vs. máquina de contadores).
- [ ] `mvn test` en pantalla con `Tests run: 14, Failures: 0`.

### 6.5 Tiempo por tramo (objetivo vs. límite)

| Tramo | Objetivo | Límite | Si se pasa |
|---|---|---|---|
| 0:00–3:00 Planteamiento | 2:50 | 3:10 | recortar el ejemplo de deadlock real |
| 3:00–7:00 Arquitectura | 3:40 | 4:10 | recortar el recorrido de Structure |
| 7:00–12:00 Demo | 4:40 | 5:00 | recortar 9:10–9:50 (conflicto) |
| 12:00–15:00 Cierre | 2:30 | 2:50 | recortar trabajo futuro a dos frases |

**Regla:** si la suma supera 15:00, se recorta la demo, nunca el cierre ni el testigo.

### 6.6 Post-grabación

- [ ] Revisar que no se vea ninguna ruta con el nombre de usuario.
- [ ] Verificar audio en los primeros y últimos 10 s.
- [ ] Exportar a MP4 y comprobar duración exacta.
- [ ] Subir y reproducir en streaming antes de entregar.
