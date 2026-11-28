package clinflow.runtime;

import clinflow.runtime.Modelo.EstadoM;
import clinflow.runtime.Modelo.ProtocoloM;
import clinflow.runtime.Modelo.TransicionM;

/** Traduccion del modelo ClinFlow a artefactos utiles (JSON, PlantUML, informe Markdown). */
public final class Generador {

    private Generador() {
    }

    public static String json(ProtocoloM p, Analizador.Resultado r) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n  \"protocolo\": \"").append(esc(p.nombre())).append("\",\n");
        sb.append("  \"ok\": ").append(r.ok()).append(",\n");
        sb.append("  \"configuraciones\": ").append(r.configuraciones()).append(",\n");
        sb.append("  \"contextos\": ").append(r.contextos()).append(",\n");

        sb.append("  \"estados\": [");
        for (int i = 0; i < p.estados().size(); i++) {
            EstadoM e = p.estados().get(i);
            sb.append(i == 0 ? "\n" : ",\n")
                    .append("    {\"nombre\": \"").append(esc(e.nombre()))
                    .append("\", \"inicial\": ").append(e.inicial())
                    .append(", \"final\": ").append(e.esFinal()).append("}");
        }
        sb.append("\n  ],\n");

        sb.append("  \"transiciones\": [");
        for (int i = 0; i < p.transiciones().size(); i++) {
            TransicionM t = p.transiciones().get(i);
            sb.append(i == 0 ? "\n" : ",\n")
                    .append("    {\"nombre\": \"").append(esc(t.nombre()))
                    .append("\", \"origen\": \"").append(esc(t.origen()))
                    .append("\", \"evento\": \"").append(esc(t.evento()))
                    .append("\", \"destino\": \"").append(esc(t.destino()))
                    .append("\", \"guarda\": \"").append(esc(Evaluador.aTexto(t.guarda()))).append("\"}");
        }
        sb.append("\n  ],\n");

        sb.append("  \"diagnosticos\": [");
        for (int i = 0; i < r.diagnosticos().size(); i++) {
            Analizador.Diagnostico d = r.diagnosticos().get(i);
            sb.append(i == 0 ? "\n" : ",\n")
                    .append("    {\"severidad\": \"").append(d.severidad())
                    .append("\", \"codigo\": \"").append(d.codigo())
                    .append("\", \"mensaje\": \"").append(esc(d.mensaje())).append("\"}");
        }
        sb.append("\n  ]\n}\n");
        return sb.toString();
    }

    public static String plantUml(ProtocoloM p) {
        StringBuilder sb = new StringBuilder();
        sb.append("@startuml\n");
        sb.append("title ").append(p.nombre()).append("\n");
        for (EstadoM e : p.estados()) {
            if (e.inicial()) {
                sb.append("[*] --> ").append(id(e.nombre())).append("\n");
            }
        }
        for (TransicionM t : p.transiciones()) {
            sb.append(id(t.origen())).append(" --> ").append(id(t.destino()))
                    .append(" : ").append(t.evento());
            if (t.guarda() != null) {
                sb.append(" [").append(Evaluador.aTexto(t.guarda())).append("]");
            }
            sb.append("\n");
        }
        for (EstadoM e : p.estados()) {
            if (e.esFinal()) {
                sb.append(id(e.nombre())).append(" --> [*]\n");
            }
        }
        sb.append("@enduml\n");
        return sb.toString();
    }

    public static String informe(ProtocoloM p, Analizador.Resultado r) {
        StringBuilder sb = new StringBuilder();
        sb.append("# Informe de análisis — ").append(p.nombre()).append("\n\n");
        sb.append("- Configuraciones exploradas: **").append(r.configuraciones()).append("**\n");
        sb.append("- Contextos iniciales: **").append(r.contextos()).append("**\n");
        sb.append("- Resultado: **").append(r.ok() ? "VÁLIDO" : "CON ERRORES").append("**\n");
        if (r.truncado()) {
            sb.append("\n> ADVERTENCIA: análisis truncado por explosión de estados.\n");
        }
        sb.append("\n## Diagnósticos\n\n");
        if (r.diagnosticos().isEmpty()) {
            sb.append("_Sin diagnósticos._\n");
        } else {
            sb.append("| Severidad | Código | Nodo | Mensaje |\n|---|---|---|---|\n");
            for (Analizador.Diagnostico d : r.diagnosticos()) {
                sb.append("| ").append(d.severidad()).append(" | ").append(d.codigo())
                        .append(" | ").append(d.nodo()).append(" | ").append(d.mensaje()).append(" |\n");
            }
        }
        if (!r.testigo().isEmpty()) {
            sb.append("\n## Testigo (camino mínimo a la violación)\n\n```\n");
            sb.append(String.join("\n", r.testigo())).append("\n```\n");
        }
        if (!r.estadosInalcanzables().isEmpty()) {
            sb.append("\n## Estados inalcanzables\n\n");
            r.estadosInalcanzables().forEach(n -> sb.append("- ").append(n).append("\n"));
        }
        return sb.toString();
    }

    private static String id(String nombre) {
        return nombre.replaceAll("[^A-Za-z0-9_]", "_");
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
