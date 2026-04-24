package back.mk1.domain;

import jakarta.persistence.*;
import lombok.*;

import java.sql.Timestamp;
import java.util.List;

@Entity
@Table(name = "objetivos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Objetivo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Timestamp streakDeadline;

    private Timestamp completionDeadline;

    @ManyToOne
    @JoinColumn(name = "meta_id")
    private Meta meta;

    @OneToMany()
    @JoinColumn(name = "objetivo_id")
    private List<Registro> registros;

    private Integer dayMask;

    private Float targetValue;

    private String nombre;

    private String unit;

    private Integer weekRep;

    private Timestamp startDate;

    @Enumerated(EnumType.STRING)
    private ObjetivoType type = ObjetivoType.DAILY_QUOTA;

}
