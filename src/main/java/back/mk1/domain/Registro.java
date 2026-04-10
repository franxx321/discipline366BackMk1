package back.mk1.domain;

import jakarta.persistence.*;
import lombok.*;

import java.sql.Time;

@Entity
@Table(name = "registros")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Registro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Time fechaRegistro;

    private Float weight;

    private Float distance;

    private Long time;

    private Integer reps;

    private Integer series;

}


