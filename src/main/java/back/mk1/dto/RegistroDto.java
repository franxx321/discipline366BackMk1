package back.mk1.dto;

import back.mk1.domain.Registro;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Time;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegistroDto {
    private Long id;
    private Time fechaRegistro;
    private float weight;
    private float distance;
    private Long time;
    private Integer reps;
    private Integer series;
    private Long objetivoId;

    public static RegistroDto fromEntity(Registro r) {
        if (r == null) return null;
        RegistroDto dto = new RegistroDto();
        dto.setId(r.getId());
        dto.setFechaRegistro(r.getFechaRegistro());
        dto.setWeight(r.getWeight());
        dto.setDistance(r.getDistance());
        dto.setTime(r.getTime());
        dto.setReps(r.getReps());
        dto.setSeries(r.getSeries());
        // Registro has no direct usuario/objetivo foreign key in the domain model; leave objetivoId null unless set elsewhere
        return dto;
    }

    public Registro toEntity() {
        Registro r = new Registro();
        r.setId(this.id);
        r.setFechaRegistro(this.fechaRegistro);
        r.setWeight(this.weight);
        r.setDistance(this.distance);
        r.setTime(this.time);
        r.setReps(this.reps);
        r.setSeries(this.series);
        return r;
    }
}

