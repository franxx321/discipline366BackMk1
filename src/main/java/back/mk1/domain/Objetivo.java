package back.mk1.domain;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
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

    private Timestamp deadline;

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


}


