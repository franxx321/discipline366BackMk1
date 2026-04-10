package back.mk1.dto;

import back.mk1.domain.Premio;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PremioDto {
    private Long id;
    private String nombre;
    private String descripcion;

    public static PremioDto fromEntity(Premio p) {
        if (p == null) return null;
        PremioDto dto = new PremioDto();
        dto.setId(p.getId());
        dto.setNombre(p.getNombre());
        dto.setDescripcion(p.getDescripcion());
        return dto;
    }

    public Premio toEntity() {
        Premio p = new Premio();
        p.setId(this.id);
        p.setNombre(this.nombre);
        p.setDescripcion(this.descripcion);
        return p;
    }
}

