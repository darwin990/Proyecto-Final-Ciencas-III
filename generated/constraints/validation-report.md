# Validation report — ClinFlow.constraints

**Não declarado funciona sem verificar.**

## XML
`generated/constraints/ClinFlow.constraints.mps`:
- XML **válido** (parser, sem erro); `model ref` `ClinFlow.constraints`, `persistence v9`.
- **Sem `<node id>` duplicados** case-sensitive. **Sem `<ref node=X>` pendentes.** `nc98:...`→`ClinFlow.structure` ids válidos (`nc98-bad=0`). **Conceitos reais** (`1M2fIO`,`EnEH3`,`QB0g5`,`3clFbS`; `jetbrains.mps.lang.constraints`,`jetbrains.mps.baseLanguage`). **Dependências originais preservadas**, nada inventado.

## MPS headless (real)
- MPS **2026.2** (`MPS-262.11879.701`). `scripts/mps-rebuild.ps1` / `<generate>`...
- **`<generate>` `BUILD SUCCESSFUL`** no projeto (original intacto + `ClinFlow.constraints.mps`, sem inventado; `ConstraintsAndMessagesRulesPlan` corre, `LangStructurePlan`,`LangTypesystemPlan`,`LangDescriptorPlan`,`textGen`). 
- `ClinFlow.structure`/`ClinFlow.editor` **não tocados**; original `ClinFlow.constraints.mps` **não substituído**; `git checkout` restaurou; `ClinFlow.editor.mps.bak` removido.
- **Ctrl+F9 GUI não executado**; render/edição não verificado sem display.

## Distinguir (obrigatório)
- **XML válido ≠ modelo MPS válido.** Aqui **ambos** verificados (XML + `<generate>` headless), mas **`BUILD SUCCESSFUL` no projeto original**, **não** na versão `generated/` isolada (não injetada). **Não** afirmado que `ClinFlow.constraints` **constraints** foram aplicadas.
- **Constraints `CF-001..CF-006` não implementadas.** `CF-001` só **esqueleto** com `StatementList` **vazio** (não exige não-vazio). Cardinalidade/escopo + runtime. `ClinFlow.typesystem` vacío. 

## Errores encontrados
- Modelo **não** vazio (auditoria inicial imprecisa corrigida). Conceito `NodePropertyConstraint` real (não `NodeProperty`). `Evento→Evento`,`EstadoFinal` sem `resultado`,`Efecto.valor:Literal`,`ContextoClinico.tipo[1]`,`Invariante` sem `descripcion`,`guarda[0..1]`,`estado[0..1]`. `guarda`/`estado` não obrigatórios. 
- Corpo `ConstraintFunction_PropertyValidator` baseLanguage não serializado com segurança. `<generate>` ok **sem** novas restrições. 

## Advertencias
`[verificar com autocompletado]` (smodel `SearchScope`, role `referent`, `ReferentConstraint`, baseLanguage, `NodeReferentConstraint`); CF-001..CF-006 pendentes; Typesystem pendente. 

## Integração original (exacto, NÃO aplicado aqui)
1. Backup. 2. Confirmar `generated/...mps` XML + `nc98`. 3. **Manual MPS:** comparar com `ClinFlow.constraints`; copiar **só** `NodePropertyConstraint`/`ConceptConstraints` verificados (não nada inventado); `Ctrl+F9`; se falha, restaurar `backups/pre-constraints/ClinFlow.constraints.mps`. 4. `powershell -File scripts/mps-rebuild.ps1`. 5. CF-001 corpo + CF-002..CF-006 em IDE. **Não substituir até `BUILD SUCCESSFUL`.**

## Runtime Java
`mvn -q -B -f runtime/pom.xml test` **`Tests run: 14, Failures: 0`** (não tocado). `WellFormedness CF-000,CF-020..CF-027`.
