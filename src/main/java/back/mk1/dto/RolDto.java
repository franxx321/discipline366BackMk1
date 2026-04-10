package back.mk1.dto;

import back.mk1.domain.Rol;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RolDto {
    private Long id;
    private String nombre;
    private List<Long> permisoIds;

    public static RolDto fromEntity(Rol r) {
        if (r == null) return null;
        RolDto dto = new RolDto();
        dto.setId(r.getId());
        dto.setNombre(r.getNombre());
        if (r.getPermisos() != null) dto.setPermisoIds(r.getPermisos().stream().map(p -> p.getId()).collect(Collectors.toList()));
        return dto;
    }

    public Rol toEntity() {
        Rol r = new Rol();
        r.setId(this.id);
        r.setNombre(this.nombre);
        // permisos must be set by service/controller if needed
        return r;
    }
}

