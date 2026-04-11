package back.mk1.domain.objetivos;

import back.mk1.domain.Meta;
import back.mk1.domain.Registro;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import lombok.*;

import java.sql.Time;
import java.sql.Timestamp;
import java.util.List;

@Entity
@Table(name = "objetivos")

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type", visible = true)
public class Objetivo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Timestamp deadline;

    @ManyToOne
    @JoinColumn(name = "meta_id")
    private Meta meta;

    @OneToMany()
    @JoinColumn(name = "objetivo_id")
    private List<Registro> registros;

    private String type;

    private String nombre;

    private String categoria;

    @Column(nullable = true)
    private Boolean maxWeight;

    @Column(nullable = true)
    private Float targetWeight;

    @Column(nullable = true)
    private Float targetDistance;

    @Column(nullable = true)
    private Boolean maxDistance;

    @Column(nullable = true)
    private Long targetTime;

    @Column(nullable = true)
    private Boolean maxTime;

    @Column(nullable = true)
    private Integer targetReps;

    @Column(nullable = true)
    private Integer targetSeries;


}


