package back.mk1.dto;

import back.mk1.domain.Usuario;
import java.sql.Timestamp;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterDto {
    private String username;
    private String password;
    private String email;
    private String nombre;

    /**
     * Map domain Usuario to RegisterDto. Password is omitted for safety.
     */
    public static RegisterDto fromEntity(Usuario u) {
        if (u == null) return null;
        RegisterDto dto = new RegisterDto();
        dto.setUsername(u.getUsername());
        dto.setPassword(null);
        dto.setEmail(u.getEmail());
        dto.setNombre(u.getNombre());
        return dto;
    }

    /**
     * Map this DTO to a domain Usuario. Caller should encode the password before saving.
     */
    public Usuario toEntity() {
        Usuario u = new Usuario();
        u.setUsername(this.username);
        u.setPwd(this.password);
        u.setEmail(this.email);
        u.setNombre(this.nombre);
        u.setRacha(0);
        u.setUltimoRegistro(Timestamp.from(Instant.EPOCH));
        return u;
    }
}

