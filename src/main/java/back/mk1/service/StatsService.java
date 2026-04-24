package back.mk1.service;

import back.mk1.domain.Meta;
import back.mk1.domain.Objetivo;
import back.mk1.domain.Registro;
import back.mk1.repository.MetaRepository;
import back.mk1.repository.ObjetivoRepository;
import back.mk1.repository.RegistroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final ObjetivoRepository objetivoRepository;
    private final RegistroRepository registroRepository;
    private final MetaRepository metaRepository;

    public Map<String, Object> daily(Long usuarioId, LocalDate fecha) {
        List<Objetivo> objetivos = objetivosForUser(usuarioId);
        Map<LocalDate, Set<Long>> scheduledByDay = scheduledObjectiveIdsByDay(objetivos, fecha, fecha);
        Set<Long> scheduledIds = scheduledByDay.getOrDefault(fecha, Set.of());
        List<Registro> registros = registrosForObjetivos(objetivos, fecha, fecha);
        Map<LocalDate, Set<Long>> completedByDay = completedObjectiveIdsByDay(objetivos, registros, fecha, fecha);

        Set<Long> completedIds = completedByDay.getOrDefault(fecha, Set.of());
        int scheduled = scheduledIds.size();
        int completed = completedIds.size();

        Set<Long> impactedMetaIds = new HashSet<>();
        for (Objetivo objetivo : objetivos) {
            if (completedIds.contains(objetivo.getId()) && objetivo.getMeta() != null && objetivo.getMeta().getId() != null) {
                impactedMetaIds.add(objetivo.getMeta().getId());
            }
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("fecha", fecha.toString());
        response.put("objetivosProgramados", scheduled);
        response.put("objetivosCompletados", completed);
        response.put("completionRate", ratio(completed, scheduled));
        response.put("objetivosPendientes", Math.max(scheduled - completed, 0));
        response.put("registrosDelDia", registros.size());
        response.put("metasImpactadas", impactedMetaIds.size());
        return response;
    }

    public Map<String, Object> summary(Long usuarioId, LocalDate from, LocalDate to) {
        List<Objetivo> objetivos = objetivosForUser(usuarioId);
        List<Registro> registros = registrosForObjetivos(objetivos, from, to);

        Map<LocalDate, Set<Long>> scheduledIdsByDay = scheduledObjectiveIdsByDay(objetivos, from, to);
        Map<LocalDate, Set<Long>> completedIdsByDay = completedObjectiveIdsByDay(objetivos, registros, from, to);
        Map<LocalDate, Integer> scheduledByDay = countByDay(scheduledIdsByDay, from, to);
        Map<LocalDate, Integer> completedByDay = countByDay(completedIdsByDay, from, to);

        int scheduled = scheduledByDay.values().stream().mapToInt(Integer::intValue).sum();
        int completed = completedByDay.values().stream().mapToInt(Integer::intValue).sum();

        Set<LocalDate> daysWithCompleted = new HashSet<>();
        for (Map.Entry<LocalDate, Integer> e : completedByDay.entrySet()) {
            if (e.getValue() > 0) daysWithCompleted.add(e.getKey());
        }

        LocalDate bestDay = null;
        double bestRate = -1.0;
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            int dayScheduled = scheduledByDay.getOrDefault(d, 0);
            if (dayScheduled == 0) continue;
            double rate = ratio(completedByDay.getOrDefault(d, 0), dayScheduled);
            if (rate > bestRate) {
                bestRate = rate;
                bestDay = d;
            }
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("from", from.toString());
        response.put("to", to.toString());
        response.put("dias", ChronoUnit.DAYS.between(from, to) + 1);
        response.put("objetivosProgramados", scheduled);
        response.put("objetivosCompletados", completed);
        response.put("completionRate", ratio(completed, scheduled));
        response.put("diasConAlMenosUnObjetivoCompletado", daysWithCompleted.size());
        response.put("bestDayByCompletionRate", bestDay != null ? bestDay.toString() : null);
        return response;
    }

    public Map<String, Object> completionTrend(Long usuarioId, LocalDate from, LocalDate to, String bucket) {
        List<Objetivo> objetivos = objetivosForUser(usuarioId);
        List<Registro> registros = registrosForObjetivos(objetivos, from, to);

        Map<LocalDate, Integer> scheduledByDay = countByDay(scheduledObjectiveIdsByDay(objetivos, from, to), from, to);
        Map<LocalDate, Integer> completedByDay = countByDay(completedObjectiveIdsByDay(objetivos, registros, from, to), from, to);

        List<Map<String, Object>> points = new ArrayList<>();

        if ("week".equalsIgnoreCase(bucket)) {
            Map<LocalDate, Integer> weeklyScheduled = new HashMap<>();
            Map<LocalDate, Integer> weeklyCompleted = new HashMap<>();

            for (Map.Entry<LocalDate, Integer> e : scheduledByDay.entrySet()) {
                LocalDate weekStart = e.getKey().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                weeklyScheduled.put(weekStart, weeklyScheduled.getOrDefault(weekStart, 0) + e.getValue());
            }
            for (Map.Entry<LocalDate, Integer> e : completedByDay.entrySet()) {
                LocalDate weekStart = e.getKey().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                weeklyCompleted.put(weekStart, weeklyCompleted.getOrDefault(weekStart, 0) + e.getValue());
            }

            LocalDate cursor = from.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            LocalDate toWeek = to.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            while (!cursor.isAfter(toWeek)) {
                int scheduled = weeklyScheduled.getOrDefault(cursor, 0);
                int completed = weeklyCompleted.getOrDefault(cursor, 0);
                Map<String, Object> point = new LinkedHashMap<>();
                point.put("label", cursor.toString());
                point.put("scheduled", scheduled);
                point.put("completed", completed);
                point.put("completionRate", ratio(completed, scheduled));
                points.add(point);
                cursor = cursor.plusWeeks(1);
            }
        } else {
            for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
                int scheduled = scheduledByDay.getOrDefault(d, 0);
                int completed = completedByDay.getOrDefault(d, 0);
                Map<String, Object> point = new LinkedHashMap<>();
                point.put("label", d.toString());
                point.put("scheduled", scheduled);
                point.put("completed", completed);
                point.put("completionRate", ratio(completed, scheduled));
                points.add(point);
            }
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("bucket", bucket.toLowerCase());
        response.put("points", points);
        return response;
    }

    public Map<String, Object> metasPerformance(Long usuarioId, LocalDate from, LocalDate to, String sort) {
        List<Meta> metas = metaRepository.findByUsuarioId(usuarioId);
        Map<Long, Meta> metaById = new HashMap<>();
        for (Meta meta : metas) {
            metaById.put(meta.getId(), meta);
        }

        List<Objetivo> objetivos = objetivosForUser(usuarioId);
        List<Registro> registros = registrosForObjetivos(objetivos, from, to);
        Map<LocalDate, Set<Long>> scheduledIdsByDay = scheduledObjectiveIdsByDay(objetivos, from, to);
        Map<LocalDate, Set<Long>> completedIdsByDay = completedObjectiveIdsByDay(objetivos, registros, from, to);

        Map<Long, Objetivo> objetivoById = new HashMap<>();
        for (Objetivo objetivo : objetivos) {
            if (objetivo.getId() != null) objetivoById.put(objetivo.getId(), objetivo);
        }

        Map<Long, Integer> scheduledByMeta = new HashMap<>();
        Map<Long, Integer> completedByMeta = new HashMap<>();

        for (Set<Long> objectiveIds : scheduledIdsByDay.values()) {
            for (Long objetivoId : objectiveIds) {
                Objetivo objetivo = objetivoById.get(objetivoId);
                if (objetivo == null || objetivo.getMeta() == null || objetivo.getMeta().getId() == null) continue;
                Long metaId = objetivo.getMeta().getId();
                scheduledByMeta.put(metaId, scheduledByMeta.getOrDefault(metaId, 0) + 1);
            }
        }

        for (Set<Long> objectiveIds : completedIdsByDay.values()) {
            for (Long objetivoId : objectiveIds) {
                Objetivo objetivo = objetivoById.get(objetivoId);
                if (objetivo == null || objetivo.getMeta() == null || objetivo.getMeta().getId() == null) continue;
                Long metaId = objetivo.getMeta().getId();
                completedByMeta.put(metaId, completedByMeta.getOrDefault(metaId, 0) + 1);
            }
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map.Entry<Long, Integer> e : scheduledByMeta.entrySet()) {
            Long metaId = e.getKey();
            int scheduled = e.getValue();
            int completed = completedByMeta.getOrDefault(metaId, 0);
            Meta meta = metaById.get(metaId);

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("metaId", metaId);
            row.put("nombre", meta != null ? meta.getNombre() : null);
            row.put("scheduled", scheduled);
            row.put("completed", completed);
            row.put("completionRate", ratio(completed, scheduled));
            row.put("currentStreak", meta != null && meta.getCurrentStreak() >= 0 ? meta.getCurrentStreak() : 0);
            rows.add(row);
        }

        rows.sort(metaComparator(sort));

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("metas", rows);
        return response;
    }

    public Map<String, Object> objetivosPerformance(Long usuarioId, LocalDate from, LocalDate to, String sort, int limit) {
        List<Objetivo> objetivos = objetivosForUser(usuarioId);
        List<Registro> registros = registrosForObjetivos(objetivos, from, to);
        Map<LocalDate, Set<Long>> scheduledIdsByDay = scheduledObjectiveIdsByDay(objetivos, from, to);
        Map<LocalDate, Set<Long>> completedIdsByDay = completedObjectiveIdsByDay(objetivos, registros, from, to);

        Map<Long, Integer> scheduledByObjective = new HashMap<>();
        for (Set<Long> objectiveIds : scheduledIdsByDay.values()) {
            for (Long objectiveId : objectiveIds) {
                scheduledByObjective.put(objectiveId, scheduledByObjective.getOrDefault(objectiveId, 0) + 1);
            }
        }

        Map<Long, Integer> completedByObjective = new HashMap<>();
        for (Set<Long> objectiveIds : completedIdsByDay.values()) {
            for (Long objectiveId : objectiveIds) {
                completedByObjective.put(objectiveId, completedByObjective.getOrDefault(objectiveId, 0) + 1);
            }
        }

        Map<Long, Set<LocalDate>> registerDaysByObjective = new HashMap<>();
        for (Registro registro : registros) {
            if (registro.getObjetivo() == null || registro.getObjetivo().getId() == null || registro.getFechaRegistro() == null) continue;
            Long objetivoId = registro.getObjetivo().getId();
            LocalDate registerDay = registro.getFechaRegistro().toLocalDateTime().toLocalDate();
            registerDaysByObjective.computeIfAbsent(objetivoId, k -> new HashSet<>()).add(registerDay);
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Objetivo objetivo : objetivos) {
            Long objetivoId = objetivo.getId();
            int scheduled = scheduledByObjective.getOrDefault(objetivoId, 0);
            if (scheduled == 0) continue;
            int completed = completedByObjective.getOrDefault(objetivoId, 0);
            int daysWithRegister = registerDaysByObjective.getOrDefault(objetivoId, Set.of()).size();

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("objetivoId", objetivoId);
            row.put("nombre", objetivo.getNombre());
            row.put("metaId", objetivo.getMeta() != null ? objetivo.getMeta().getId() : null);
            row.put("metaNombre", objetivo.getMeta() != null ? objetivo.getMeta().getNombre() : null);
            row.put("scheduled", scheduled);
            row.put("completed", completed);
            row.put("completionRate", ratio(completed, scheduled));
            row.put("daysWithAnyRegister", daysWithRegister);
            rows.add(row);
        }

        rows.sort(objetivoComparator(sort));
        if (rows.size() > limit) {
            rows = rows.subList(0, limit);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("objetivos", rows);
        return response;
    }

    public Map<String, Object> streak(Long usuarioId) {
        List<Meta> metas = metaRepository.findByUsuarioId(usuarioId);

        int current = 0;
        LocalDate last = null;
        for (Meta meta : metas) {
            if (meta.getCurrentStreak() > current) current = meta.getCurrentStreak();
            if (meta.getLastStreakDay() != null) {
                LocalDate d = meta.getLastStreakDay().toLocalDateTime().toLocalDate();
                if (last == null || d.isAfter(last)) last = d;
            }
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("currentStreak", current);
        response.put("bestStreak", current);
        response.put("lastStreakDay", last != null ? last.toString() : null);
        return response;
    }

    public Map<String, Object> calendar(Long usuarioId, YearMonth month) {
        LocalDate from = month.atDay(1);
        LocalDate to = month.atEndOfMonth();

        List<Objetivo> objetivos = objetivosForUser(usuarioId);
        List<Registro> registros = registrosForObjetivos(objetivos, from, to);
        Map<LocalDate, Integer> scheduledByDay = countByDay(scheduledObjectiveIdsByDay(objetivos, from, to), from, to);
        Map<LocalDate, Integer> completedByDay = countByDay(completedObjectiveIdsByDay(objetivos, registros, from, to), from, to);

        Map<LocalDate, Integer> activityByDay = new HashMap<>();
        for (Registro registro : registros) {
            if (registro.getFechaRegistro() == null) continue;
            LocalDate d = registro.getFechaRegistro().toLocalDateTime().toLocalDate();
            activityByDay.put(d, activityByDay.getOrDefault(d, 0) + 1);
        }

        List<Map<String, Object>> days = new ArrayList<>();
        for (int i = 1; i <= month.lengthOfMonth(); i++) {
            LocalDate day = month.atDay(i);
            int scheduled = scheduledByDay.getOrDefault(day, 0);
            int completed = completedByDay.getOrDefault(day, 0);
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("date", day.toString());
            entry.put("scheduled", scheduled);
            entry.put("completed", completed);
            entry.put("completionRate", ratio(completed, scheduled));
            entry.put("hasActivity", activityByDay.getOrDefault(day, 0) > 0);
            days.add(entry);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("month", month.toString());
        response.put("days", days);
        return response;
    }

    private List<Objetivo> objetivosForUser(Long usuarioId) {
        return objetivoRepository.findByMetaUsuarioId(usuarioId);
    }

    private List<Registro> registrosForObjetivos(List<Objetivo> objetivos, LocalDate from, LocalDate to) {
        List<Long> objetivoIds = objetivos.stream().map(Objetivo::getId).filter(Objects::nonNull).toList();
        if (objetivoIds.isEmpty()) return List.of();

        Timestamp fromTs = Timestamp.valueOf(LocalDateTime.of(from, java.time.LocalTime.MIDNIGHT));
        Timestamp toExclusiveTs = Timestamp.valueOf(LocalDateTime.of(to.plusDays(1), java.time.LocalTime.MIDNIGHT));
        return registroRepository
                .findByObjetivoIdInAndFechaRegistroGreaterThanEqualAndFechaRegistroLessThanOrderByFechaRegistroDesc(objetivoIds, fromTs, toExclusiveTs);
    }

    private Map<LocalDate, Set<Long>> scheduledObjectiveIdsByDay(List<Objetivo> objetivos, LocalDate from, LocalDate to) {
        Map<LocalDate, Set<Long>> scheduled = new HashMap<>();
        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
            Set<Long> ids = new HashSet<>();
            for (Objetivo objetivo : objetivos) {
                if (objetivo == null || objetivo.getId() == null) continue;
                if (isDueOnDate(objetivo, day)) {
                    ids.add(objetivo.getId());
                }
            }
            scheduled.put(day, ids);
        }
        return scheduled;
    }

    private Map<LocalDate, Set<Long>> completedObjectiveIdsByDay(List<Objetivo> objetivos, List<Registro> registros, LocalDate from, LocalDate to) {
        Map<LocalDate, Set<Long>> scheduledByDay = scheduledObjectiveIdsByDay(objetivos, from, to);

        Map<Long, Objetivo> objetivoById = new HashMap<>();
        for (Objetivo objetivo : objetivos) {
            if (objetivo != null && objetivo.getId() != null) {
                objetivoById.put(objetivo.getId(), objetivo);
            }
        }

        Map<LocalDate, Set<Long>> completedByDay = new HashMap<>();
        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
            completedByDay.put(day, new HashSet<>());
        }

        for (Registro registro : registros) {
            if (registro.getObjetivo() == null || registro.getObjetivo().getId() == null || registro.getFechaRegistro() == null) continue;
            Long objetivoId = registro.getObjetivo().getId();
            Objetivo objetivo = objetivoById.get(objetivoId);
            if (objetivo == null) continue;

            LocalDate regDay = registro.getFechaRegistro().toLocalDateTime().toLocalDate();
            if (regDay.isBefore(from) || regDay.isAfter(to)) continue;
            if (!scheduledByDay.getOrDefault(regDay, Set.of()).contains(objetivoId)) continue;

            if (isCompleted(registro, objetivo)) {
                completedByDay.computeIfAbsent(regDay, d -> new HashSet<>()).add(objetivoId);
            }
        }

        return completedByDay;
    }

    private Map<LocalDate, Integer> countByDay(Map<LocalDate, Set<Long>> idsByDay, LocalDate from, LocalDate to) {
        Map<LocalDate, Integer> response = new HashMap<>();
        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
            response.put(day, idsByDay.getOrDefault(day, Set.of()).size());
        }
        return response;
    }

    private boolean isDueOnDate(Objetivo objetivo, LocalDate fecha) {
        if (objetivo == null) return false;

        LocalDate startDate;
        if (objetivo.getStartDate() != null) {
            startDate = objetivo.getStartDate().toLocalDateTime().toLocalDate();
        } else if (objetivo.getStreakDeadline() != null) {
            startDate = objetivo.getStreakDeadline().toLocalDateTime().toLocalDate();
        } else {
            startDate = fecha;
        }

        if (fecha.isBefore(startDate)) return false;

        int dayMask = objetivo.getDayMask() != null && objetivo.getDayMask() > 0 ? objetivo.getDayMask() : 127;
        int weekRep = objetivo.getWeekRep() != null && objetivo.getWeekRep() > 0 ? objetivo.getWeekRep() : 1;

        LocalDate startMonday = startDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate fechaMonday = fecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        long weeksDiff = ChronoUnit.WEEKS.between(startMonday, fechaMonday);
        if ((weeksDiff % weekRep) != 0) return false;

        int dayIndex = fecha.getDayOfWeek().getValue() - 1;
        int dayBit = 1 << dayIndex;
        return (dayMask & dayBit) != 0;
    }

    private boolean isCompleted(Registro registro, Objetivo objetivo) {
        return registro.getQuantity() != null
                && objetivo.getTargetValue() != null
                && registro.getQuantity() >= objetivo.getTargetValue();
    }

    private Comparator<Map<String, Object>> metaComparator(String sort) {
        if ("completed".equalsIgnoreCase(sort)) {
            return Comparator.comparingInt((Map<String, Object> m) -> (Integer) m.get("completed")).reversed()
                    .thenComparing(m -> (Long) m.get("metaId"));
        }
        if ("scheduled".equalsIgnoreCase(sort)) {
            return Comparator.comparingInt((Map<String, Object> m) -> (Integer) m.get("scheduled")).reversed()
                    .thenComparing(m -> (Long) m.get("metaId"));
        }
        return Comparator.comparingDouble((Map<String, Object> m) -> (Double) m.get("completionRate")).reversed()
                .thenComparing(m -> (Long) m.get("metaId"));
    }

    private Comparator<Map<String, Object>> objetivoComparator(String sort) {
        if ("completed".equalsIgnoreCase(sort)) {
            return Comparator.comparingInt((Map<String, Object> m) -> (Integer) m.get("completed")).reversed()
                    .thenComparing(m -> (Long) m.get("objetivoId"));
        }
        if ("scheduled".equalsIgnoreCase(sort)) {
            return Comparator.comparingInt((Map<String, Object> m) -> (Integer) m.get("scheduled")).reversed()
                    .thenComparing(m -> (Long) m.get("objetivoId"));
        }
        return Comparator.comparingDouble((Map<String, Object> m) -> (Double) m.get("completionRate")).reversed()
                .thenComparing(m -> (Long) m.get("objetivoId"));
    }

    private double ratio(int numerator, int denominator) {
        if (denominator <= 0) return 0.0;
        return (double) numerator / (double) denominator;
    }
}

