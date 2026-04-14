package back.mk1.dto;

import back.mk1.domain.Meta;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MetaLightDto {
    private Long id;
    private String nombre;
    private int currentStreak;
    private Timestamp lastStreakDay;

    public static MetaLightDto fromEntity(Meta m) {
        if (m == null) return null;
        MetaLightDto dto = new MetaLightDto();
        dto.setId(m.getId());
        dto.setNombre(m.getNombre());
        dto.setCurrentStreak(m.getCurrentStreak());
        dto.setLastStreakDay(m.getLastStreakDay());
        return dto;
    }
}
