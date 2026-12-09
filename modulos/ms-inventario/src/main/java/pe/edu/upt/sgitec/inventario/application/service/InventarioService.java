// SGITEC WEB - InventarioService
package pe.edu.upt.sgitec.inventario.application.service;

import pe.edu.upt.sgitec.inventario.domain.ports.out.InventarioRepositoryPort;
import pe.edu.upt.sgitec.inventario.domain.ports.in.InventarioUseCase;
import pe.edu.upt.sgitec.inventario.domain.ports.out.ArchivoInventarioPort;
import pe.edu.upt.sgitec.comun.domain.*;
import pe.edu.upt.sgitec.comun.domain.ports.out.*;
import pe.edu.upt.sgitec.comun.application.Eventos;
import com.fasterxml.jackson.databind.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import static pe.edu.upt.sgitec.comun.domain.Datos.*;

@Service
@Transactional
public class InventarioService implements InventarioUseCase {
    private final InventarioRepositoryPort db;
    private final Eventos ev;
    private final ArchivoInventarioPort archivos;
    private final ObjectMapper json;
    
    public InventarioService(InventarioRepositoryPort db, Eventos ev, ArchivoInventarioPort archivos, ObjectMapper json) {
        this.db = db;
        this.ev = ev;
        this.archivos = archivos;
        this.json = json;
    }
    
    private void admin(Sesion s) {
        s.exigir("ADMIN_EMPRESARIAL");
        s.empresa();
    }
    
    private Map<String, Object> key(long e, long id) {
        return m("empresa", e, "id", id);
    }
    
    public Object ubicaciones(Sesion s) {
        return db.listar("ubicaciones", m("empresa", s.empresa()));
    }
    
    private long guardarUbic(long e, Long id, Map<String, Object> d) {
        String tipo = opcion(d, "tipo", "SEDE", "AREA");
        Long sede = idOpt(d, "idSede");
        if (sede != null) {
            var p = db.bloquearUbicacion(key(e, sede));
            ok(tipo.equals("AREA") && p.esSede() && p.habilitada() && !sede.equals(id), "La sede debe estar activa y pertenecer a la empresa");
        }
        Map<String, Object> p = m("empresa", e, "id", id, "sede", sede, "codigo", req(d, "codigo").toUpperCase(Locale.ROOT), "nombre", req(d, "nombre"), "tipo", tipo, "direccion", opt(d, "direccion"), "activo", bool(d, "activo", true));
        if (id == null) return db.insertar("ubicacion.crear", p);
        var anterior = db.bloquearUbicacion(key(e, id));
        if (!anterior.tipo().equals(tipo)) ok(n(db.exigir("ubicacion.dependencias", key(e, id)), "cantidad") == 0, "No puedes cambiar el tipo con dependencias activas");
        db.cambiar("ubicacion.editar", p);
        return id;
    }
    
    public Object guardarUbicacion(Sesion s, Long id, Map<String, Object> d) {
        admin(s);
        long r = guardarUbic(s.empresa(), id, d);
        ev.auditar(s, id == null ? "CREAR" : "EDITAR", "ubicacion", r);
        return m("idUbicacion", r);
    }
    
    public Object estadoUbicacion(Sesion s, long id, Map<String, Object> d) {
        admin(s);
        long e = s.empresa();
        var u = db.bloquearUbicacion(key(e, id));
        boolean activo = bool(d, "activo", true);
        if (!activo) ok(n(db.exigir("ubicacion.dependencias", key(e, id)), "cantidad") == 0, "La ubicación tiene áreas o activos activos"); else if (u.idSede() != null) ok(db.bloquearUbicacion(key(e, u.idSede())).habilitada(), "Sede inactiva");
        db.cambiar("ubicacion.estado", m("empresa", e, "id", id, "activo", activo));
        ev.auditar(s, "ESTADO", "ubicacion", id);
        return m("ok", true);
    }
    
    public Object activos(Sesion s, Long ubicacion) {
        return db.listar("activos", m("empresa", s.empresa(), "ubicacion", ubicacion));
    }
    
    private String objetoJson(Object valor) {
        try {
            JsonNode j = valor == null || valor.toString().isBlank() ? json.createObjectNode() : valor instanceof String t ? json.readTree(t) : json.valueToTree(valor);
            if (!j.isObject()) throw new Exception();
            return json.writeValueAsString(j);
        } catch (Exception e) {
            throw Problema.invalido("Características debe ser un objeto JSON válido");
        }
    }
    
    private long guardarAct(long e, Long id, Map<String, Object> d) {
        long ubic = id(d, "idUbicacion");
        long tipo = id(d, "idTipoActivo");
        var u = db.bloquearUbicacion(key(e, ubic));
        ok(u.habilitada(), "Ubicación inactiva");
        var cat = db.exigir("catalogo.id", key(e, tipo));
        var anterior = id == null ? null : db.bloquearActivo(key(e, id));
        ok(bool(cat, "habilitado", false) || (anterior != null && anterior.idTipoActivo() == tipo), "Tipo de activo no habilitado");
        String estado = opcion(d, "estado", "OPERATIVO", "EN_REPARACION", "EN_MANTENIMIENTO", "FUERA_SERVICIO");
        if (anterior != null && n(db.exigir("activo.bloqueado", key(e, id)), "cantidad") > 0) {
            ok(anterior.idUbicacion() == ubic, "No puedes mover un activo con incidencias abiertas");
            ok(!estado.equals("OPERATIVO"), "El activo tiene bloqueos vigentes");
        }
        var p = m("empresa", e, "id", id, "ubicacion", ubic, "tipo", tipo, "codigo", req(d, "codigo").toUpperCase(Locale.ROOT), "nombre", req(d, "nombre"), "marca", opt(d, "marca"), "modelo", opt(d, "modelo"), "serie", opt(d, "numeroSerie"), "fecha", fecha(d, "fechaAdquisicion"), "json", objetoJson(d.get("caracteristicas")), "criticidad", opcion(d, "criticidad", "BAJA", "MEDIA", "ALTA", "CRITICA"), "estado", estado, "activo", bool(d, "activo", true));
        if (id == null) return db.insertar("activo.crear", p);
        db.cambiar("activo.editar", p);
        return id;
    }
    
    public Object guardarActivo(Sesion s, Long id, Map<String, Object> d) {
        admin(s);
        long r = guardarAct(s.empresa(), id, d);
        ev.auditar(s, id == null ? "CREAR" : "EDITAR", "activo", r);
        return m("idActivo", r);
    }
    
    public Object estadoActivo(Sesion s, long id, Map<String, Object> d) {
        admin(s);
        long e = s.empresa();
        var a = db.bloquearActivo(key(e, id));
        boolean habilitar = bool(d, "activo", true);
        if (habilitar) ok(db.bloquearUbicacion(key(e, a.idUbicacion())).habilitada(), "Ubicación inactiva");
        db.cambiar("activo.estado", m("empresa", e, "id", id, "activo", habilitar));
        ev.auditar(s, "ESTADO", "activo", id);
        return m("ok", true);
    }
    
    public Object catalogo(Sesion s) {
        return db.listar("catalogo", m("empresa", s.empresa()));
    }
    
    public Object habilitar(Sesion s, long id, Map<String, Object> d) {
        admin(s);
        db.exigir("catalogo.id", key(s.empresa(), id));
        db.cambiar("catalogo.habilitar", m("empresa", s.empresa(), "id", id, "habilitado", bool(d, "habilitado", true)));
        ev.auditar(s, "CATALOGO", "tipo_activo", id);
        return m("ok", true);
    }
    
    public Object importar(Sesion s, byte[] archivo, String nombre) {
        admin(s);
        var filas = archivos.leer(archivo, nombre);
        long e = s.empresa();
        int ubicaciones = 0;
        int activos = 0;
        List<Map<String, Object>> orden = new ArrayList<>(filas);
        orden.sort(Comparator.comparingInt((f)->texto(f, "tipo_ubicacion").equalsIgnoreCase("SEDE") ? 0 : 1));
        for (var f : orden) {
            String codigo = req(f, "ubicacion_codigo").toUpperCase(Locale.ROOT);
            String tipo = opcion(f, "tipo_ubicacion", "SEDE", "AREA");
            String sede = opt(f, "sede_codigo");
            Long idSede = sede == null ? null : db.exigirUbicacionPorCodigo(m("empresa", e, "codigo", sede.toUpperCase(Locale.ROOT))).idUbicacion();
            var existente = db.buscarUbicacionPorCodigo(m("empresa", e, "codigo", codigo));
            long id;
            if (existente == null) {
                id = guardarUbic(e, null, m("codigo", codigo, "nombre", req(f, "ubicacion_nombre"), "tipo", tipo, "idSede", idSede, "direccion", opt(f, "direccion"), "activo", texto(f, "ubicacion_activa").isBlank() ? true : bool(f, "ubicacion_activa", true)));
                ubicaciones++;
            } else {
                id = existente.idUbicacion();
                ok(existente.tipo().equals(tipo) && existente.nombre().equals(req(f, "ubicacion_nombre")) && Objects.equals(existente.idSede(), idSede), "Datos de ubicación inconsistentes: " + codigo);
            }
            if (!texto(f, "codigo").isBlank()) {
                var cat = db.exigir("catalogo.codigo", m("empresa", e, "codigo", req(f, "tipo_activo").toUpperCase(Locale.ROOT)));
                guardarAct(e, null, m("idUbicacion", id, "idTipoActivo", n(cat, "id_tipo_activo"), "codigo", req(f, "codigo"), "nombre", req(f, "nombre"), "marca", opt(f, "marca"), "modelo", opt(f, "modelo"), "numeroSerie", opt(f, "numero_serie"), "fechaAdquisicion", opt(f, "fecha_adquisicion"), "criticidad", texto(f, "criticidad").isBlank() ? "MEDIA" : req(f, "criticidad"), "estado", texto(f, "estado").isBlank() ? "OPERATIVO" : req(f, "estado"), "caracteristicas", f.get("caracteristicas"), "activo", texto(f, "activo").isBlank() ? true : bool(f, "activo", true)));
                activos++;
            }
        }
        ev.auditar(s, "IMPORTAR", "inventario", null);
        return m("ubicacionesRegistradas", ubicaciones, "activosRegistrados", activos);
    }
    
    public byte[] exportar(Sesion s) {
        admin(s);
        ev.auditar(s, "EXPORTAR", "inventario", null);
        return archivos.csv(db.listar("exportar", m("empresa", s.empresa())));
    }
    
    public byte[] plantilla(Sesion s) {
        admin(s);
        return archivos.csv(List.of(m("ubicacion_codigo", "AREA-01", "ubicacion_nombre", "Contabilidad", "tipo_ubicacion", "AREA", "ubicacion_activa", true, "codigo", "PC-001", "nombre", "Computadora 1", "tipo_activo", "PC", "criticidad", "MEDIA", "estado", "OPERATIVO", "caracteristicas", "{}", "activo", true)));
    }
    
    public Object validarActivos(Map<String, Object> d) {
        long e = id(d, "empresa");
        List<Long> ids = ids(d, "ids");
        List<Map<String, Object>> result = new ArrayList<>();
        for (long a : ids) result.add(db.exigir("activo.id", key(e, a)));
        return result;
    }
    
    @SuppressWarnings("unchecked")
    public Object evento(Map<String, Object> d) {
        if (!ev.recibir(req(d, "clave"))) return m("ok", true);
        long e = id(d, "empresa");
        var c = (Map<String, Object>)d.get("contenido");
        long a = id(c, "activo");
        long det = id(c, "detalle");
        db.bloquearActivo(key(e, a));
        var p = m("empresa", e, "id", a, "detalle", det);
        switch (req(d, "tipo")) {
        case "BLOQUEAR" -> {
            db.cambiar("bloqueo.crear", p);
            db.cambiar("activo.reparacion", p);
        }
        case "LIBERAR" -> {
            db.cambiar("bloqueo.cerrar", p);
            if (bool(c, "solucionado", false)) db.cambiar("activo.operativo", p);
        }
        default -> throw Problema.invalido("Evento desconocido");
        }
        ev.auditar(e, null, req(d, "tipo"), "activo", a);
        return m("ok", true);
    }
    @Override
    public Object auditoriaInterna(long idEmpresa) {
        return db.listar("audit.listar", m("empresa", idEmpresa));
    }
}
