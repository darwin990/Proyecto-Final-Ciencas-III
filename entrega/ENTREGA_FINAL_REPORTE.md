# Informe final de ejecución — entrega académica ClinFlow

## Archivos creados (entrega/)

- `Hito1_Propuesta_ClinFlow.md`, `Hito1_Propuesta_ClinFlow.pdf` (**2 páginas ≤4**)
- `Hito2_Informe_Prototipo.md/.pdf`, `Hito2_Casos_Prueba.md/.pdf`, `Hito2_Estado_Componentes.md/.pdf`
- `Hito3_Informe_Razonador.md/.pdf`, `Hito3_Guion_Video.md/.pdf`, `Hito3_Demostracion.md/.pdf`
- `ClinFlow_Sustentacion.pptx` (**14 diapositivas**, reabre OK), `ClinFlow_Sustentacion.pdf`
- `ESTADO_FINAL_CLINFLOW.md/.pdf`
- `docs/ENTREGA_AUDITORIA.md`, `scripts/build_slides.py`. Funcionales sin tocar (`mps`,`runtime`,`docs`...). Backup.

## PDFs

- Hito1: **2** páginas (límite 4). Hito2×3, Hito3×3, ESTADO, sustentación-PDF: generados; `pdfinfo` OK. **PPTX→PDF no convertido (sin LibreOffice):** `ClinFlow_Sustentacion.pdf` es PDF limpio aparte, **no** es rendición del `.pptx`. MiKTeX `xelatex`+`pandoc`. 

## PPTX

`ClinFlow_Sustentacion.pptx` **14**, `python-pptx`, `reopen slides=14`, 18/28pt, sin capturas MPS, diagramas propios. **No** `ClinFlow_Sustentacion.pdf` desde PPTX. 

## Pruebas ejecutadas

`scripts/mps-rebuild.ps1` **BUILD SUCCESSFUL**; `mvn -q -B -f runtime/pom.xml test` **`Tests run: 14, Failures: 0`**; `.mps` XML; `pdfinfo/pdftotext`; reopen PPTX. **No** `jetbrains.mps.lang.test`. 

## Real vs pendiente

**Real:** MPS `ClinFlow`,15,Structure; Editor `Estado` verificado + parcial; `evento→Evento`; rebuild; runtime verificado; `Generador`; `docs/sandbox`. **No:** Constraints/Typesystem MPS,`ClinFlowDemo`,`MpsAdapter`,integración,Generator MPS,MPS-tests,capturas. `docs/ENTREGA_AUDITORIA.md`. 

## Campos a completar

`[COMPLETAR POR EL EQUIPO]`,`[Integrante 1..4]`,`[NO VERIFICADO]`,`[PENDIENTE DE IMPLEMENTACIÓN]`. Nombres reales. 

## Rutas

`entrega/Hito1_...`, `entrega/Hito2_...`, `entrega/Hito3_...`, `entrega/ClinFlow_Sustentacion.{pptx,pdf}`, `entrega/ESTADO_FINAL_CLINFLOW.*`, `docs/ENTREGA_AUDITORIA.md`.

## Publicación

Rama `main`; `git add entrega docs/ENTREGA_AUDITORIA.md scripts/build_slides.py`; commit `docs: agregar entregables academicos de ClinFlow`; `git push origin main`. No `--force`, no `reset --hard`, no eliminar, no credenciales, no `Clinflow.zip`. **No** `mps/Project`, no artefactos. Resultado push en salida de comando / informe.
