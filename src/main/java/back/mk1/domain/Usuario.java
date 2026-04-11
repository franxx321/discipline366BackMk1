package back.mk1.domain;

import jakarta.persistence.*;
import lombok.*;

import java.sql.Time;
import java.sql.Timestamp;
import java.util.List;

@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL)
    private List<Meta> metas;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "usuario_roles",
            joinColumns = @JoinColumn(name = "usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "rol_id"))
    private List<Rol> roles;

    private String username;

    private String pwd;

    private String email;

    private String nombre;

    private Timestamp ultimoRegistro;

    private Integer racha;

    // Add this new relationship table mapping
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "usuario_premios",
            joinColumns = @JoinColumn(name = "usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "premio_id"))
    private List<Premio> premios;

    public void incrementRacha(){
        racha++;
    }


}
