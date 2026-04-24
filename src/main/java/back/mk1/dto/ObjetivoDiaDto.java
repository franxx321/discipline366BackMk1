package back.mk1.dto;

import back.mk1.domain.Objetivo;
import back.mk1.domain.Registro;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ObjetivoDiaDto {
    private Long objetivoId;
    private String nombre;
    private String unit;
    private String streakDeadline;
    private String completionDeadline;
    private Long metaId;
    private RegistroDto registro;

    public static ObjetivoDiaDto fromEntities(Objetivo objetivo, Registro registro) {
        if (objetivo == null) return null;

        ObjetivoDiaDto dto = new ObjetivoDiaDto();
        dto.setObjetivoId(objetivo.getId());
        dto.setNombre(objetivo.getNombre());
        dto.setUnit(objetivo.getUnit());
        if (objetivo.getStreakDeadline() != null) dto.setStreakDeadline(objetivo.getStreakDeadline().toString());
        if (objetivo.getCompletionDeadline() != null) dto.setCompletionDeadline(objetivo.getCompletionDeadline().toString());
        if (objetivo.getMeta() != null) dto.setMetaId(objetivo.getMeta().getId());
        dto.setRegistro(RegistroDto.fromEntity(registro));
        return dto;
    }
}

