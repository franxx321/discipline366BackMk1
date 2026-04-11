package back.mk1.service;

import back.mk1.domain.Usuario;
import back.mk1.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.sql.Time;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import back.mk1.domain.Premio;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }



    public List<Usuario> all() { return usuarioRepository.findAll(); }

    public List<Usuario> findAllSortedByRacha() {
        return usuarioRepository.findAll(Sort.by(Sort.Direction.DESC, "racha"));
    }

    public Page<Usuario> findAllPagedSortedByRacha(Pageable pageable) {
        // ensure sorting by racha desc is applied
        Pageable p = pageable.getSort().isEmpty() ? org.springframework.data.domain.PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.DESC, "racha")) : pageable;
        return usuarioRepository.findAll(p);
    }

    public Optional<Usuario> get(Long id) {
        Usuario usuario = usuarioRepository.findById(id).orElse(null);
        ZoneId zone = ZoneId.systemDefault();

        Instant startDayBeforeYesterday = LocalDate.now(zone).minusDays(2).atStartOfDay(zone).toInstant();

        //TECHDEBT A futuro hay que crear un sistema aparte que escanee la base de datos cada una cierta cantidad de tiempo
        //  y corrija las rachas de los usuarios
        if (usuario != null && usuario.getUltimoRegistro().before(Timestamp.from(startDayBeforeYesterday))) {
            usuario.setRacha(0);
        }
        return Optional.of(usuario); }

    public Usuario save(Usuario u) {
        u.setUltimoRegistro(Timestamp.from(Instant.EPOCH));
        return usuarioRepository.save(u); }

    public Optional<Usuario> update(Long id, Usuario u) {
        return usuarioRepository.findById(id).map(existing -> {
            u.setId(existing.getId());
            return usuarioRepository.save(u);
        });
    }

    public void delete(Long id) { usuarioRepository.deleteById(id); }

    public boolean exists(Long id) { return usuarioRepository.existsById(id); }

    public Usuario update(Usuario u) {
        return usuarioRepository.save(u);
    }

    public Optional<Usuario> findByUsername(String username) { return usuarioRepository.findByUsername(username); }

    public List<Premio> premiosForUsuario(Long id) {
        return usuarioRepository.findByIdWithPremios(id).map(u -> u.getPremios()).orElse(List.of());
    }
}

