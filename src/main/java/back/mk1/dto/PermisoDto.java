package back.mk1.dto;

import back.mk1.domain.Permiso;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PermisoDto {
    private Long id;
    private String nombre;

    public static PermisoDto fromEntity(Permiso p) {
        if (p == null) return null;
        PermisoDto dto = new PermisoDto();
        dto.setId(p.getId());
        dto.setNombre(p.getNombre());
        return dto;
    }

    public Permiso toEntity() {
        Permiso p = new Permiso();
        p.setId(this.id);
        p.setNombre(this.nombre);
        return p;
    }
}

