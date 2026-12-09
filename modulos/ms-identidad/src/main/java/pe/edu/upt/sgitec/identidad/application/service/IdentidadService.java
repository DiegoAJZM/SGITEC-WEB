// SGITEC WEB - IdentidadService
package pe.edu.upt.sgitec.identidad.application.service;

import pe.edu.upt.sgitec.comun.domain.*;
import pe.edu.upt.sgitec.comun.domain.ports.out.*;
import pe.edu.upt.sgitec.comun.application.Eventos;
import pe.edu.upt.sgitec.identidad.domain.ports.out.IdentidadRepositoryPort;
import pe.edu.upt.sgitec.identidad.domain.ports.in.IdentidadUseCase;
import pe.edu.upt.sgitec.identidad.domain.ports.out.TokenPort;
import pe.edu.upt.sgitec.identidad.domain.ports.out.PasswordPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import static pe.edu.upt.sgitec.comun.domain.Datos.*;

@Service
@Transactional
public class IdentidadService implements IdentidadUseCase {
    private final IdentidadRepositoryPort db;
    private final Eventos ev;
    private final TokenPort jwt;
    private final PasswordPort encoder;
    
    public IdentidadService(IdentidadRepositoryPort db, Eventos ev, TokenPort jwt, PasswordPort encoder) {
        this.db = db;
        this.ev = ev;
        this.jwt = jwt;
        this.encoder = encoder;
    }
    
    private String password(Map<String, Object> d, String k) {
        Object v = d.get(k);
        if (!(v instanceof String p) || p.isEmpty()) throw Problema.invalido("Contraseña requerida");
        return p;
    }
    
    private String clave(Map<String, Object> d, String k) {
        String p = password(d, k);
        if (p.length() < 12 || p.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) throw Problema.invalido("Contraseña: mínimo 12 caracteres y máximo 72 bytes");
        return p;
    }
    
    private Map<String, Object> sesion(long u, Long empresa) {
        var global = db.buscar("global", m("usuario", u));
        Long a = null;
        String rol;
        if (empresa == null && global != null) rol = "SUPER_ADMIN"; else {
            var afiliaciones = db.listar("afiliaciones", m("usuario", u));
            final Long empresaElegida = empresa;
            var seleccion = afiliaciones.stream().filter((x)->empresaElegida == null || n(x, "id_empresa") == empresaElegida).findFirst().orElseThrow(()->new Problema(403, "Sin afiliación empresarial activa"));
            a = n(seleccion, "id_afiliacion");
            empresa = n(seleccion, "id_empresa");
            rol = req(seleccion, "rol");
        }
        String jti = UUID.randomUUID().toString();
        db.cambiar("sesion.crear", m("usuario", u, "empresa", empresa, "afiliacion", a, "jti", jti));
        return m("token", jwt.crear(u, jti), "idUsuario", u, "idEmpresa", empresa, "idAfiliacion", a, "rol", rol);
    }
    
    public Object login(Map<String, Object> d) {
        var u = db.buscarUsuarioPorLogin(m("login", req(d, "login")));
        if (u == null || !u.habilitado() || !encoder.matches(password(d, "clave"), u.claveHash())) throw new Problema(401, "Usuario o contraseña incorrectos");
        long id = u.idUsuario();
        var result = sesion(id, idOpt(d, "idEmpresa"));
        ev.auditar(idOpt(result, "idEmpresa"), id, "LOGIN", "sesion", null);
        return result;
    }
    
    public Map<String, Object> contexto(String token) {
        var r = db.buscar("sesion.buscar", jwt.verificar(token));
        if (r == null) throw new Problema(401, "Sesión revocada o empresa no activa");
        return m("idUsuario", r.get("id_usuario"), "idEmpresa", r.get("id_empresa"), "idAfiliacion", r.get("id_afiliacion"), "rol", r.get("rol"));
    }
    
    public Object perfil(Sesion s) {
        return m("usuario", db.exigir("usuario.id", m("usuario", s.idUsuario())), "afiliaciones", db.listar("afiliaciones", m("usuario", s.idUsuario())), "rol", s.rol(), "idEmpresa", s.idEmpresa(), "apariencia", s.idEmpresa() == null ? null : db.buscar("apariencia.buscar", m("empresa", s.empresa())), "whatsapp", s.idEmpresa() == null ? null : db.buscar("whatsapp.perfil", m("empresa", s.empresa(), "usuario", s.idUsuario())));
    }

    public Object guardarApariencia(Sesion s, Map<String, Object> d) {
        s.exigir("ADMIN_EMPRESARIAL");
        long empresa = s.empresa();
        String color = req(d, "color").toUpperCase(Locale.ROOT);
        if (!color.matches("#[0-9a-fA-F]{6}")) throw Problema.invalido("Color hexadecimal inválido");
        String logo = opt(d, "logo");
        if (logo != null) logo = validarLogo(logo);
        db.cambiar("apariencia.guardar", m("empresa", empresa, "color", color, "logo", logo));
        ev.auditar(s, "EDITAR", "empresa_apariencia", empresa);
        return db.exigir("apariencia.buscar", m("empresa", empresa));
    }

    private String validarLogo(String logo) {
        String prefijo = "data:image/png;base64,";
        try {
            if (!logo.startsWith(prefijo) || logo.length() > 1500000) throw new IllegalArgumentException();
            byte[] bytes = Base64.getDecoder().decode(logo.substring(prefijo.length()));
            try (var entrada = javax.imageio.ImageIO.createImageInputStream(new java.io.ByteArrayInputStream(bytes))) {
                if (entrada == null) throw new IllegalArgumentException();
                var lectores = javax.imageio.ImageIO.getImageReaders(entrada);
                if (!lectores.hasNext()) throw new IllegalArgumentException();
                var lector = lectores.next();
                try {
                    lector.setInput(entrada, true, true);
                    if (!lector.getFormatName().equalsIgnoreCase("png") || lector.getWidth(0) > 512 || lector.getHeight(0) > 512) throw new IllegalArgumentException();
                    var imagen = lector.read(0);
                    var salida = new java.io.ByteArrayOutputStream();
                    javax.imageio.ImageIO.write(imagen, "png", salida);
                    String resultado = prefijo + Base64.getEncoder().encodeToString(salida.toByteArray());
                    if (resultado.length() > 1500000) throw new IllegalArgumentException();
                    return resultado;
                } finally { lector.dispose(); }
            }
        } catch (Exception ex) { throw Problema.invalido("Logo inválido: PNG de hasta 512 x 512 píxeles"); }
    }

    public Object whatsapp(Sesion s, Map<String, Object> d) {
        long e = s.empresa();
        String numero = texto(d, "numero").replaceAll("[\\s()-]", "");
        if (numero.startsWith("+")) numero = numero.substring(1);
        boolean autorizado = bool(d, "autorizado", false);
        if (numero.isEmpty() && !autorizado) {
            db.cambiar("whatsapp.eliminar", m("empresa", e, "usuario", s.idUsuario()));
        } else {
            if (!numero.matches("[1-9][0-9]{7,14}")) throw Problema.invalido("Ingresa el número con código de país, por ejemplo +51912345678");
            db.cambiar("whatsapp.guardar", m("empresa", e, "usuario", s.idUsuario(), "numero", numero, "autorizado", autorizado));
        }
        return m("ok", true);
    }

    public Object nombreInterno(Map<String, Object> d) {
        long e = id(d, "empresa");
        Long u = idOpt(d, "usuario"), a = idOpt(d, "afiliacion");
        if ((u == null) == (a == null)) throw Problema.invalido("Indica usuario o afiliación");
        var fila = db.buscar("nombre.interno", m("empresa", e, "usuario", u, "afiliacion", a));
        return m("nombre", fila == null ? null : fila.get("nombre"));
    }
    
    public Object cambiarClave(Sesion s, String token, Map<String, Object> d) {
        var h = db.exigir("usuario.hash", m("usuario", s.idUsuario()));
        if (!encoder.matches(password(d, "actual"), req(h, "clave_hash"))) throw Problema.invalido("Contraseña actual incorrecta");
        db.cambiar("clave.cambiar", m("usuario", s.idUsuario(), "hash", encoder.encode(clave(d, "nueva"))));
        db.cambiar("sesion.revocarTodas", m("usuario", s.idUsuario()));
        ev.auditar(s, "CAMBIAR_CLAVE", "usuario", s.idUsuario());
        return m("mensaje", "Contraseña actualizada. Vuelve a iniciar sesión.");
    }
    
    public Object cambiarEmpresa(Sesion s, String token, Map<String, Object> d) {
        var nueva = sesion(s.idUsuario(), id(d, "idEmpresa"));
        db.cambiar("sesion.revocar", jwt.verificar(token));
        return nueva;
    }
    
    public Object salir(String token) {
        var p = jwt.verificar(token);
        db.cambiar("sesion.revocar", p);
        return m("mensaje", "Sesión cerrada");
    }
    
    private String validarCorreo(Map<String, Object> d, String campo) {
        String correo = req(d, campo).toLowerCase(Locale.ROOT);
        if (correo.length() > 130) throw Problema.invalido("Correo demasiado largo: " + campo);
        if (!correo.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) throw Problema.invalido("Correo inválido: " + campo);
        return correo;
    }

    private long crearUsuario(Map<String, Object> d) {
        String correo = validarCorreo(d, "correo");
        return db.insertar("usuario.crear", m("nombre", req(d, "nombre"), "apellido", req(d, "apellido"), "login", req(d, "usuario").toLowerCase(Locale.ROOT), "correo", correo, "hash", encoder.encode(clave(d, "clave")), "documento", opt(d, "documento")));
    }
    
    public Object solicitar(Map<String, Object> d) {
        String ruc = req(d, "ruc");
        if (!ruc.matches("[0-9]{11}")) throw Problema.invalido("RUC de 11 dígitos requerido");
        String correoEmpresa = validarCorreo(d, "correoEmpresa");
        long e = db.insertar("empresa.crear", m("ruc", ruc, "nombre", req(d, "razonSocial"), "correo", correoEmpresa, "tipo", opcion(d, "tipoEmpresa", "EDUCACION", "COMERCIO", "INDUSTRIA", "SERVICIOS", "SALUD", "TECNOLOGIA", "SECTOR_PUBLICO", "OTRO")));
        long u = crearUsuario(d);
        db.insertar("afiliacion.crear", m("empresa", e, "usuario", u, "rol", "ADMIN_EMPRESARIAL", "estado", "PENDIENTE"));
        long id = db.insertar("solicitud.crear", m("empresa", e, "usuario", u));
        ev.auditar(e, u, "SOLICITAR", "empresa", e);
        ev.notificar(null, null, "SUPER_ADMIN", "Nueva solicitud empresarial", "Solicitud #" + id);
        return m("idSolicitud", id, "mensaje", "Solicitud pendiente de aprobación");
    }
    
    public Object empresas(Sesion s) {
        s.exigir("SUPER_ADMIN");
        return m("empresas", db.listar("empresa.listar", m()), "solicitudes", db.listar("empresa.solicitudes", m()));
    }
    
    public Object resolver(Sesion s, long id, Map<String, Object> d) {
        s.exigir("SUPER_ADMIN");
        var sol = db.bloquearSolicitudPendiente(m("id", id));
        boolean aprobar = bool(d, "aprobar", false);
        String motivo = aprobar ? opt(d, "motivo") : req(d, "motivo");
        long e = sol.idEmpresa();
        long u = sol.idSolicitante();
        db.cambiar("solicitud.resolver", m("id", id, "estado", aprobar ? "APROBADA" : "RECHAZADA", "actor", s.idUsuario(), "motivo", motivo));
        db.cambiar("empresa.estado", m("empresa", e, "estado", aprobar ? "ACTIVA" : "RECHAZADA"));
        if (aprobar) db.cambiar("afiliacion.aprobar", m("empresa", e, "usuario", u));
        ev.auditar(e, s.idUsuario(), aprobar ? "APROBAR" : "RECHAZAR", "empresa", e);
        ev.notificar(e, u, null, "Solicitud " + (aprobar ? "aprobada" : "rechazada"), aprobar ? "Ya puedes ingresar a SGITEC" : motivo);
        return m("mensaje", "Solicitud actualizada");
    }
    
    public Object tipoEmpresa(Sesion s, long id, Map<String, Object> d) {
        s.exigir("SUPER_ADMIN");
        String tipo = opcion(d, "tipoEmpresa", "EDUCACION", "COMERCIO", "INDUSTRIA", "SERVICIOS", "SALUD", "TECNOLOGIA", "SECTOR_PUBLICO", "OTRO");
        if (db.cambiar("empresa.tipo", m("empresa", id, "tipo", tipo)) == 0) throw new Problema(404, "Empresa no encontrada");
        ev.auditar(id, s.idUsuario(), "CLASIFICAR", "empresa", id);
        return m("tipoEmpresa", tipo);
    }

    public Object estadoEmpresa(Sesion s, long id, Map<String, Object> d) {
        s.exigir("SUPER_ADMIN");
        db.bloquearEmpresaGestionable(m("empresa", id));
        String estado = bool(d, "activo", true) ? "ACTIVA" : "SUSPENDIDA";
        db.cambiar("empresa.estado", m("empresa", id, "estado", estado));
        ev.auditar(id, s.idUsuario(), estado, "empresa", id);
        return m("estado", estado);
    }
    
    public Object personal(Sesion s) {
        s.exigir("ADMIN_EMPRESARIAL", "SUPERVISOR");
        return db.listar("personal.listar", m("empresa", s.empresa()));
    }
    
    public Object guardarPersonal(Sesion s, Long id, Map<String, Object> d) {
        s.exigir("ADMIN_EMPRESARIAL");
        long e = s.empresa();
        String rol = opcion(d, "rol", "EMPLEADO", "TECNICO", "SUPERVISOR");
        long a;
        long u;
        if (id == null) {
            u = crearUsuario(d);
            a = db.insertar("afiliacion.crear", m("empresa", e, "usuario", u, "rol", rol, "estado", "ACTIVA"));
        } else {
            var p = db.exigir("personal.buscar", m("empresa", e, "id", id));
            ok(!req(p, "rol").equals("ADMIN_EMPRESARIAL"), "No puedes modificar al administrador");
            u = n(p, "id_usuario");
            a = id;
            db.cambiar("personal.actualizar", m("usuario", u, "nombre", req(d, "nombre"), "apellido", req(d, "apellido")));
            db.cambiar("personal.rol", m("empresa", e, "id", a, "rol", rol));
        }
        if (rol.equals("TECNICO")) {
            db.cambiar("perfil.crear", m("id", a, "disponible", bool(d, "disponible", true)));
            db.cambiar("especialidades.limpiar", m("id", a));
            Object x = d.get("especialidades");
            if (x instanceof List<?> lista) for (String cod : new LinkedHashSet<>(lista.stream().map(Object::toString).toList())) ok(db.cambiar("especialidad.asignar", m("id", a, "codigo", cod)) == 1, "Especialidad inválida: " + cod);
        } else db.cambiar("perfil.desactivar", m("id", a));
        ev.auditar(s, id == null ? "CREAR" : "EDITAR", "afiliacion", a);
        return m("idAfiliacion", a);
    }
    
    public Object estadoPersonal(Sesion s, long id, Map<String, Object> d) {
        s.exigir("ADMIN_EMPRESARIAL");
        var p = db.exigir("personal.buscar", m("empresa", s.empresa(), "id", id));
        ok(id != s.afiliacion() && !req(p, "rol").equals("ADMIN_EMPRESARIAL"), "No puedes suspender al administrador");
        db.cambiar("personal.estado", m("empresa", s.empresa(), "id", id, "estado", bool(d, "activo", true) ? "ACTIVA" : "SUSPENDIDA"));
        ev.auditar(s, "ESTADO", "afiliacion", id);
        return m("ok", true);
    }
    
    public Object especialidades(Sesion s) {
        s.empresa();
        return db.listar("especialidades.listar", m());
    }
    
    public Object notificaciones(Sesion s) {
        return db.listar("notificacion.listar", m("usuario", s.idUsuario(), "empresa", s.idEmpresa()));
    }
    
    public Object leer(Sesion s, long id) {
        ok(db.cambiar("notificacion.leer", m("id", id, "usuario", s.idUsuario(), "empresa", s.idEmpresa())) == 1, "Notificación no disponible");
        return m("ok", true);
    }
    
    public Object candidatos(Map<String, Object> d) {
        return db.listar("candidatos", m("empresa", id(d, "empresa"), "categoria", req(d, "categoria")));
    }
    
    @SuppressWarnings("unchecked")
    public Object evento(Map<String, Object> d) {
        String clave = req(d, "clave");
        if (!ev.recibir(clave)) return m("ok", true);
        if (!req(d, "tipo").equals("NOTIFICAR")) throw Problema.invalido("Evento desconocido");
        Long e = idOpt(d, "empresa");
        var c = (Map<String, Object>)d.get("contenido");
        Long u = idOpt(c, "usuario");
        String rol = opt(c, "rol");
        List<Map<String, Object>> destinos = u != null ? List.of(m("id_usuario", u)) : e == null ? db.listar("global.destinatarios", m()) : db.listar("destinatarios", m("empresa", e, "rol", rol));
        for (var dest : destinos) db.cambiar("notificacion.insertar", m("usuario", dest.get("id_usuario"), "empresa", e, "clave", clave, "titulo", req(c, "titulo"), "mensaje", req(c, "mensaje")));
        String estado = opt(c, "estadoIncidencia");
        if (e != null && u != null && estado != null && Set.of("RESUELTA", "CERRADA").contains(estado)) {
            db.cambiar("whatsapp.encolar", m("clave", clave, "empresa", e, "usuario", u, "incidencia", id(c, "incidencia"), "estado", estado));
        }
        return m("ok", true);
    }
    @Override
    public Object auditoriaInterna(long idEmpresa) {
        return db.listar("audit.listar", m("empresa", idEmpresa));
    }

    @Override
    public Object auditoria(Sesion s) {
        s.exigir("ADMIN_EMPRESARIAL");
        return auditoriaInterna(s.empresa());
    }
}
