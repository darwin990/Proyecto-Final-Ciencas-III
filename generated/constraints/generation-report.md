# Generation report — ClinFlow.constraints

**Não se modificou `ClinFlow.structure.mps`, `ClinFlow.editor.mps`, nem o original `ClinFlow.constraints.mps`.** Backup em `backups/pre-constraints/`. `MPS 2026.2`, `build.number=MPS-262.11879.701`.

## Arquivos
- `generated/constraints/ClinFlow.constraints.mps`
- `generated/constraints/generation-report.md`
- `generated/constraints/validation-report.md`

## O que se descobriu (realidade MPS 2026.2, não inventado)
**O `ClinFlow.constraints.mps` original NÃO está vazio.** Já contém:
- modelo `r:5e9cc10c-4865-470b-958b-0f5e0ffe26d6(ClinFlow.constraints)`, `persistence v9`;
- `languages` `jetbrains.mps.lang.constraints`(`3f4bc5f5...`)+`baseLanguage`+`constraints.rules.kinds`+`context.defs`+`constraints.msg.specification`+`constraints.rules.skeleton`+`rulesAndMessages`+`sharedConcepts`+`context`+`messages`,`devkit jetbrains.mps.devkit.aspect.constraints`, `import nc98→ClinFlow.structure`;
- `<node concept="1M2fIO" id="7jSNS0UiW2">` = **`ConceptConstraints`** (`id 1213093968558`, `ref concept` role `1M2myG`, `child property` `1MhHOB`) `to nc98:3YNif6y0z$Z resolve=Tipo`;
- `<node concept="EnEH3" id="7jSNS0UiWF" role="1MhHOB">` = **`NodePropertyConstraint`** (`id 1147467115080`, `ref applicableProperty` `EomxK`, `child propertyValidator` `QCWH9`) `to nc98:3YNif6y0z_l resolve=valores`;
- `<node concept="QB0g5" id="7jSNS0UiZG" role="QCWH9">` = **`ConstraintFunction_PropertyValidator`** (`id 1212096972063`, `child body` `2VODD2`); `<node concept="3clFbS" role="2VODD2">` **`StatementList` (vazio)**; `jetbrains.mps.baseLanguage` `ConceptFunction`,`StatementList`.
**Conceito real = `NodePropertyConstraint`, NÃO `NodeProperty`.** `ConceptConstraints`, `referent`→**`NodeReferentConstraint`** (no `ReferentConstraint`/`ScopingRule`). Há **verificação headless** `<generate>`+`scripts/mps-rebuild.ps1`.

## Regras CF-001..CF-006 — classificação honesta (nada inventado)
**CF-001** `Tipo.valores` não-nulo/não-vazio/não-só-espaços: **Esqueleto real presente** (`NodePropertyConstraint`+`ConstraintFunction_PropertyValidator`+`StatementList` **vazio**). `StatementList` vazio = "sempre válido". **NÃO implementado** (corpo baseLanguage não serializado com segurança). 
**CF-002** `Variable.tipo` ref `Tipo` válido: cardinalidade `tipo[1]` + escopo nativo + `nc98`; **não** adiciona constraint explícito. 
**CF-003** `Transicion.origen[1]`+`destino[1]`+`evento[1]`,`evento→Evento`; `guarda[0..1]` **opcional** (`Respeta cardinalidades`); **`guarda` não obrigatória** em Structure. 
**CF-004** `Efecto.variable[1]`,`Efecto.valor[1]:Literal`,`valor` é hijo **`Literal`**, não propriedade. 
**CF-005** `Invariante.expr[1]`; `estado[0..1]`, **`Invariante` sem `descripcion`**; `estado` não obrigatório em Structure. 
**CF-006** referências no `Protocolo`: `nc98`, `ancestors<Protocolo>.descendants<...>` **[verificar com autocompletado]**; não inventa `ReferentConstraint`. 

## Reglas descartadas / motivos
Não se adiciona `ConceptConstraints` extra vazio (não implementa nada); não se inventa baseLanguage `IfStatement`/`ReturnStatement`; não se implementa CF-002..CF-006 serializado; não se toca Structure/Editor.

## Reglas para Typesystem / Razonador (NÃO Constraints)
**Typesystem:** compatibilidade tipos, guarda booleana, invariante booleana, atribuição; `checking/inference/subtyping`. **Unicidade `Estado`/`Variable`/`Evento`, exatamente um `EstadoInicial`, ≥1 `EstadoFinal`, refs a variáveis/eventos:** unicidade/participação **não é Constraints básico; MPS `CheckingRule`/scoping; e/ou runtime `WellFormedness`** `CF-000,CF-020..CF-027`. **Razonador:** `CF-001..CF-004`,`CF-002`,`CF-003`,`CF-010`. `ClinFlow.typesystem` vacío. 

## Dependencias adicionadas
**Nenhuma.** Originais preservadas. 

## IDs
Modelo `ClinFlow.constraints=5e9cc10c-4865-470b-958b-0f5e0ffe26d6`, `ClinFlow.structure=4e6b8c8a-a98c-4ad0-a45c-12af98028639`, `ClinFlow` lang `172cad9c-...`. Conceptos `ConceptConstraints=1213093968558/1M2fIO`,`NodePropertyConstraint=1147467115080/EnEH3`,`ConstraintFunction_PropertyValidator=1212096972063/QB0g5`,`StatementList=1068580123136/3clFbS`,`ConceptFunction=1137021947720`,`nc98`,`1M2myG`,`1MhHOB`,`EomxK`,`QCWH9`,`2VODD2`. ClinFlow `Tipo=3YNif6y0z$Z`,`Tipo.valores=3YNif6y0z_l`,`Variable=3YNif6y0z_w`,`tipo`,`Evento=3YNif6y0zPy`,`Efecto=3YNif6y0zPA`,`Variable...`,`Estado=3YNif6y0$d1`,`EstadoInicial=3YNif6y0$db`,`EstadoFinal=3YNif6y0$de`,`Transicion=3YNif6y0$di`,`origen`,`destino`,`evento→3YNif6y0zPy`,`guarda`,`efectos`,`Efecto.valor→Literal`,`Invariante=3YNif6y0$dC`,`expr`,`estado`,`Protocolo=3YNif6y0$dM`. Não se alterou. Não se inventou. Não se substituiu original.
