package pe.edu.upt.sgitec.identidad.infrastructure.persistence.entity;

import java.util.Map;
import pe.edu.upt.sgitec.identidad.domain.model.PerfilTecnico;
import pe.edu.upt.sgitec.comun.infrastructure.persistence.FilaJdbc;

/** Registro JDBC de la tabla perfil_tecnico; no es una entidad JPA. */
public record PerfilTecnicoEntity(
        Long idAfiliacion,
        Boolean disponible
) {
    public static PerfilTecnicoEntity desdeFila(Map<String, Object> fila) {
        return new PerfilTecnicoEntity(
                FilaJdbc.enteroLargo(fila, "id_afiliacion"),
                FilaJdbc.booleano(fila, "disponible"));
    }

    public PerfilTecnico aModelo() {
        return new PerfilTecnico(idAfiliacion, disponible);
    }
}
