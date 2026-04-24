package back.mk1.dto;

import back.mk1.domain.Meta;
import back.mk1.domain.Objetivo;
import back.mk1.domain.ObjetivoType;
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
    private String streakDeadline;
    private String completionDeadline;
    private Long metaId;
    private List<Long> registroIds;
    private String nombre;
    private String unit;
    private Integer weekRep;
    private Integer dayMask;
    private String startDate;
    private Float targetValue;
    
    public static ObjetivoDto fromEntity(Objetivo o) {
        if (o == null) return null;
        ObjetivoDto dto = new ObjetivoDto();
        dto.setId(o.getId());
        if (o.getType() != null) dto.setType(o.getType().name());
        if (o.getStreakDeadline() != null) dto.setStreakDeadline(o.getStreakDeadline().toString());
        if (o.getCompletionDeadline() != null) dto.setCompletionDeadline(o.getCompletionDeadline().toString());
        if (o.getMeta() != null) dto.setMetaId(o.getMeta().getId());
        if (o.getRegistros() != null) dto.setRegistroIds(o.getRegistros().stream().map(r -> r.getId()).collect(Collectors.toList()));
        dto.setNombre(o.getNombre());
        dto.setUnit(o.getUnit());
        dto.setWeekRep(o.getWeekRep());
        dto.setDayMask(o.getDayMask());
        dto.setTargetValue(o.getTargetValue());
        if (o.getStartDate() != null) dto.setStartDate(o.getStartDate().toString());
        return dto;
    }

    public Objetivo toEntity() {
        Objetivo o = new Objetivo();
        o.setId(this.id);
        if (this.type != null) {
            try {
                o.setType(ObjetivoType.valueOf(this.type));
            } catch (IllegalArgumentException e) {
                o.setType(ObjetivoType.DAILY_QUOTA);
            }
        }
        if (this.streakDeadline != null) o.setStreakDeadline(Timestamp.valueOf(this.streakDeadline));
        if (this.completionDeadline != null) o.setCompletionDeadline(Timestamp.valueOf(this.completionDeadline));
        o.setNombre(this.nombre);
        o.setUnit(this.unit);
        if (this.metaId != null) {
            Meta meta = new Meta();
            meta.setId(this.metaId);
            o.setMeta(meta);
        }
        o.setTargetValue(this.targetValue);
        o.setWeekRep(this.weekRep);
        o.setDayMask(this.dayMask);
        if (this.startDate != null) o.setStartDate(Timestamp.valueOf(this.startDate));
        return o;
    }
}
