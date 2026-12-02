# Hito 3 — Demostración (secuencia corta, verificable)

Ejecuta en orden. **No se afirma `Ctrl+F9` GUI**; verificado **headless**. No `jetbrains.mps.lang.test`. No inventa otros comandos.

## 1. Abrir MPS + proyecto
`File → Open Project → mps/ClinFlow` (MPS 2026.2). No `New Project`. No reconstruir desde cero. Backup.

## 2. Mostrar conceptos (Structure)
`ClinFlow` → `ClinFlow.structure`. **15 conceptos.** `Protocolo`,`Estado`,`EstadoInicial`,`EstadoFinal`,`Transicion`,`Evento`,`ContextoClinico`,`Variable`,`Tipo`,`Expr`,`Literal`,`VarRef`,`Comparacion`,`Efecto`,`Invariante`. `evento→Evento`. `EstadoFinal` no `resultado`. `Efecto.valor:Literal`. No `.mps` inventado.

## 3. Editor de Estado
`ClinFlow.editor`. **`ConceptEditorDeclaration for Estado`** (`name`, `CellModel_Property`). **`<generate>` verificado; `Estado_Editor` compilado.** `Transicion`/`Protocolo` parcial. No capturas falsas.

## 4. Reconstrucción headless
```powershell
powershell -File scripts\mps-rebuild.ps1
```
**`BUILD SUCCESSFUL`.** (`mps/ClinFlow/build.mps.xml`,`<generate>`.) `classes_gen`/`source_gen` ignorados. 

## 5. Pruebas Java
```bash
mvn -q -B -f runtime/pom.xml test
```
**`Tests run: 14, Failures: 0, Errors: 0`.** No `jetbrains.mps.lang.test`. 

## 6. Caso válido
`docs/sandbox/V1.md` + `Fixtures.valido` (`Sepsis`). `ok=true`, 0 diag, `|C|=4`,14. No reclamar `.mps`. 

## 7. Caso inválido detectado por runtime
`docs/sandbox/I3.md` + `Fixtures.invarianteViolado`. `CF-003`+testigo `Ingreso→evaluar→Triaje→administrar→Tratamiento`. Otros `CF-001`,`CF-002`,`CF-004`,`CF-000`,`CF-020..27`. **No** reclamar MPS `Constraints`/`Typesystem`. 

## 8. Salidas JSON/PlantUML
`clinflow.runtime.Generador`: `json`,`plantUml`,`informe`. **Generator MPS incompleto.** No confundir. Ejemplo `@startuml ... [edad >= 18]`. 

## Fallback
`mvn test` + `docs/ENTREGA_AUDITORIA.md` + `docs/sandbox`; no afirmar lo no ejecutado. Ver `entrega/Hito3_Guion_Video.md`,`docs/GUIA_PRUEBAS_MPS.md`.
