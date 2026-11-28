package clinflow.runtime;

import clinflow.runtime.Modelo.CmpM;
import clinflow.runtime.Modelo.ExprM;
import clinflow.runtime.Modelo.LitM;
import clinflow.runtime.Modelo.VarM;

import java.util.Map;

/** Evaluador de expresiones sobre un contexto concreto. */
final class Evaluador {

    private Evaluador() {
    }

    static boolean verdadero(ExprM e, Map<String, String> ctx) {
        if (e == null) {
            return true;
        }
        Object v = valor(e, ctx);
        return v instanceof Boolean b ? b : Boolean.parseBoolean(String.valueOf(v));
    }

    static Object valor(ExprM e, Map<String, String> ctx) {
        if (e instanceof VarM v) {
            return convertir(ctx.get(v.variable()));
        }
        if (e instanceof LitM l) {
            return convertir(l.valor());
        }
        if (e instanceof CmpM c) {
            return comparar(c, ctx);
        }
        throw new IllegalArgumentException("Expresion no soportada: " + e);
    }

    private static Object convertir(String s) {
        if (s == null) {
            return null;
        }
        if ("true".equalsIgnoreCase(s) || "false".equalsIgnoreCase(s)) {
            return Boolean.parseBoolean(s);
        }
        try {
            return Integer.valueOf(s);
        } catch (NumberFormatException ex) {
            return s;
        }
    }

    private static boolean comparar(CmpM c, Map<String, String> ctx) {
        Object a = valor(c.izquierda(), ctx);
        Object b = valor(c.derecha(), ctx);
        int cmp;
        if (a instanceof Number na && b instanceof Number nb) {
            cmp = Integer.compare(na.intValue(), nb.intValue());
        } else {
            cmp = String.valueOf(a).compareTo(String.valueOf(b));
        }
        return switch (c.operador()) {
            case "<" -> cmp < 0;
            case "<=" -> cmp <= 0;
            case "=" -> cmp == 0;
            case "!=" -> cmp != 0;
            case ">" -> cmp > 0;
            case ">=" -> cmp >= 0;
            default -> throw new IllegalArgumentException("Operador invalido: " + c.operador());
        };
    }

    static String aTexto(ExprM e) {
        if (e == null) {
            return "true";
        }
        if (e instanceof VarM v) {
            return v.variable();
        }
        if (e instanceof LitM l) {
            String v = l.valor();
            return v.matches("-?\\d+") ? v : "\"" + v + "\"";
        }
        if (e instanceof CmpM c) {
            return aTexto(c.izquierda()) + " " + c.operador() + " " + aTexto(c.derecha());
        }
        return "?";
    }
}
