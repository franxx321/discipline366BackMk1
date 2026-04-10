package back.mk1.service;

import back.mk1.domain.Rol;
import back.mk1.repository.RolRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RolService {
    private final RolRepository rolRepository;

    public RolService(RolRepository rolRepository) { this.rolRepository = rolRepository; }

    public List<Rol> all() { return rolRepository.findAll(); }
    public Optional<Rol> get(Long id) { return rolRepository.findById(id); }
    public Rol save(Rol r) { return rolRepository.save(r); }
    public Optional<Rol> update(Long id, Rol r) {
        return rolRepository.findById(id).map(existing -> { r.setId(existing.getId()); return rolRepository.save(r); });
    }
    public void delete(Long id) { rolRepository.deleteById(id); }
    public boolean exists(Long id) { return rolRepository.existsById(id); }
}

