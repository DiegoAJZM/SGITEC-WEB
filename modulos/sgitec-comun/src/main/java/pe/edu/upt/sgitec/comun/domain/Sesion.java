package pe.edu.upt.sgitec.comun.domain;

public record Sesion(long idUsuario, Long idEmpresa, Long idAfiliacion, String rol) {
    public long empresa() {
        if (idEmpresa == null) throw new Problema(403,"Selecciona una empresa activa");
        return idEmpresa;
    }
    public long afiliacion() { if (idAfiliacion == null) throw new Problema(403,"Sin afiliación"); return idAfiliacion; }
    public boolean es(String... roles) { for (String r:roles) if (r.equals(rol)) return true; return false; }
    public void exigir(String... roles) { if (!es(roles)) throw new Problema(403,"No tienes permisos para esta operación"); }
}
