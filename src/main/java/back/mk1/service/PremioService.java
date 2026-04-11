package back.mk1.service;

import back.mk1.domain.Premio;
import back.mk1.repository.PremioRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PremioService {
    private final PremioRepository premioRepository;

    public PremioService(PremioRepository premioRepository) { this.premioRepository = premioRepository; }

    public List<Premio> all() { return premioRepository.findAll(); }
    public Optional<Premio> get(Long id) { return premioRepository.findById(id); }
    public Premio save(Premio p) { return premioRepository.save(p); }
    public Optional<Premio> update(Long id, Premio p) {
        return premioRepository.findById(id).map(existing -> { p.setId(existing.getId()); return premioRepository.save(p); });
    }
    public void delete(Long id) { premioRepository.deleteById(id); }
    public boolean exists(Long id) { return premioRepository.existsById(id); }

    public List<Premio> findByRachaMinima(Integer racha){
        return premioRepository.findByRachaRequeridaLessThanEqual(racha);
    }

}

