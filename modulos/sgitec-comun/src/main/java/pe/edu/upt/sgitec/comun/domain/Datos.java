// SGITEC WEB - Datos
package pe.edu.upt.sgitec.comun.domain;

import java.util.*;
import java.time.LocalDate;

public final class Datos {
    
    private Datos() {
    }
    
    public static Map<String, Object> m(Object... valores) {
        Map<String, Object> r = new LinkedHashMap<>();
        for (int i = 0; i < valores.length; i += 2) r.put((String)valores[i], valores[i + 1]);
        return r;
    }
    
    public static String texto(Map<String, Object> m, String k) {
        Object v = m.get(k);
        return v == null ? "" : v.toString().trim();
    }
    
    public static String req(Map<String, Object> m, String k) {
        String v = texto(m, k);
        if (v.isBlank()) throw Problema.invalido("Campo obligatorio: " + k);
        return v;
    }
    
    public static String opt(Map<String, Object> m, String k) {
        String v = texto(m, k);
        return v.isBlank() ? null : v;
    }
    
    public static long id(Map<String, Object> m, String k) {
        try {
            long v = Long.parseLong(req(m, k));
            if (v <= 0) throw new NumberFormatException();
            return v;
        } catch (NumberFormatException e) {
            throw Problema.invalido("Identificador inválido: " + k);
        }
    }
    
    public static Long idOpt(Map<String, Object> m, String k) {
        return texto(m, k).isBlank() ? null : id(m, k);
    }
    
    public static int entero(Map<String, Object> m, String k) {
        try {
            return Integer.parseInt(req(m, k));
        } catch (NumberFormatException e) {
            throw Problema.invalido("Número inválido: " + k);
        }
    }
    
    public static boolean bool(Map<String, Object> m, String k, boolean def) {
        if (m.get(k) == null) return def;
        String v = texto(m, k);
        if (v.equalsIgnoreCase("true") || v.equals("1")) return true;
        if (v.equalsIgnoreCase("false") || v.equals("0")) return false;
        throw Problema.invalido("Booleano inválido: " + k);
    }
    
    public static String opcion(Map<String, Object> m, String k, String... opciones) {
        String v = req(m, k).toUpperCase(Locale.ROOT);
        if (!Arrays.asList(opciones).contains(v)) throw Problema.invalido("Valor inválido: " + k);
        return v;
    }
    
    public static List<Long> ids(Map<String, Object> m, String k) {
        Object v = m.get(k);
        if (!(v instanceof List<?> l)) throw Problema.invalido("Lista requerida: " + k);
        List<Long> r = new ArrayList<>();
        for (Object x : l) {
            r.add(id(Datos.m("x", x), "x"));
        }
        return r;
    }
    
    public static LocalDate fecha(Map<String, Object> m, String k) {
        try {
            return texto(m, k).isBlank() ? null : LocalDate.parse(texto(m, k));
        } catch (Exception e) {
            throw Problema.invalido("Fecha inválida: " + k);
        }
    }
    
    public static long n(Map<String, Object> m, String k) {
        Object v = m.get(k);
        return v instanceof Number x ? x.longValue() : Long.parseLong(v.toString());
    }
    
    public static void ok(boolean b, String msg) {
        if (!b) throw Problema.conflicto(msg);
    }
}
