package back.mk1.domain;

import back.mk1.domain.objetivos.Objetivo;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "metas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Meta {

    private String nombre;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "meta_id")
    private List<Objetivo> objetivos;

}
