package back.mk1.dto;

import back.mk1.domain.Registro;
import back.mk1.domain.objetivos.Objetivo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Time;
import java.sql.Timestamp;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegistroDto {
    private Long id;
    private String fechaRegistro;
    private Float weight;
    private Float distance;
    private Long time;
    private Integer reps;
    private Integer series;
    private Long objetivoId;

    public static RegistroDto fromEntity(Registro r) {
        if (r == null) return null;
        RegistroDto dto = new RegistroDto();
        dto.setId(r.getId());
        if (r.getFechaRegistro() != null) dto.setFechaRegistro(r.getFechaRegistro().toString());
        dto.setWeight(r.getWeight());
        dto.setDistance(r.getDistance());
        dto.setTime(r.getTime());
        dto.setReps(r.getReps());
        dto.setSeries(r.getSeries());
        if (r.getObjetivo() != null) dto.setObjetivoId(r.getObjetivo().getId());
        return dto;
    }

    public Registro toEntity() {
        Registro r = new Registro();
        r.setId(this.id);
        if (this.fechaRegistro != null) r.setFechaRegistro(Timestamp.valueOf(this.fechaRegistro));
        r.setWeight(this.weight);
        r.setDistance(this.distance);
        r.setTime(this.time);
        r.setReps(this.reps);
        r.setSeries(this.series);
        if (this.objetivoId != null) {
            Objetivo o = new Objetivo();
            o.setId(this.objetivoId);
            r.setObjetivo(o);
        }
        return r;
    }
}

