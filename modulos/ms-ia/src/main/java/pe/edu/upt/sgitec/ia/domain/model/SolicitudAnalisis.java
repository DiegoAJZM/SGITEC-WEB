package pe.edu.upt.sgitec.ia.domain.model;

public record SolicitudAnalisis(String descripcion, String proveedor, String contexto) {
    public SolicitudAnalisis(String descripcion) { this(descripcion, null, null); }
}
