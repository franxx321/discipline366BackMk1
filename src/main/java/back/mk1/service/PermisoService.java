package back.mk1.service;

import back.mk1.domain.Permiso;
import back.mk1.repository.PermisoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PermisoService {
    private final PermisoRepository permisoRepository;

    public PermisoService(PermisoRepository permisoRepository) { this.permisoRepository = permisoRepository; }

    public List<Permiso> all() { return permisoRepository.findAll(); }
    public Optional<Permiso> get(Long id) { return permisoRepository.findById(id); }
    public Permiso save(Permiso p) { return permisoRepository.save(p); }
    public Optional<Permiso> update(Long id, Permiso p) {
        return permisoRepository.findById(id).map(existing -> { p.setId(existing.getId()); return permisoRepository.save(p); });
    }
    public void delete(Long id) { permisoRepository.deleteById(id); }
    public boolean exists(Long id) { return permisoRepository.existsById(id); }
}

