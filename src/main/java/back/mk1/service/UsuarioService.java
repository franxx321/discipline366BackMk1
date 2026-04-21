package back.mk1.service;

import back.mk1.domain.Usuario;
import back.mk1.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import back.mk1.domain.Premio;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public List<Usuario> all() { return usuarioRepository.findAll(); }

    public List<Usuario> findAllSortedByRacha() {
        return usuarioRepository.findAllSortedByMaxStreak();
    }

    public Page<Usuario> findAllPagedSortedByRacha(Pageable pageable) {
        return usuarioRepository.findAllSortedByMaxStreak(pageable);
    }

    public Optional<Usuario> get(Long id) {
        return usuarioRepository.findById(id);
    }

    public Usuario save(Usuario u) {
        return usuarioRepository.save(u);
    }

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
        return usuarioRepository.findByIdWithPremios(id).map(Usuario::getPremios).orElse(List.of());
    }
}
