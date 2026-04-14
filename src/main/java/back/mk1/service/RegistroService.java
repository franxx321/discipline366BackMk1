package back.mk1.service;

import back.mk1.domain.Objetivo;
import back.mk1.domain.Registro;
import back.mk1.repository.RegistroRepository;
import back.mk1.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor

public class RegistroService {
    private final RegistroRepository registroRepository;

    private final StreakService streakService;

    private final CurrentUserService currentUserService;

    private final UsuarioService usuarioService;

    private final PremioService premioService;

    private final ObjetivoService objetivoService;



    public List<Registro> all() { return registroRepository.findAll(); }
    public Optional<Registro> get(Long id) { return registroRepository.findById(id); }
    public Registro save(Registro r) {
        Registro saved = registroRepository.save(r);
        streakService.processRegistroUpdate(saved);
        return saved;
    }
    public Optional<Registro> update(Long id, Registro r) {
        return registroRepository.findById(id).map(existing -> { 
            r.setId(existing.getId()); 
            Registro saved = registroRepository.save(r);
            streakService.processRegistroUpdate(saved);
            return saved;
        });
    }




    public void delete(Long id) { registroRepository.deleteById(id); }
    public boolean exists(Long id) { return registroRepository.existsById(id); }

    public java.util.List<Registro> findByObjetivoId(Long objetivoId) { return registroRepository.findByObjetivoId(objetivoId); }
}
