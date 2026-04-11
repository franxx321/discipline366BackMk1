package back.mk1.dto;

import back.mk1.domain.Meta;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MetaLightDto {
    private Long id;
    private String nombre;

    public static MetaLightDto fromEntity(Meta m) {
        if (m == null) return null;
        MetaLightDto dto = new MetaLightDto();
        dto.setId(m.getId());
        dto.setNombre(m.getNombre());
        return dto;
    }
}

