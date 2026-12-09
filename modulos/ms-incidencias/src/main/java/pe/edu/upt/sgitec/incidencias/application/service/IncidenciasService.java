// SGITEC WEB - IncidenciasService
package pe.edu.upt.sgitec.incidencias.application.service;

import pe.edu.upt.sgitec.comun.domain.*;
import pe.edu.upt.sgitec.comun.domain.ports.out.*;
import pe.edu.upt.sgitec.comun.application.Eventos;
import pe.edu.upt.sgitec.incidencias.domain.ReglasIncidencia;
import pe.edu.upt.sgitec.incidencias.domain.ports.out.IncidenciasRepositoryPort;
import pe.edu.upt.sgitec.incidencias.domain.ports.in.IncidenciasUseCase;
import pe.edu.upt.sgitec.incidencias.domain.ports.out.ReportePdfPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.*;
import static pe.edu.upt.sgitec.comun.domain.Datos.*;

@Service
@Transactional
public class IncidenciasService implements IncidenciasUseCase {
    private final IncidenciasRepositoryPort db;
    private final ComunicacionPort remoto;
    private final Eventos ev;
    private final ReportePdfPort reporte;
    
    public IncidenciasService(IncidenciasRepositoryPort db, ComunicacionPort remoto, Eventos ev, ReportePdfPort reporte) {
        this.db = db;
        this.remoto = remoto;
        this.ev = ev;
        this.reporte = reporte;
    }
    
    private void reportante(Sesion s) {
        s.exigir("EMPLEADO", "ADMIN_EMPRESARIAL", "SUPERVISOR");
        s.empresa();
    }
    
    private void gestion(Sesion s) {
        s.exigir("ADMIN_EMPRESARIAL", "SUPERVISOR");
        s.empresa();
    }
    
    private Map<String, Object> key(long e, long id) {
        return m("empresa", e, "id", id);
    }
    
    private Map<String, Object> filtro(Sesion s, Map<String, Object> d) {
        reportante(s);
        return m("empresa", s.empresa(), "usuario", s.es("EMPLEADO") ? s.idUsuario() : null, "estado", opt(d, "estado"), "prioridad", opt(d, "prioridad"), "ubicacion", idOpt(d, "ubicacion"), "desde", fecha(d, "desde"), "hasta", fecha(d, "hasta"));
    }
    
    private Map<String, Object> ticket(Sesion s, long id, boolean lock) {
        reportante(s);
        var r = db.exigir(lock ? "inc.lock" : "inc.id", key(s.empresa(), id));
        if (s.es("EMPLEADO") && n(r, "id_reportante") != s.idUsuario()) throw new Problema(403, "Incidencia no autorizada");
        return r;
    }
    
    private List<Map<String, Object>> activos(long empresa, List<Long> ids) {
        return remoto.listar("inventario", "activos", m("empresa", empresa, "ids", ids));
    }
    
    public Object catalogos(Sesion s) {
        s.empresa();
        return m("tipos", db.listar("tipos", m()), "prioridades", db.listar("prioridades", m()), "estados", db.listar("estados", m()));
    }
    
    public Object analizar(Sesion s, Map<String, Object> d) {
        reportante(s);
        String descripcion = req(d, "descripcion");
        ok(descripcion.length() <= 5000, "Descripción demasiado larga");
        String proveedor = opt(d, "proveedor");
        if (proveedor == null || proveedor.isBlank()) proveedor = "auto";
        ok(Set.of("auto", "ollama", "gemini", "openai").contains(proveedor), "Proveedor inválido");
        var seleccion = ids(d, "activos");
        ok(!seleccion.isEmpty() && seleccion.size() <= 100 && new HashSet<>(seleccion).size() == seleccion.size(), "Selecciona entre 1 y 100 activos sin duplicados");
        long ubic = id(d, "idUbicacion");
        var equipos = activos(s.empresa(), seleccion);
        ok(equipos.size() == seleccion.size(), "Activos inválidos");
        boolean critico = false;
        var contexto = new ArrayList<String>();
        for (var a : equipos) {
            ok(n(a, "id_ubicacion") == ubic && bool(a, "activo", false) && bool(a, "ubicacion_activa", false), "Activos inválidos para esta ubicación");
            critico |= "CRITICA".equals(req(a, "criticidad"));
            contexto.add("Tipo: " + a.get("tipo_codigo") + ", criticidad: " + a.get("criticidad"));
        }
        try {
            var resultado = new LinkedHashMap<>(remoto.consultar("ia", "analizar", m("descripcion", descripcion, "proveedor", proveedor, "contexto", String.join("; ", contexto))));
            if (Boolean.TRUE.equals(resultado.get("disponible"))) {
                String categoria = req(resultado, "categoriaSugerida");
                resultado.put("prioridadSistema", ReglasIncidencia.prioridad(categoria, critico));
                resultado.put("estadoRegistro", "REPORTADA");
            }
            return resultado;
        } catch (Problema e) {
            return m("disponible", false, "mensaje", "IA no disponible. Selecciona la categoría manualmente.");
        }
    }
    
    public Object registrar(Sesion s, Map<String, Object> d) {
        reportante(s);
        long e = s.empresa();
        String clave = req(d, "claveSolicitud");
        if (clave.length() > 100) throw Problema.invalido("Clave de solicitud demasiado larga");
        var previo = db.buscarIncidenciaPorClave(m("empresa", e, "clave", clave));
        if (previo != null) {
            ok(previo.idReportante() == s.idUsuario(), "Clave ya utilizada");
            return m("idIncidencia", previo.idIncidencia(), "repetida", true);
        }
        var ids = ids(d, "activos");
        ok(!ids.isEmpty() && ids.size() <= 100 && new HashSet<>(ids).size() == ids.size(), "Selecciona entre 1 y 100 activos sin duplicados");
        String descripcion = req(d, "descripcion");
        if (descripcion.length() > 5000) throw Problema.invalido("Descripción demasiado larga");
        long ubic = id(d, "idUbicacion");
        var equipos = activos(e, ids);
        ok(equipos.size() == ids.size(), "Activos inválidos");
        boolean critico = false;
        for (var a : equipos) {
            ok(n(a, "id_ubicacion") == ubic && bool(a, "activo", false) && bool(a, "ubicacion_activa", false), "Todos los activos deben estar habilitados y pertenecer a la misma ubicación");
            critico |= req(a, "criticidad").equals("CRITICA");
        }
        var tipo = db.exigirTipoPorCodigo(m("codigo", req(d, "categoria")));
        String prioridad = ReglasIncidencia.prioridad(tipo.codigo(), critico);
        long p = db.exigirPrioridadPorCodigo(m("codigo", prioridad)).idPrioridad();
        int horas = (int)n(db.exigir("sla.horas", m("empresa", e, "prioridad", p)), "horas");
        var nuevo = db.buscar("inc.crear", m("empresa", e, "ubicacion", ubic, "usuario", s.idUsuario(), "tipo", tipo.idTipo(), "prioridad", p, "clave", clave, "descripcion", descripcion, "horas", horas));
        if (nuevo == null) {
            var existe = db.exigirIncidenciaPorClave(m("empresa", e, "clave", clave));
            ok(existe.idReportante() == s.idUsuario(), "Clave ya utilizada");
            return m("idIncidencia", existe.idIncidencia(), "repetida", true);
        }
        long id = n(nuevo, "id_incidencia");
        db.cambiar("historial.crear", m("empresa", e, "id", id, "anterior", null, "estado", "REPORTADA", "usuario", s.idUsuario(), "motivo", "Registro manual"));
        for (long a : ids) {
            long det = db.insertar("det.crear", m("empresa", e, "incidencia", id, "activo", a));
            ev.emitir(e, "inventario", "BLOQUEAR", m("activo", a, "detalle", det));
            ev.emitir(e, "atenciones", "ASIGNAR", m("incidencia", id, "detalle", det, "categoria", tipo.codigo()));
        }
        ev.auditar(s, "REGISTRAR", "incidencia", id);
        return m("idIncidencia", id, "prioridad", prioridad, "horasSla", horas, "estado", "REPORTADA", "sincronizacion", "Pendiente de asignación");
    }
    
    public Object listar(Sesion s, Map<String, Object> filtro) {
        return db.listar("inc.listar", filtro(s, filtro));
    }
    
    private Object nombrePersona(long empresa, String campo, long id) {
        try {
            return remoto.consultar("identidad", "nombre", m("empresa", empresa, campo, id)).get("nombre");
        } catch (Problema ex) {
            return null;
        }
    }

    private Map<String, Object> datosTicket(Sesion s, long id, boolean estricto) {
        var i = ticket(s, id, false);
        var detalles = db.listar("det.listar", key(s.empresa(), id));
        i.put("reportante_nombre", nombrePersona(s.empresa(), "usuario", n(i, "id_reportante")));
        Map<String, Object> datos = m("incidencia", i, "detalles", detalles, "historial", db.listar("historial", key(s.empresa(), id)), "conformidad", db.buscar("conf.ultima", key(s.empresa(), id)), "sincronizacion", db.listar("eventos.estado", m("empresa", s.empresa())));
        try {
            datos.put("activos", activos(s.empresa(), detalles.stream().map((d)->n(d, "id_activo")).toList()));
        } catch (Problema ex) {
            if (estricto) throw ex;
            datos.put("activosNoDisponibles", true);
        }
        try {
            datos.put("atenciones", remoto.listar("atenciones", "ticket", m("empresa", s.empresa(), "incidencia", id)));
        } catch (Problema ex) {
            if (estricto) throw ex;
            datos.put("atencionesNoDisponibles", true);
        }
        return datos;
    }
    
    public Object detalle(Sesion s, long id) {
        return datosTicket(s, id, false);
    }
    
    private void transicion(Map<String, Object> i, String estado, Long actor, String motivo) {
        String ant = req(i, "estado");
        if (ant.equals(estado)) return;
        long e = n(i, "id_empresa");
        long id = n(i, "id_incidencia");
        db.cambiar("inc.estado", m("empresa", e, "id", id, "estado", estado));
        db.cambiar("historial.crear", m("empresa", e, "id", id, "anterior", n(i, "id_estado"), "estado", estado, "usuario", actor, "motivo", motivo));
        ev.auditar(e, actor, "ESTADO_" + estado, "incidencia", id);
        ev.emitir(e, "identidad", "NOTIFICAR", m("usuario", n(i, "id_reportante"), "rol", null, "titulo", "Incidencia #" + id, "mensaje", "Nuevo estado: " + estado, "incidencia", id, "estadoIncidencia", estado));
    }
    
    public Object editar(Sesion s, long id, Map<String, Object> d) {
        var i = ticket(s, id, true);
        ok(ReglasIncidencia.editable(req(i, "estado")), "Solo se puede editar antes de iniciar atención");
        String desc = req(d, "descripcion");
        if (desc.length() > 5000) throw Problema.invalido("Descripción demasiado larga");
        db.cambiar("inc.descripcion", m("empresa", s.empresa(), "id", id, "descripcion", desc));
        ev.auditar(s, "EDITAR", "incidencia", id);
        return m("ok", true);
    }
    
    public Object cancelar(Sesion s, long id, Map<String, Object> d) {
        var i = ticket(s, id, true);
        ok(ReglasIncidencia.editable(req(i, "estado")), "No se puede cancelar una atención iniciada");
        long e = s.empresa();
        String motivo = req(d, "motivo");
        var ds = db.listar("det.listar", key(e, id));
        ok(ds.stream().noneMatch((x)->Set.of("EN_ATENCION", "RESUELTA").contains(req(x, "estado"))), "Existen detalles atendidos");
        var estadoRemoto = remoto.listar("atenciones", "ticket", m("empresa", e, "incidencia", id));
        ok(estadoRemoto.stream().noneMatch((x)->Set.of("EN_ATENCION", "FINALIZADA").contains(req(x, "estado_asignacion"))), "Existen atenciones iniciadas");
        db.cambiar("inc.cancelar", m("empresa", e, "id", id, "motivo", motivo));
        db.cambiar("det.cancelar", key(e, id));
        transicion(i, "CANCELADA", s.idUsuario(), motivo);
        for (var det : ds) {
            ev.emitir(e, "atenciones", "CANCELAR", m("detalle", n(det, "id_detalle")));
            ev.emitir(e, "inventario", "LIBERAR", m("detalle", n(det, "id_detalle"), "activo", n(det, "id_activo"), "solucionado", false));
        }
        return m("ok", true);
    }
    
    public Object conformidad(Sesion s, long id, Map<String, Object> d) {
        var i = ticket(s, id, true);
        ok(n(i, "id_reportante") == s.idUsuario(), "Solo el reportante confirma la solución");
        ok(req(i, "estado").equals("RESUELTA"), "El ticket debe estar resuelto");
        boolean conforme = bool(d, "conforme", false);
        String motivo = conforme ? opt(d, "motivo") : req(d, "motivo");
        long e = s.empresa();
        List<Long> ids = conforme ? List.of() : ids(d, "detalles");
        if (!conforme) ok(!ids.isEmpty() && new HashSet<>(ids).size() == ids.size(), "Selecciona detalles que requieren revisión");
        var ds = db.listar("det.listar", key(e, id));
        for (long det : ids) ok(ds.stream().anyMatch((x)->n(x, "id_detalle") == det && bool(x, "activo", false)), "Detalle inválido");
        long conf = db.insertar("conf.crear", m("empresa", e, "id", id, "usuario", s.idUsuario(), "conforme", conforme, "motivo", motivo));
        for (long det : ids) {
            var a = ds.stream().filter((x)->n(x, "id_detalle") == det).findFirst().orElseThrow();
            db.cambiar("conf.detalle", m("empresa", e, "id", id, "conf", conf, "detalle", det));
            db.cambiar("det.estado", m("empresa", e, "id", det, "estado", "PENDIENTE"));
            ev.emitir(e, "inventario", "BLOQUEAR", m("activo", n(a, "id_activo"), "detalle", det));
            ev.emitir(e, "atenciones", "ASIGNAR", m("incidencia", id, "detalle", det, "categoria", req(i, "categoria")));
        }
        if (!conforme) {
            transicion(i, "EN_ATENCION", s.idUsuario(), motivo);
            ev.notificar(e, null, "SUPERVISOR", "Incidencia reabierta", "Revisión del ticket #" + id);
        }
        ev.auditar(s, "CONFORMIDAD", "incidencia", id);
        return m("ok", true);
    }
    
    public Object cerrar(Sesion s, long id, Map<String, Object> d) {
        gestion(s);
        var i = ticket(s, id, true);
        ok(req(i, "estado").equals("RESUELTA"), "Solo se cierran incidencias resueltas");
        var c = db.exigir("det.conteo", key(s.empresa(), id));
        ok(n(c, "total") > 0 && n(c, "total") == n(c, "resueltas"), "Hay detalles pendientes");
        var conf = db.buscarUltimaConformidad(key(s.empresa(), id));
        String motivo = conf != null && conf.aceptada() ? opt(d, "motivo") : req(d, "motivo");
        db.cambiar("inc.cerrar", m("empresa", s.empresa(), "id", id, "motivo", motivo));
        transicion(i, "CERRADA", s.idUsuario(), motivo);
        return m("ok", true);
    }
    
    public Object asignar(Sesion s, long id) {
        gestion(s);
        var i = ticket(s, id, true);
        ok(!Set.of("CANCELADA", "RESUELTA", "CERRADA").contains(req(i, "estado")), "Ticket finalizado");
        for (var d : db.listarDetalles(key(s.empresa(), id))) if (d.pendiente()) ev.emitir(s.empresa(), "atenciones", "ASIGNAR", m("incidencia", id, "detalle", d.idDetalle(), "categoria", req(i, "categoria")));
        ev.auditar(s, "SOLICITAR_ASIGNACION", "incidencia", id);
        return m("ok", true);
    }
    
    public Object sla(Sesion s) {
        gestion(s);
        return db.listar("sla.listar", m("empresa", s.empresa()));
    }
    
    public Object configurarSla(Sesion s, Map<String, Object> d) {
        s.exigir("ADMIN_EMPRESARIAL");
        int h = entero(d, "horas");
        ok(h > 0 && h <= 8760, "Horas deben estar entre 1 y 8760");
        long p = id(d, "idPrioridad");
        db.cambiar("sla.configurar", m("empresa", s.empresa(), "prioridad", p, "horas", h));
        ev.auditar(s, "CONFIGURAR_SLA", "prioridad", p);
        return m("ok", true);
    }
    
    public void verificarSla() {
        for (var i : db.listar("vencidas", m())) {
            long e = n(i, "id_empresa");
            long id = n(i, "id_incidencia");
            if (db.cambiar("vencidas.marcar", key(e, id)) == 1) {
                ev.notificar(e, null, "SUPERVISOR", "SLA vencido", "Ticket #" + id + " superó su plazo");
                ev.auditar(e, null, "SLA_VENCIDO", "incidencia", id);
            }
        }
    }
    
    private long segundos(Object a, Object b) {
        try {
            return Duration.between(instante(a), instante(b)).toSeconds();
        } catch (Exception ex) {
            return 0;
        }
    }
    
    private Instant instante(Object o) {
        if (o instanceof java.sql.Timestamp t) return t.toInstant();
        if (o instanceof OffsetDateTime t) return t.toInstant();
        if (o instanceof Instant t) return t;
        return Instant.parse(o.toString());
    }
    
    public Object indicadores(Sesion s, Map<String, Object> d) {
        gestion(s);
        var p = filtro(s, d);
        var lista = db.listar("inc.listar", p);
        Map<String, Long> estados = new LinkedHashMap<>();
        Map<String, Long> prioridades = new LinkedHashMap<>();
        for (var x : db.listar("estados", m())) estados.put(req(x, "codigo"), 0L);
        for (var x : db.listar("prioridades", m())) prioridades.put(req(x, "codigo"), 0L);
        long vencidas = 0;
        long seg = 0;
        long resueltas = 0;
        for (var i : lista) {
            estados.merge(req(i, "estado"), 1L, Long::sum);
            prioridades.merge(req(i, "prioridad"), 1L, Long::sum);
            if (bool(i, "vencida", false)) vencidas++;
            if (i.get("fecha_resolucion") != null) {
                seg += segundos(i.get("fecha_registro"), i.get("fecha_resolucion"));
                resueltas++;
            }
        }
        var r = m("total", lista.size(), "porEstado", estados, "porPrioridad", prioridades, "vencidas", vencidas, "tiempoMedioHoras", resueltas == 0 ? null : (double)seg / resueltas / 3600);
        var ranking = db.listar("ranking", p);
        try {
            var nombres = activos(s.empresa(), ranking.stream().map((x)->n(x, "id_activo")).toList());
            for (var x : ranking) nombres.stream().filter((a)->n(a, "id_activo") == n(x, "id_activo")).findFirst().ifPresent((a)->x.put("nombre", a.get("nombre")));
            r.put("activosConMasIncidencias", ranking);
        } catch (Problema ex) {
            r.put("activosConMasIncidencias", null);
        }
        try {
            r.put("cargaTecnicos", remoto.listar("atenciones", "carga", m("empresa", s.empresa(), "incidencias", lista.stream().map((i)->n(i, "id_incidencia")).toList())));
        } catch (Problema ex) {
            r.put("cargaTecnicos", null);
        }
        return r;
    }
    
    public Object auditoria(Sesion s) {
        s.exigir("ADMIN_EMPRESARIAL");
        Map<String, Object> result = m("incidencias", db.listar("audit.listar", m("empresa", s.empresa())));
        for (String svc : List.of("identidad", "inventario", "atenciones")) try {
            result.put(svc, remoto.listar(svc, "auditoria", m("empresa", s.empresa())));
        } catch (Problema ex) {
            result.put(svc, null);
        }
        return result;
    }
    
    public byte[] pdf(Sesion s, long id) {
        var i = ticket(s, id, false);
        ok(Set.of("RESUELTA", "CERRADA").contains(req(i, "estado")), "El PDF está disponible en incidencias resueltas o cerradas");
        byte[] pdf = reporte.generar(datosTicket(s, id, true));
        ev.auditar(s, "DESCARGAR_PDF", "incidencia", id);
        return pdf;
    }
    
    public Object internoDetalle(Map<String, Object> d) {
        long e = id(d, "empresa");
        var detalle = db.exigir("det.id", key(e, id(d, "detalle")));
        detalle.put("reportante_nombre", nombrePersona(e, "usuario", n(detalle, "id_reportante")));
        return detalle;
    }
    
    public Object internoTicket(Map<String, Object> d) {
        return db.exigir("inc.id", key(id(d, "empresa"), id(d, "incidencia")));
    }
    
    @SuppressWarnings("unchecked")
    public Object evento(Map<String, Object> d) {
        if (!ev.recibir(req(d, "clave"))) return m("ok", true);
        long e = id(d, "empresa");
        var c = (Map<String, Object>)d.get("contenido");
        long det = id(c, "detalle");
        var detalle = db.exigir("det.id", key(e, det));
        long id = n(detalle, "id_incidencia");
        var i = db.exigir("inc.lock", key(e, id));
        if (Set.of("CANCELADA", "CERRADA").contains(req(i, "estado"))) return m("ok", true);
        String actual = req(detalle, "estado");
        String nuevo = switch (req(d, "tipo")) {
        case "DETALLE_ASIGNADO" -> "ASIGNADA";
        case "DETALLE_INICIADO" -> "EN_ATENCION";
        case "DETALLE_RESUELTO" -> "RESUELTA";
        default -> throw Problema.invalido("Evento desconocido");
        };
        if (actual.equals("RESUELTA") || (nuevo.equals("ASIGNADA") && !actual.equals("PENDIENTE"))) return m("ok", true);
        db.cambiar("det.estado", m("empresa", e, "id", det, "estado", nuevo));
        if (nuevo.equals("RESUELTA")) ev.emitir(e, "inventario", "LIBERAR", m("activo", n(detalle, "id_activo"), "detalle", det, "solucionado", true));
        var n = db.exigir("det.conteo", key(e, id));
        String estado = ReglasIncidencia.estado(n(n, "total"), n(n, "resueltas"), n(n, "pendientes"), n(n, "iniciadas"), req(i, "estado"));
        transicion(i, estado, idOpt(c, "actor"), "Actualización de detalle #" + det);
        return m("ok", true);
    }
}
