package back.mk1.dto;

import back.mk1.domain.objetivos.Objetivo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ObjetivoLightDto {
	private Long id;
	private String nombre;
	private String deadline;
	private String type;

	public static ObjetivoLightDto fromEntity(Objetivo o) {
		if (o == null) return null;
		ObjetivoLightDto dto = new ObjetivoLightDto();
		dto.setId(o.getId());
		dto.setNombre(o.getNombre());
		dto.setType(o.getType());
		if (o.getDeadline() != null) dto.setDeadline(o.getDeadline().toString());
		return dto;
	}
}


