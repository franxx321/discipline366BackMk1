package back.mk1.service;

import back.mk1.domain.Meta;
import back.mk1.domain.Objetivo;
import back.mk1.domain.Registro;
import back.mk1.repository.MetaRepository;
import back.mk1.repository.ObjetivoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StreakService {

    private final ObjetivoRepository objetivoRepository;
    private final MetaRepository metaRepository;

    @Transactional
    public void processRegistroUpdate(Registro registro) {
        if (registro == null || registro.getObjetivo() == null || registro.getObjetivo().getMeta() == null) {
            return;
        }

        Objetivo objetivo = registro.getObjetivo();
        Meta meta = objetivo.getMeta();
        boolean metaModified = false;
        
        LocalDate today = registro.getFechaRegistro() != null 
                ? registro.getFechaRegistro().toLocalDateTime().toLocalDate() 
                : LocalDate.now();

        // StartOfDay(D) - used for checking overdue
        Timestamp startOfToday = Timestamp.valueOf(LocalDateTime.of(today, LocalTime.MIDNIGHT));
        // StartOfDay(D + 1) - used for checking if completed today
        Timestamp startOfTomorrow = Timestamp.valueOf(LocalDateTime.of(today.plusDays(1), LocalTime.MIDNIGHT));

        // Step 1: Check & Reset Broken Streaks (The "Catch Up" Phase)
        List<Objetivo> overdueObjectives = objetivoRepository.findByMetaIdAndDeadlineLessThanEqual(meta.getId(), startOfToday);
        if (!overdueObjectives.isEmpty()) {
            boolean genuineOverdue = false;
            for (Objetivo overdue : overdueObjectives) {
                // If it is genuinely before today, the streak broke.
                if (overdue.getDeadline() != null && overdue.getDeadline().before(startOfToday)) {
                    genuineOverdue = true;
                    break;
                }
            }
            
            if (genuineOverdue) {
                meta.setCurrentStreak(0); // Streak broken
                metaModified = true;
            }
            
            for (Objetivo overdue : overdueObjectives) {
                // Only push deadline if it was actually in the past (before today)
                if (overdue.getDeadline() != null && overdue.getDeadline().before(startOfToday)) {
                    LocalDate nextValid = calculateNextValidDay(overdue, today);
                    overdue.setDeadline(Timestamp.valueOf(LocalDateTime.of(nextValid.plusDays(1), LocalTime.MIDNIGHT)));
                    objetivoRepository.save(overdue);
                }
            }
            objetivoRepository.flush(); // Ensure updates are pushed to DB before Step 3 counts
        }

        // Step 2: Evaluate Today's Register
        boolean targetMet = registro.getQuantity() != null && registro.getQuantity() >= objetivo.getTargetValue();
        if (targetMet) {
            LocalDate currentDeadlineDate = objetivo.getDeadline() != null
                    ? objetivo.getDeadline().toLocalDateTime().toLocalDate()
                    : null;
            
            // If deadline <= StartOfDay(D+1) it means it hasn't been pushed to the future yet.
            if (currentDeadlineDate == null || !currentDeadlineDate.isAfter(today.plusDays(1))) {
                LocalDate nextValid = calculateNextValidDay(objetivo, today.plusDays(1));
                objetivo.setDeadline(Timestamp.valueOf(LocalDateTime.of(nextValid.plusDays(1), LocalTime.MIDNIGHT)));
                objetivoRepository.save(objetivo);
                objetivoRepository.flush(); // FLUSH is critical here for JPA!
            }
        }

        // Step 3: Evaluate the Goal (Meta) Streak Increment
        // This query counts how many objectives have deadline <= tomorrow.
        long pendingTodayCount = objetivoRepository.countByMetaIdAndDeadlineLessThanEqual(meta.getId(), startOfTomorrow);
        if (pendingTodayCount == 0) {
            LocalDate lastStreakLocalDate = meta.getLastStreakDay() != null 
                    ? meta.getLastStreakDay().toLocalDateTime().toLocalDate() 
                    : null;
                    
            if (lastStreakLocalDate == null || !lastStreakLocalDate.isEqual(today)) {
                meta.setCurrentStreak(meta.getCurrentStreak() + 1);
                meta.setLastStreakDay(Timestamp.valueOf(LocalDateTime.of(today, LocalTime.MIDNIGHT)));
                metaModified = true;
            }
        } 
        
        if (metaModified) {
            metaRepository.save(meta);
            metaRepository.flush();
        }
    }

    private LocalDate calculateNextValidDay(Objetivo objetivo, LocalDate fromDate) {
        LocalDate startDate = objetivo.getStartDate() != null
                ? objetivo.getStartDate().toLocalDateTime().toLocalDate()
                : fromDate;

        if (fromDate.isBefore(startDate)) {
            fromDate = startDate;
        }

        int dayMask = objetivo.getDayMask() != null && objetivo.getDayMask() > 0 ? objetivo.getDayMask() : 127; 
        int weekRep = objetivo.getWeekRep() != null && objetivo.getWeekRep() > 0 ? objetivo.getWeekRep() : 1;

        LocalDate startMonday = startDate.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
        LocalDate fromMonday = fromDate.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));

        long weeksDiff = ChronoUnit.WEEKS.between(startMonday, fromMonday);
        int weekCycle = (int) (weeksDiff % weekRep);
        
        int fromDayOfWeek = fromDate.getDayOfWeek().getValue() - 1; // 0 (Mon) to 6 (Sun)
        int firstDayOfWeekBit = Integer.numberOfTrailingZeros(dayMask); // The first day scheduled in any week

        if (weekCycle == 0) {
            // To exclude today, we shift by fromDayOfWeek + 1
            if (fromDayOfWeek < 6) {
                int remainingDaysMask = dayMask >> (fromDayOfWeek + 1);
                if (remainingDaysMask > 0) {
                    int daysToWait = Integer.numberOfTrailingZeros(remainingDaysMask) + 1;
                    return fromDate.plusDays(daysToWait);
                }
            }
            // Jump to next active week. Distance is weekRep weeks.
            // Start from fromMonday, add weekRep weeks, then add firstDayOfWeekBit days
            return fromMonday.plusWeeks(weekRep).plusDays(firstDayOfWeekBit);
        } else {
            int weeksToWait = weekRep - weekCycle;
            return fromMonday.plusWeeks(weeksToWait).plusDays(firstDayOfWeekBit);
        }
    }
}
