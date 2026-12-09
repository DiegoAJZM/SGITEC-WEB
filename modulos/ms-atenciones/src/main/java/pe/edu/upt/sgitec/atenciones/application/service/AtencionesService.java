// SGITEC WEB - AtencionesService
package pe.edu.upt.sgitec.atenciones.application.service;

import pe.edu.upt.sgitec.atenciones.domain.*;
import pe.edu.upt.sgitec.atenciones.domain.model.Archivo;
import pe.edu.upt.sgitec.atenciones.domain.model.AsignacionTecnica;
import pe.edu.upt.sgitec.atenciones.domain.ports.out.AtencionesRepositoryPort;
import pe.edu.upt.sgitec.atenciones.domain.ports.in.AtencionesUseCase;
import pe.edu.upt.sgitec.atenciones.domain.ports.out.AlmacenamientoPort;
import pe.edu.upt.sgitec.comun.domain.*;
import pe.edu.upt.sgitec.comun.domain.ports.out.*;
import pe.edu.upt.sgitec.comun.application.Eventos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.util.*;
import java.security.MessageDigest;
import static pe.edu.upt.sgitec.comun.domain.Datos.*;

@Service
@Transactional
public class AtencionesService implements AtencionesUseCase {
    private final AtencionesRepositoryPort db;
    private final ComunicacionPort remoto;
    private final Eventos ev;
    private final AlmacenamientoPort archivos;
    
    public AtencionesService(AtencionesRepositoryPort db, ComunicacionPort remoto, Eventos ev, AlmacenamientoPort archivos) {
        this.db = db;
        this.remoto = remoto;
        this.ev = ev;
        this.archivos = archivos;
    }
    
    private Map<String, Object> key(long e, long id) {
        return m("empresa", e, "id", id);
    }
    
    private Map<String, Object> detalle(long e, long id) {
        return remoto.consultar("incidencias", "detalle", m("empresa", e, "detalle", id));
    }
    
    private void permitido(Map<String, Object> d) {
        ok(!Set.of("CERRADA", "CANCELADA", "RESUELTA").contains(req(d, "estado_ticket")) && bool(d, "activo", false) && !Set.of("CANCELADA", "RESUELTA").contains(req(d, "estado")), "El detalle no está disponible para atención");
    }
    
    private List<Map<String, Object>> candidatos(long e, String cat) {
        return remoto.listar("identidad", "candidatos", m("empresa", e, "categoria", cat));
    }
    
    private long crearAsignacion(long e, Map<String, Object> d, Map<String, Object> tecnico, String motivo) {
        long det = n(d, "id_detalle");
        long inc = n(d, "id_incidencia");
        long a = db.insertar("asignacion.crear", m("empresa", e, "incidencia", inc, "detalle", det, "tecnico", n(tecnico, "id_afiliacion"), "motivo", motivo));
        ev.emitir(e, "incidencias", "DETALLE_ASIGNADO", m("detalle", det));
        ev.notificar(e, n(tecnico, "id_usuario"), null, "Nueva atención asignada", "Incidencia #" + inc + ", detalle #" + det);
        return a;
    }
    
    private Object auto(long e, long det) {
        db.listar("asignacion.lockEmpresa", m("empresa", e));
        var d = detalle(e, det);
        if (Set.of("CERRADA", "CANCELADA", "RESUELTA").contains(req(d, "estado_ticket")) || Set.of("CANCELADA", "RESUELTA").contains(req(d, "estado"))) return m("omitido", true);
        if (db.buscar("asignacion.vigente", m("empresa", e, "detalle", det)) != null) return m("existente", true);
        var cs = candidatos(e, req(d, "categoria"));
        var candidatosConCarga = cs.stream().map((c)->{
            long id = n(c, "id_afiliacion");
            return new ReglasAsignacion.Candidato(id, n(db.exigir("asignacion.carga", m("empresa", e, "tecnico", id)), "cantidad"));
        }).toList();
        var elegido = ReglasAsignacion.elegir(candidatosConCarga);
        Map<String, Object> mejor = elegido.isEmpty() ? null : cs.stream().filter((c)->n(c, "id_afiliacion") == elegido.get().afiliacion()).findFirst().orElseThrow();
        if (mejor == null) {
            ev.notificar(e, null, "SUPERVISOR", "Asignación pendiente", "No existe técnico elegible para detalle #" + det);
            ev.notificar(e, null, "ADMIN_EMPRESARIAL", "Asignación pendiente", "No existe técnico elegible para detalle #" + det);
            return m("pendiente", true);
        }
        long a = crearAsignacion(e, d, mejor, "Asignación automática");
        ev.auditar(e, null, "ASIGNAR", "asignacion", a);
        return m("idAsignacion", a);
    }
    
    private Object nombrePersona(long empresa, String campo, long id) {
        try {
            return remoto.consultar("identidad", "nombre", m("empresa", empresa, campo, id)).get("nombre");
        } catch (Problema ex) {
            return null;
        }
    }

    public Object listar(Sesion s, Long incidencia) {
        s.exigir("TECNICO", "ADMIN_EMPRESARIAL", "SUPERVISOR");
        long e = s.empresa();
        var rs = db.listar("asignacion.listar", m("empresa", e, "tecnico", s.es("TECNICO") ? s.afiliacion() : null, "incidencia", incidencia));
        for (var a : rs) {
            a.put("tecnico_nombre", nombrePersona(e, "afiliacion", n(a, "id_tecnico_afiliacion")));
            try {
                a.put("detalle", detalle(e, n(a, "id_detalle")));
            } catch (Problema p) {
                a.put("detalleNoDisponible", true);
            }
            a.put("atencionAbierta", db.buscar("atencion.abierta", m("empresa", e, "asignacion", n(a, "id_asignacion"))));
        }
        return rs;
    }
    
    private AsignacionTecnica asignacionTecnico(Sesion s, long id) {
        s.exigir("TECNICO");
        var a = db.bloquearAsignacion(key(s.empresa(), id));
        if (a.idTecnicoAfiliacion() != s.afiliacion()) throw new Problema(403, "Atención no asignada a tu cuenta");
        return a;
    }
    
    public Object iniciar(Sesion s, long id) {
        var a = asignacionTecnico(s, id);
        ok(a.vigente(), "La asignación ha finalizado");
        long e = s.empresa();
        long det = a.idDetalle();
        permitido(detalle(e, det));
        var p = m("empresa", e, "asignacion", id);
        var anterior = db.buscarAtencionAbierta(p);
        long at = anterior == null ? db.insertar("atencion.crear", p) : anterior.idAtencion();
        if (a.estado().equals("ASIGNADA")) {
            db.cambiar("asignacion.estado", m("empresa", e, "id", id, "estado", "EN_ATENCION", "motivo", null));
            ev.emitir(e, "incidencias", "DETALLE_INICIADO", m("detalle", det, "actor", s.idUsuario()));
        }
        ev.auditar(s, "INICIAR", "atencion", at);
        return m("idAtencion", at);
    }
    
    public Object registrar(Sesion s, long id, Map<String, Object> d) {
        var a = asignacionTecnico(s, id);
        long e = s.empresa();
        long det = a.idDetalle();
        String clave = req(d, "claveSolicitud");
        if (clave.length() > 100) throw Problema.invalido("Clave inválida");
        var previo = db.buscarAtencionPorClave(m("empresa", e, "asignacion", id, "clave", clave));
        if (previo != null) return m("idAtencion", previo.idAtencion(), "repetida", true);
        ok(a.estado().equals("EN_ATENCION"), "Inicia la atención primero");
        permitido(detalle(e, det));
        var abierta = db.exigirAtencionAbierta(m("empresa", e, "asignacion", id));
        long at = abierta.idAtencion();
        long tipo = id(d, "idTipoMantenimiento");
        ok(bool(db.exigir("catalogo.id", key(e, tipo)), "habilitado", false), "Tipo de mantenimiento deshabilitado");
        boolean solucionado = bool(d, "solucionado", false);
        db.cambiar("atencion.registrar", m("empresa", e, "id", at, "tipo", tipo, "diagnostico", req(d, "diagnostico"), "acciones", req(d, "acciones"), "resultado", req(d, "resultado"), "solucionado", solucionado, "clave", clave));
        if (solucionado) {
            db.cambiar("asignacion.estado", m("empresa", e, "id", id, "estado", "FINALIZADA", "motivo", null));
            ev.emitir(e, "incidencias", "DETALLE_RESUELTO", m("detalle", det, "actor", s.idUsuario()));
        } else ev.emitir(e, "incidencias", "DETALLE_INICIADO", m("detalle", det, "actor", s.idUsuario()));
        ev.auditar(s, "REGISTRAR_RESULTADO", "atencion", at);
        return m("idAtencion", at, "solucionado", solucionado, "sincronizacion", "Pendiente de confirmación en Incidencias");
    }
    
    public Object reasignar(Sesion s, long id, Map<String, Object> d) {
        s.exigir("ADMIN_EMPRESARIAL", "SUPERVISOR");
        long e = s.empresa();
        db.listar("asignacion.lockEmpresa", m("empresa", e));
        var a = db.bloquearAsignacion(key(e, id));
        ok(a.estado().equals("ASIGNADA"), "Solo se reasignan detalles no iniciados");
        var det = detalle(e, a.idDetalle());
        permitido(det);
        long nuevo = id(d, "idTecnicoAfiliacion");
        ok(nuevo != a.idTecnicoAfiliacion(), "Selecciona otro técnico");
        String motivo = req(d, "motivo");
        var tec = candidatos(e, req(det, "categoria")).stream().filter((x)->n(x, "id_afiliacion") == nuevo).findFirst().orElseThrow(()->Problema.invalido("Técnico no elegible"));
        db.cambiar("asignacion.estado", m("empresa", e, "id", id, "estado", "CANCELADA", "motivo", motivo));
        long nueva = crearAsignacion(e, det, tec, motivo);
        ev.auditar(s, "REASIGNAR", "asignacion", nueva);
        return m("idAsignacion", nueva);
    }
    
    public Object catalogo(Sesion s) {
        return db.listar("catalogo", m("empresa", s.empresa()));
    }
    
    public Object habilitar(Sesion s, long id, Map<String, Object> d) {
        s.exigir("ADMIN_EMPRESARIAL");
        long e = s.empresa();
        db.exigir("catalogo.id", key(e, id));
        db.cambiar("catalogo.estado", m("empresa", e, "id", id, "habilitado", bool(d, "habilitado", true)));
        ev.auditar(s, "CATALOGO", "tipo_mantenimiento", id);
        return m("ok", true);
    }
    
    private void permisoEvidencia(Sesion s, long inc, Long det) {
        long e = s.empresa();
        var ticket = remoto.consultar("incidencias", "ticket", m("empresa", e, "incidencia", inc));
        if (det != null) {
            var d = detalle(e, det);
            ok(n(d, "id_incidencia") == inc, "Detalle no pertenece a la incidencia");
        }
        if (s.es("ADMIN_EMPRESARIAL", "SUPERVISOR")) return;
        if (s.es("EMPLEADO") && n(ticket, "id_reportante") == s.idUsuario()) return;
        if (s.es("TECNICO") && det != null && db.buscar("asignacion.permiso", m("empresa", e, "incidencia", inc, "detalle", det, "tecnico", s.afiliacion())) != null) return;
        throw new Problema(403, "No tienes permiso sobre esta evidencia");
    }
    
    public Object adjuntar(Sesion s, long inc, Long det, Long at, String nombre, byte[] bytes) {
        permisoEvidencia(s, inc, det);
        long e = s.empresa();
        if (at != null) {
            var a = db.exigir("atencion.id", key(e, at));
            ok(det != null && n(a, "id_incidencia") == inc && n(a, "id_detalle") == det, "La atención no pertenece al detalle");
        }
        String limpio = nombre.replaceAll("[\\/\\\\]", "_").replaceAll("[\\p{Cntrl}]", "");
        if (limpio.length() > 180 || limpio.isBlank()) throw Problema.invalido("Nombre de archivo inválido");
        String mime = ValidarEvidencia.mime(limpio, bytes);
        String sha;
        try {
            sha = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
        String clave = archivos.guardar(bytes);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization(){
            
            public void afterCompletion(int status) {
                if (status != STATUS_COMMITTED) archivos.eliminar(clave);
            }
        });
        long id = db.insertar("evidencia.crear", m("empresa", e, "incidencia", inc, "detalle", det, "atencion", at, "usuario", s.idUsuario(), "nombre", limpio, "clave", clave, "mime", mime, "tamano", bytes.length, "sha", sha));
        ev.auditar(s, "ADJUNTAR", "evidencia", id);
        return m("idEvidencia", id);
    }
    
    private void permisoLecturaEvidencia(Sesion s, long inc, Long det) {
        if (s.es("TECNICO") && det == null && db.buscar("asignacion.permisoTicket", m("empresa", s.empresa(), "incidencia", inc, "tecnico", s.afiliacion())) != null) return;
        permisoEvidencia(s, inc, det);
    }

    public Object evidencias(Sesion s, long inc, Long det) {
        // El técnico ve sus detalles y las evidencias generales del reportante.
        permisoEvidencia(s, inc, det);
        return db.listar(s.es("TECNICO") ? "evidencia.listarTecnico" : "evidencia.listar", m("empresa", s.empresa(), "incidencia", inc, "detalle", det));
    }
    
    public Archivo descargar(Sesion s, long id) {
        var a = db.exigirEvidenciaActiva(key(s.empresa(), id));
        permisoLecturaEvidencia(s, a.idIncidencia(), a.idDetalle());
        ev.auditar(s, "DESCARGAR", "evidencia", id);
        return new Archivo(a.nombreOriginal(), a.tipoMime(), archivos.recuperar(a.claveAlmacenamiento()));
    }
    
    @SuppressWarnings("unchecked")
    public Object evento(Map<String, Object> d) {
        if (!ev.recibir(req(d, "clave"))) return m("ok", true);
        long e = id(d, "empresa");
        var c = (Map<String, Object>)d.get("contenido");
        long det = id(c, "detalle");
        return switch (req(d, "tipo")) {
        case "ASIGNAR" -> auto(e, det);
        case "CANCELAR" -> {
            db.listar("asignacion.lockEmpresa", m("empresa", e));
            db.cambiar("asignacion.cancelarDetalle", m("empresa", e, "detalle", det));
            yield m("ok", true);
        }
        default -> throw Problema.invalido("Evento desconocido");
        };
    }
    
    public Object ticket(Map<String, Object> d) {
        long e = id(d, "empresa");
        var filas = db.listar("atencion.ticket", m("empresa", e, "incidencia", id(d, "incidencia")));
        for (var fila : filas) fila.put("tecnico_nombre", nombrePersona(e, "afiliacion", n(fila, "id_tecnico_afiliacion")));
        return filas;
    }
    
    public Object carga(Map<String, Object> d) {
        var ids = ids(d, "incidencias");
        if (ids.isEmpty()) return List.of();
        return db.listar("asignacion.cargaFiltrada", m("empresa", id(d, "empresa"), "ids", ids));
    }
    @Override
    public Object auditoriaInterna(long idEmpresa) {
        return db.listar("audit.listar", m("empresa", idEmpresa));
    }
}
