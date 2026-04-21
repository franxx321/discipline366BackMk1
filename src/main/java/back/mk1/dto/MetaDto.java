package back.mk1.dto;

import back.mk1.domain.Meta;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;
import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MetaDto {
    private Long id;
    private Long usuarioId;
    private List<Long> objetivoIds;
    private String nombre;
    private Integer currentStreak;
    private Timestamp lastStreakDay;

    public static MetaDto fromEntity(Meta m) {
        if (m == null) return null;
        MetaDto dto = new MetaDto();
        dto.setId(m.getId());
        dto.setNombre(m.getNombre());
        dto.setCurrentStreak(m.getCurrentStreak());
        dto.setLastStreakDay(m.getLastStreakDay());
        if (m.getUsuario() != null) dto.setUsuarioId(m.getUsuario().getId());
        if (m.getObjetivos() != null) dto.setObjetivoIds(m.getObjetivos().stream().map(o -> o.getId()).collect(Collectors.toList()));
        return dto;
    }

    public Meta toEntity() {
        Meta m = new Meta();
        m.setId(id);
        m.setNombre(nombre);
        m.setCurrentStreak(currentStreak);
        m.setLastStreakDay(lastStreakDay);
        // usuario and objetivos associations must be resolved by service/controller if needed
        return m;
    }
}
