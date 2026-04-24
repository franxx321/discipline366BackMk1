package back.mk1.service;

import back.mk1.domain.Meta;
import back.mk1.domain.Usuario;
import back.mk1.domain.Objetivo;
import back.mk1.repository.MetaRepository;

import back.mk1.repository.ObjetivoRepository;
import back.mk1.security.CurrentUserService;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
public class MetaService {
    private final MetaRepository metaRepository;

    private final CurrentUserService userService;

    private final ObjetivoRepository objetivoRepository;

    public MetaService(MetaRepository metaRepository, CurrentUserService currentUserService, ObjetivoRepository objetivoRepository) { 
        this.metaRepository = metaRepository;
        this.userService = currentUserService; 
        this.objetivoRepository = objetivoRepository;
    }

    public List<Meta> all() { return metaRepository.findAll(); }
    public Optional<Meta> get(Long id) { return metaRepository.findById(id); }
    public List<Meta> findByUsuarioId(Long usuarioId) { return metaRepository.findByUsuarioId(usuarioId); }
    
    public List<Meta> findByCurrentUser() {
        Long uid = userService.getCurrentUserId().orElse(null);
        if (uid == null) return java.util.Collections.emptyList();
        
        List<Meta> metas = findByUsuarioId(uid);
        
        LocalDate today = LocalDate.now();
        Timestamp startOfToday = Timestamp.valueOf(LocalDateTime.of(today, LocalTime.MIDNIGHT));
        
        for (Meta meta : metas) {
            List<Objetivo> overdueObjectives = objetivoRepository.findByMetaIdAndStreakDeadlineLessThanEqual(meta.getId(), startOfToday);
            boolean genuineOverdue = false;
            for (Objetivo overdue : overdueObjectives) {
                if (overdue.getStreakDeadline() != null && overdue.getStreakDeadline().before(startOfToday)) {
                    genuineOverdue = true;
                    break;
                }
            }
            if (genuineOverdue) {
                meta.setCurrentStreak(0); // Transient modification
            }
        }
        
        return metas;
    }
    
    public Meta save(Meta m) {
        Long uid = userService.getCurrentUserId().orElse(null);
        Usuario usuario = new Usuario();
        usuario.setId(uid);
        m.setUsuario(usuario);
        m.setCurrentStreak(0);  
        return metaRepository.save(m); 
    }
    
    public Optional<Meta> update(Long id, Meta m) {
        return metaRepository.findById(id).map(existing -> { 
            m.setId(existing.getId()); 
            return metaRepository.save(m); 
        });
    }
    
    public void delete(Long id) { metaRepository.deleteById(id); }
    public boolean exists(Long id) { return metaRepository.existsById(id); }
}
