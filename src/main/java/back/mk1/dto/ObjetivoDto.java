package back.mk1.dto;

import back.mk1.domain.Meta;
import back.mk1.domain.objetivos.Objetivo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Time;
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
        dto.setCategoria(o.getCategoria());
        dto.setMaxWeight(o.getMaxWeight());
        dto.setTargetWeight(o.getTargetWeight());
        dto.setTargetDistance(o.getTargetDistance());
        dto.setMaxDistance(o.getMaxDistance());
        dto.setTargetTime(o.getTargetTime());
        dto.setMaxTime(o.getMaxTime());
        dto.setTargetReps(o.getTargetReps());
        dto.setTargetSeries(o.getTargetSeries());
        dto.setType(o.getType());
        return dto;
    }

    public Objetivo toEntity() {
        Objetivo o = new Objetivo();
        o.setId(this.id);
        o.setType(this.type);
        if (this.deadline != null) o.setDeadline(Timestamp.valueOf(this.deadline));
        o.setNombre(this.nombre);
        o.setCategoria(this.categoria);
        o.setMaxWeight(this.maxWeight);
        o.setTargetWeight(this.targetWeight);
        o.setTargetDistance(this.targetDistance);
        o.setMaxDistance(this.maxDistance);
        o.setTargetTime(this.targetTime);
        o.setMaxTime(this.maxTime);
        o.setTargetReps(this.targetReps);
        o.setTargetSeries(this.targetSeries);
        if (this.metaId != null) {
            Meta meta = new Meta();
            meta.setId(this.metaId);
            o.setMeta(meta);
        }
        return o;
    }
}
