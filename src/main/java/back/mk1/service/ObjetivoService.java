package back.mk1.service;

import back.mk1.domain.Objetivo;
import back.mk1.repository.ObjetivoRepository;
import org.springframework.stereotype.Service;
import java.sql.Timestamp;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;

@Service
public class ObjetivoService {
    private final ObjetivoRepository objetivoRepository;

    public ObjetivoService(ObjetivoRepository objetivoRepository) { this.objetivoRepository = objetivoRepository; }

    public List<Objetivo> all() { return objetivoRepository.findAll(); }
    public Optional<Objetivo> get(Long id) { return objetivoRepository.findById(id); }
    public List<Objetivo> findByMetaId(Long metaId) { return objetivoRepository.findByMetaId(metaId); }
    public Objetivo save(Objetivo o) { return objetivoRepository.save(o); }
    public Optional<Objetivo> update(Long id, Objetivo o) {
        return objetivoRepository.findById(id).map(existing -> { o.setId(existing.getId()); return objetivoRepository.save(o); });
    }
    public void delete(Long id) { objetivoRepository.deleteById(id); }
    public boolean exists(Long id) { return objetivoRepository.existsById(id); }

    private void checkStreak(){

    }


}

