package pe.edu.upt.sgitec.comun.infrastructure.persistence;

import java.time.*;
import java.util.Map;

/** Conversiones de filas JDBC; no introduce dependencias en los modelos de dominio. */
public final class FilaJdbc {
    private FilaJdbc() {}

    private static Object valor(Map<String, Object> fila, String columna) {
        if (!fila.containsKey(columna)) throw new IllegalArgumentException("Falta columna: " + columna);
        return fila.get(columna);
    }

    public static Long enteroLargo(Map<String, Object> fila, String c) {
        Object v = valor(fila, c);
        return v == null ? null : ((Number) v).longValue();
    }

    public static Integer entero(Map<String, Object> fila, String c) {
        Object v = valor(fila, c);
        return v == null ? null : ((Number) v).intValue();
    }

    public static Boolean booleano(Map<String, Object> fila, String c) {
        Object v = valor(fila, c);
        return v == null ? null : (Boolean) v;
    }

    public static String texto(Map<String, Object> fila, String c) {
        Object v = valor(fila, c);
        return v == null ? null : v.toString();
    }

    public static LocalDate fecha(Map<String, Object> fila, String c) {
        Object v = valor(fila, c);
        if (v == null) return null;
        if (v instanceof LocalDate d) return d;
        if (v instanceof java.sql.Date d) return d.toLocalDate();
        return LocalDate.parse(v.toString());
    }

    public static Instant instante(Map<String, Object> fila, String c) {
        Object v = valor(fila, c);
        if (v == null) return null;
        if (v instanceof Instant t) return t;
        if (v instanceof java.sql.Timestamp t) return t.toInstant();
        if (v instanceof OffsetDateTime t) return t.toInstant();
        return Instant.parse(v.toString());
    }
}
