package back.mk1.service;

import back.mk1.domain.Objetivo;
import back.mk1.domain.Registro;
import back.mk1.dto.ObjetivoDiaDto;
import back.mk1.repository.ObjetivoRepository;
import back.mk1.repository.RegistroRepository;
import org.springframework.stereotype.Service;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ObjetivoService {
    private final ObjetivoRepository objetivoRepository;
    private final RegistroRepository registroRepository;

    public ObjetivoService(ObjetivoRepository objetivoRepository, RegistroRepository registroRepository) {
        this.objetivoRepository = objetivoRepository;
        this.registroRepository = registroRepository;
    }

    public List<Objetivo> all() { return objetivoRepository.findAll(); }
    public Optional<Objetivo> get(Long id) { return objetivoRepository.findById(id); }
    public List<Objetivo> findByMetaId(Long metaId) { return objetivoRepository.findByMetaId(metaId); }
    public Objetivo save(Objetivo o) {
        o.setStartDate(Timestamp.valueOf(LocalDate.now().atStartOfDay()));
        return objetivoRepository.save(o); }
    public Optional<Objetivo> update(Long id, Objetivo o) {
        return objetivoRepository.findById(id).map(existing -> { o.setId(existing.getId()); return objetivoRepository.save(o); });
    }
    public void delete(Long id) { objetivoRepository.deleteById(id); }
    public boolean exists(Long id) { return objetivoRepository.existsById(id); }

    public List<ObjetivoDiaDto> findByUsuarioIdAndFecha(Long usuarioId, LocalDate fecha) {
        Timestamp dayStart = Timestamp.valueOf(LocalDateTime.of(fecha, java.time.LocalTime.MIDNIGHT));
        Timestamp nextDayStart = Timestamp.valueOf(LocalDateTime.of(fecha.plusDays(1), java.time.LocalTime.MIDNIGHT));

        List<Objetivo> objetivos = objetivoRepository
                .findByMetaUsuarioIdAndDeadlineGreaterThanEqualAndDeadlineLessThanOrderByDeadlineAsc(usuarioId, dayStart, nextDayStart);
        if (objetivos.isEmpty()) return List.of();

        List<Long> objetivoIds = objetivos.stream().map(Objetivo::getId).filter(java.util.Objects::nonNull).collect(Collectors.toList());
        if (objetivoIds.isEmpty()) {
            return objetivos.stream().map(o -> ObjetivoDiaDto.fromEntities(o, null)).toList();
        }

        List<Registro> registros = registroRepository
                .findByObjetivoIdInAndFechaRegistroGreaterThanEqualAndFechaRegistroLessThanOrderByFechaRegistroDesc(objetivoIds, dayStart, nextDayStart);

        Map<Long, Registro> registroPorObjetivo = new HashMap<>();
        for (Registro registro : registros) {
            if (registro.getObjetivo() == null || registro.getObjetivo().getId() == null) continue;
            registroPorObjetivo.putIfAbsent(registro.getObjetivo().getId(), registro);
        }

        return objetivos.stream()
                .map(o -> ObjetivoDiaDto.fromEntities(o, registroPorObjetivo.get(o.getId())))
                .toList();
    }

    private void checkStreak(){

    }


}
