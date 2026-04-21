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
	private String deadline;
	private Integer dayMask;
	private Float targetValue;
	private String unit;
	private Integer weekRep;
	private String nombre;

	public static ObjetivoLightDto fromEntity(Objetivo o) {
		if (o == null) return null;
		ObjetivoLightDto dto = new ObjetivoLightDto();
		dto.setId(o.getId());
		if (o.getDeadline() != null) dto.setDeadline(o.getDeadline().toString());
		dto.setDayMask(o.getDayMask());
		dto.setTargetValue(o.getTargetValue());
		dto.setUnit(o.getUnit());
		dto.setWeekRep(o.getWeekRep());
		dto.setNombre(o.getNombre());
		return dto;
	}
}
