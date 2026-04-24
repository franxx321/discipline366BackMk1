package back.mk1.dto;

import back.mk1.domain.Objetivo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ObjetivoLightDto {
	private Long id;
	private String streakDeadline;
	private String completionDeadline;
	private Integer dayMask;
	private Float targetValue;
	private String unit;
	private Integer weekRep;
	private String nombre;
	private String type;

	public static ObjetivoLightDto fromEntity(Objetivo o) {
		if (o == null) return null;
		ObjetivoLightDto dto = new ObjetivoLightDto();
		dto.setId(o.getId());
		if (o.getStreakDeadline() != null) dto.setStreakDeadline(o.getStreakDeadline().toString());
		if (o.getCompletionDeadline() != null) dto.setCompletionDeadline(o.getCompletionDeadline().toString());
		dto.setDayMask(o.getDayMask());
		dto.setTargetValue(o.getTargetValue());
		dto.setUnit(o.getUnit());
		dto.setWeekRep(o.getWeekRep());
		dto.setNombre(o.getNombre());
		if (o.getType() != null) dto.setType(o.getType().name());
		return dto;
	}
}
