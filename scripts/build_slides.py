from pptx import Presentation
from pptx.util import Pt, Inches
from pptx.dml.color import RGBColor

ACCENT = RGBColor(0x1F, 0x3A, 0x5F)
INK = RGBColor(0x1A, 0x1A, 0x1A)

slides = [
    ("ClinFlow", "DSL de protocolos asistenciales con razonador formal\nJetBrains MPS 2026.2 · Julián Olaya (20181020070) · Néstor Alejandro Morales Martínez (20212020065)"),
    ("Problema", "Protocolos en prosa/genérico. Transiciones inválidas · referencias inconsistentes · estados inaccesibles · bloqueos · no determinismo · invariantes violadas. No razonan sobre todos los caminos."),
    ("Justificación del DSL", "Sintaxis específica del dominio: más comprensible + verificable. Autómata finito + guardas sobre contexto finito. (MPS-nativo parcial; runtime verificado.)"),
    ("Pregunta de investigación y objetivos", "¿Cómo un DSL de autómatas finitos + contexto finito facilita detectar inalcanzables, bloqueos, conflictos e invariantes con solidez? · Objetivo general + 5 específicos · no reclamar lo no verificado."),
    ("Arquitectura", "MPS ClinFlow (Structure/Editor/Constraints/Typesystem/Generator/Sandbox, estado real)\n+ runtime Java (AdaptadorProtocolo → Analizador → Resultado → Generador). MpsAdapter pendiente."),
    ("Gramática abstracta", "15 conceptos: Protocolo·Estado·EstadoInicial·EstadoFinal·Transicion·Evento·ContextoClinico·Variable·Tipo·Expr·Literal·VarRef·Comparacion·Efecto·Invariante. evento→Evento."),
    ("Modelo formal", "P=(S,s₀,F,Ev,T,C,γ,δ,Φ); C finito =ΠDᵢ; (s,c); (s,c)--e-->(s',δ(c)); S×C; |Q|=|S|·|C|; decidible. φ invariante."),
    ("Razonador", "Analizador BFS · Evaluador tri-valorado · WellFormedness · DeterminismAnalyzer · Generador. P=… No inventa certeza."),
    ("Alcanzabilidad (BFS)", "Reach desde (s₀,c₀) ∀c₀∈C; padres→testigo mínimo. CF-004 inalcanzable. O(|C|·(|S|+|T|)); O(|S|·|C|); CF-010."),
    ("Detección de errores", "CF-001 deadlock · CF-002 no determinismo · CF-003 invariante+testigo · CF-004 · CF-000 · CF-020..CF-027. (No MPS-nativo.)"),
    ("Pruebas y resultados", "mvn test → Tests run: 14, Failures: 0 · BUILD SUCCESSFUL (headless) · 3 válidos + 3 inválidos · XML sin pendentes. No jetbrains.mps.lang.test."),
    ("Demostración", "Open mps/ClinFlow → scripts/mps-rebuild.ps1 → mvn test → V1 → I3 CF-003+testigo → JSON/PlantUML. No improvisar."),
    ("Limitaciones y trabajo futuro", "Explosión |C|·CF-010 · sin ℕᵏ/concurrencia/tiempo · Constraints/Typesystem MPS · Sandbox · MpsAdapter · MPS-tests · Generator MPS. Solidez relativa."),
    ("Conclusiones", "DSL + razonador sólido/completo respecto del modelo. 15 conceptos. Rebuild + 14 tests verdes. Honesto sobre lo pendiente."),
]


def style(tf, size, color, bold=False):
    for p in tf.paragraphs:
        for r in p.runs:
            r.font.size = Pt(size); r.font.color.rgb = color; r.font.bold = bold
            r.font.name = "Segoe UI"


prs = Presentation()
prs.slide_width = Inches(13.333); prs.slide_height = Inches(7.5)

for i, (title, body) in enumerate(slides):
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    tb = slide.shapes.add_textbox(Inches(0.5), Inches(0.4), Inches(12.3), Inches(1.1))
    tb.text_frame.text = title
    style(tb.text_frame, 28, ACCENT, True)
    bb = slide.shapes.add_textbox(Inches(0.5), Inches(1.7), Inches(12.3), Inches(5.2))
    bb.text_frame.word_wrap = True
    for j, line in enumerate(body.split("\n")):
        p = bb.text_frame.paragraphs[0] if j == 0 else bb.text_frame.add_paragraph()
        p.text = line
    style(bb.text_frame, 18, INK)

prs.save("entrega/ClinFlow_Sustentacion.pptx")
print("slides:", len(prs.slides))
