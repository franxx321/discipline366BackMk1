package back.mk1.service;

import back.mk1.domain.Registro;
import back.mk1.domain.Usuario;
import back.mk1.repository.RegistroRepository;
import back.mk1.security.CurrentUserService;
import back.mk1.security.UserDetailsServiceImpl;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Time;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class RegistroService {
    private final RegistroRepository registroRepository;


    private final CurrentUserService currentUserService;

    private final UsuarioService usuarioService;

    public RegistroService(RegistroRepository registroRepository, CurrentUserService currentUserService, UsuarioService usuarioService ) {
        this.registroRepository = registroRepository;
        this.currentUserService = currentUserService;
        this.usuarioService = usuarioService;

    }

    public List<Registro> all() { return registroRepository.findAll(); }
    public Optional<Registro> get(Long id) { return registroRepository.findById(id); }
    public Registro save(Registro r) {
        Usuario usuario = currentUserService.getCurrentUser().orElse(null);
        if (usuario != null && usuario.getUltimoRegistro().before(Time.from(Instant.now().minus(1, ChronoUnit.DAYS))) ){
            usuario.setRacha(0);
            usuarioService.save(usuario);
        }

        return registroRepository.save(r);
    }
    public Optional<Registro> update(Long id, Registro r) {
        return registroRepository.findById(id).map(existing -> { r.setId(existing.getId()); return registroRepository.save(r); });
    }
    public void delete(Long id) { registroRepository.deleteById(id); }
    public boolean exists(Long id) { return registroRepository.existsById(id); }
}

