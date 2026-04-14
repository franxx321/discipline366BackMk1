package back.mk1.domain;

import jakarta.persistence.*;
import lombok.*;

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

    private Float quantity;

    @ManyToOne
    @JoinColumn(name = "objetivo_id")
    private Objetivo objetivo;


}


