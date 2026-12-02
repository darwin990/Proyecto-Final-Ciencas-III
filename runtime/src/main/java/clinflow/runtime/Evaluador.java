package clinflow.runtime;

import clinflow.runtime.Modelo.CmpM;
import clinflow.runtime.Modelo.ExprM;
import clinflow.runtime.Modelo.LitM;
import clinflow.runtime.Modelo.VarM;

import java.util.Map;

/** Evaluador de expresiones sobre un contexto concreto, con logica tri-valorada. */
final class Evaluador {

    /**
     * Tres valores. {@link Tri#DESCONOCIDO} NO es "falso": es "no se puede probar".
     * Una guarda solo habilita una transicion si vale {@link Tri#VERDADERO};
     * una compatibilidad solo se informa si se PROBABLE.
     */
    enum Tri { VERDADERO, FALSO, DESCONOCIDO }

    private Evaluador() {
    }

    /** true solo si la expresion es probablemente verdadera. */
    static boolean verdadero(ExprM e, Map<String, String> ctx) {
        return evaluarTri(e, ctx) == Tri.VERDADERO;
    }

    static Tri evaluarTri(ExprM e, Map<String, String> ctx) {
        if (e == null) {
            return Tri.VERDADERO; // sin guarda = siempre habilitada
        }
        if (e instanceof VarM v) {
            String raw = ctx.get(v.variable());
            if (raw == null) {
                return Tri.DESCONOCIDO; // variable no vinculada: no se inventa certeza
            }
            Boolean b = comoBooleano(raw);
            if (b == null) {
                return Tri.DESCONOCIDO;
            }
            return b ? Tri.VERDADERO : Tri.FALSO;
        }
        if (e instanceof LitM l) {
            Boolean b = comoBooleano(l.valor());
            if (b == null) {
                return Tri.FALSO;
            }
            return b ? Tri.VERDADERO : Tri.FALSO;
        }
        if (e instanceof CmpM c) {
            return compararTri(c, ctx);
        }
        return Tri.DESCONOCIDO;
    }

    static Object valor(ExprM e, Map<String, String> ctx) {
        if (e instanceof VarM v) {
            return convertir(ctx.get(v.variable()));
        }
        if (e instanceof LitM l) {
            return convertir(l.valor());
        }
        if (e instanceof CmpM c) {
            return compararTri(c, ctx) == Tri.VERDADERO;
        }
        throw new IllegalArgumentException("Expresion no soportada: " + e);
    }

    private static Tri compararTri(CmpM c, Map<String, String> ctx) {
        Object a = valor(c.izquierda(), ctx);
        Object b = valor(c.derecha(), ctx);
        if (a == null || b == null) {
            return Tri.DESCONOCIDO; // operando no resoluble
        }
        int cmp;
        if (a instanceof Number na && b instanceof Number nb) {
            cmp = Integer.compare(na.intValue(), nb.intValue());
        } else {
            cmp = String.valueOf(a).compareTo(String.valueOf(b));
        }
        Boolean r = switch (c.operador()) {
            case "<" -> cmp < 0;
            case "<=" -> cmp <= 0;
            case "=" -> cmp == 0;
            case "!=" -> cmp != 0;
            case ">" -> cmp > 0;
            case ">=" -> cmp >= 0;
            default -> null;
        };
        if (r == null) {
            return Tri.DESCONOCIDO; // operador no reconocido
        }
        return r ? Tri.VERDADERO : Tri.FALSO;
    }

    private static Boolean comoBooleano(String s) {
        if (s == null) {
            return null;
        }
        if ("true".equalsIgnoreCase(s)) {
            return true;
        }
        if ("false".equalsIgnoreCase(s)) {
            return false;
        }
        return null;
    }

    private static Object convertir(String s) {
        if (s == null) {
            return null;
        }
        Boolean b = comoBooleano(s);
        if (b != null) {
            return b;
        }
        try {
            return Integer.valueOf(s);
        } catch (NumberFormatException ex) {
            return s;
        }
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
            return v != null && v.matches("-?\\d+") ? v : "\"" + v + "\"";
        }
        if (e instanceof CmpM c) {
            return aTexto(c.izquierda()) + " " + c.operador() + " " + aTexto(c.derecha());
        }
        return "?";
    }
}
