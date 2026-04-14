package back.mk1.dto;

import back.mk1.domain.Meta;
import back.mk1.domain.Objetivo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;
import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ObjetivoDto {
    private Long id;
    private String type;
    private String deadline;
    private Long metaId;
    private List<Long> registroIds;
    private String nombre;
    private String categoria;
    private Boolean maxWeight;
    private Float targetWeight;
    private Float targetDistance;
    private Boolean maxDistance;
    private Long targetTime;
    private Boolean maxTime;
    private Integer targetReps;
    private Integer targetSeries;

    public static ObjetivoDto fromEntity(Objetivo o) {
        if (o == null) return null;
        ObjetivoDto dto = new ObjetivoDto();
        dto.setId(o.getId());
        if (o.getDeadline() != null) dto.setDeadline(o.getDeadline().toString());
        if (o.getMeta() != null) dto.setMetaId(o.getMeta().getId());
        if (o.getRegistros() != null) dto.setRegistroIds(o.getRegistros().stream().map(r -> r.getId()).collect(Collectors.toList()));
        dto.setNombre(o.getNombre());

        return dto;
    }

    public Objetivo toEntity() {
        Objetivo o = new Objetivo();
        o.setId(this.id);
        if (this.deadline != null) o.setDeadline(Timestamp.valueOf(this.deadline));
        o.setNombre(this.nombre);
        if (this.metaId != null) {
            Meta meta = new Meta();
            meta.setId(this.metaId);
            o.setMeta(meta);
        }
        return o;
    }
}
