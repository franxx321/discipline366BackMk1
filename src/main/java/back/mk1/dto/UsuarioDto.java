package back.mk1.dto;

import back.mk1.domain.Usuario;
import back.mk1.domain.Meta;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Time;
import java.sql.Timestamp;
import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioDto {
    private Long id;
    private String username;
    private String pwd;
    private String email;
    private String nombre;
    private Timestamp ultimoRegistro;
    private Integer racha;
    private List<Long> roleIds;

    public static UsuarioDto fromEntity(Usuario u) {
        if (u == null) return null;
        UsuarioDto dto = new UsuarioDto();
        dto.setId(u.getId());
        dto.setUsername(u.getUsername());
        // do not expose pwd
        dto.setEmail(u.getEmail());
        dto.setNombre(u.getNombre());
        if (u.getRoles() != null) dto.setRoleIds(u.getRoles().stream().map(r -> r.getId()).collect(Collectors.toList()));
        if (u.getMetas() != null && !u.getMetas().isEmpty()) {
            dto.setRacha(u.getMetas().stream()
                .mapToInt(m -> m.getCurrentStreak() == null ? 0 : m.getCurrentStreak())
                .max().orElse(0));
        } else {
            dto.setRacha(0);
        }
        return dto;
    }

    public Usuario toEntity() {
        Usuario u = new Usuario();
        u.setId(this.id);
        u.setUsername(this.username);
        if (this.pwd != null) u.setPwd(this.pwd);
        // Password is not transported in DTOs for security reasons
        u.setEmail(this.email);
        u.setNombre(this.nombre);
        // roles must be set by the service/controller if needed (by fetching from repository)
        return u;
    }
}
