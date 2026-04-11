package back.mk1.domain;

import back.mk1.domain.objetivos.Objetivo;
import jakarta.persistence.*;
import lombok.*;

import java.sql.Time;
import java.sql.Timestamp;

@Entity
@Table(name = "registros")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Registro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Timestamp fechaRegistro;

    private Float weight;

    private Float distance;

    private Long time;

    private Integer reps;

    private Integer series;

    @ManyToOne
    @JoinColumn(name = "objetivo_id")
    private Objetivo objetivo;


}


