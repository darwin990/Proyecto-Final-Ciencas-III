# Salidas esperadas del sandbox

Valores obtenidos ejecutando `Analizador` sobre `Fixtures` (no estimados). La columna
**código** está además aserada por `AnalizadorTest.coberturaDeCodigos`.

| Modelo | Tipo | Contextos | Configuraciones | Código | Nodo | `ok` | Testigo |
|---|---|---|---|---|---|---|---|
| `V1` | válido | 4 | 14 | — | — | `true` | — |
| `I1` | inválido | 1 | 3 | `CF-004` | `Rehabilitacion` | `false` | — |
| `I2` | inválido | 1 | 2 | `CF-001` | `B` | `false` | — |
| `I3` | inválido | 2 | 8 | `CF-003` | `I1` | `false` | `Ingreso → Triaje → Tratamiento` |
| `I4` | inválido | 3 | 9 | `CF-002` | `A` | `false` | — |
| `E1` | válido (test) | 2 | 8 | — | — | `true` | — |

`E1` no es un modelo del sandbox: es el caso de **efectos** de la suite
(`alergia := NINGUNA` desactiva el invariante). Se incluye porque demuestra que el razonador
no produce falsos positivos cuando el contexto evoluciona.

## Traza exacta de `I3`

```
Ingreso
--evaluar--> Triaje
--administrar--> Tratamiento
```

Es el **camino mínimo** desde el estado inicial hasta una configuración que viola `I1`.
Cualquier camino más largo también viola el invariante, pero BFS devuelve el más corto.

## Cómo se obtienen estos números

- `contextos` = `|C|` = producto de los dominios declarados en `Tipo.valores`.
- `configuraciones` = número de configuraciones `(estado, contexto)` extraídas de la cola BFS
  sumando todos los contextos iniciales.
- Un modelo **sin variables** tiene `|C| = 1` (un único contexto vacío).

## Reproducir la tabla

```bash
cd runtime
mvn -q -B test
```

Los códigos `CF-00x` y el testigo de `I3` están aserados por los tests. `contextos` y
`configuraciones` son observables en la salida del analizador; si cambias un dominio en
`Tipo.valores`, **ambos cambian** y la tabla debe actualizarse.

## Advertencia sobre el formato `.mps`

No se entregan ficheros `.mps` generados a mano. Un `.mps` es XML con identidad de nodos,
cabecera de modelo e imports de lenguajes; escribirlo sin el IDE produce proyectos que MPS
rechaza al abrir. Los documentos `V1.md`–`I4.md` son la especificación verificable y la vista
objetivo; la creación real se hace con el editor (ver `docs/hito2_mps_setup.md`).

Alternativa reproducible si se quiere automatizar la carga: un `Action`/`Script` de MPS que
construya los nodos con la API `SModel` **[verificar con autocompletado: la API de creación de
nodos varía entre versiones]**.
