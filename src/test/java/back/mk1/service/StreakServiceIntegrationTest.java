package back.mk1.service;

import back.mk1.domain.Meta;
import back.mk1.domain.Objetivo;
import back.mk1.domain.ObjetivoType;
import back.mk1.domain.Registro;
import back.mk1.repository.MetaRepository;
import back.mk1.repository.ObjetivoRepository;
import back.mk1.repository.RegistroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class StreakServiceIntegrationTest {

    @Autowired private StreakService streakService;
    @Autowired private MetaRepository metaRepository;
    @Autowired private ObjetivoRepository objetivoRepository;
    @Autowired private RegistroRepository registroRepository;

    private LocalDate today;

    @BeforeEach
    void setUp() {
        today = LocalDate.now();
    }

    // ── Normal happy path ─────────────────────────────────────────────────────

    @Test
    void normalCase_completeDaily_streakIncrements() {
        Meta meta = savedMeta(5, today.minusDays(1));
        // deadline = startOfTomorrow means due today
        Objetivo obj = savedDailyObjetivo(meta, 10.0f, today.plusDays(1).atStartOfDay());
        Registro reg = savedRegistro(obj, today.atTime(10, 0), 10.0f);

        streakService.processRegistroUpdate(reg);

        Meta m = metaRepository.findById(meta.getId()).orElseThrow();
        Objetivo o = objetivoRepository.findById(obj.getId()).orElseThrow();

        assertEquals(6, m.getCurrentStreak(), "Streak should go from 5 to 6");
        assertEquals(today, m.getLastStreakDay().toLocalDateTime().toLocalDate());
        // Next occurrence = tomorrow → deadline = startOfDay(today+2)
        assertEquals(today.plusDays(2), o.getStreakDeadline().toLocalDateTime().toLocalDate());
    }

    // ── Overdue detection ─────────────────────────────────────────────────────

    @Test
    void overdueDetection_deadlineExactlyAtStartOfToday_streakReset() {
        // deadline == startOfToday means the objective was due YESTERDAY and missed.
        // Bug fix: old code used 'before' and missed this boundary. Fixed code uses '!after' (≤).
        Meta meta = savedMeta(10, today.minusDays(1));
        Objetivo missedObj = savedDailyObjetivo(meta, 5.0f, today.atStartOfDay());
        Objetivo todayObj  = savedDailyObjetivo(meta, 10.0f, today.plusDays(1).atStartOfDay());

        Registro reg = savedRegistro(todayObj, today.atTime(10, 0), 10.0f);

        streakService.processRegistroUpdate(reg);

        Meta m = metaRepository.findById(meta.getId()).orElseThrow();
        Objetivo missed = objetivoRepository.findById(missedObj.getId()).orElseThrow();

        assertEquals(0, m.getCurrentStreak(),
                "Streak must reset when any objective's deadline == startOfToday (was due yesterday)");
        assertTrue(missed.getStreakDeadline().toLocalDateTime().toLocalDate().isAfter(today),
                "Overdue objective's deadline must be pushed to a future valid date");
    }

    @Test
    void overdueDetection_deadlineClearlyPast_streakReset() {
        Meta meta = savedMeta(7, today.minusDays(3));
        Objetivo missed = savedDailyObjetivo(meta, 5.0f, today.minusDays(1).atStartOfDay());
        Objetivo cur    = savedDailyObjetivo(meta, 10.0f, today.plusDays(1).atStartOfDay());

        Registro reg = savedRegistro(cur, today.atTime(10, 0), 10.0f);

        streakService.processRegistroUpdate(reg);

        Meta m = metaRepository.findById(meta.getId()).orElseThrow();
        assertEquals(0, m.getCurrentStreak());
    }

    @Test
    void overdueDetection_sameObjectiveCompletedAfterReset_streakBecomes1() {
        // Single objective that was overdue (deadline = startOfToday).
        // The user submits a registro for IT today, meeting the target.
        // Expected: streak resets to 0, then the objective's completion pushes
        // its deadline past tomorrow, so count = 0 and streak increments to 1.
        Meta meta = savedMeta(5, today.minusDays(2));
        Objetivo obj = savedDailyObjetivo(meta, 10.0f, today.atStartOfDay());
        Registro reg = savedRegistro(obj, today.atTime(10, 0), 10.0f);

        streakService.processRegistroUpdate(reg);

        Meta m = metaRepository.findById(meta.getId()).orElseThrow();
        assertEquals(1, m.getCurrentStreak(),
                "Streak resets to 0 then immediately increments to 1 when the only objective is completed");
    }

    // ── Target not met ────────────────────────────────────────────────────────

    @Test
    void targetNotMet_deadlineUnchanged_streakNotIncremented() {
        Meta meta = savedMeta(3, today.minusDays(1));
        Objetivo obj = savedDailyObjetivo(meta, 10.0f, today.plusDays(1).atStartOfDay());
        Registro reg = savedRegistro(obj, today.atTime(10, 0), 4.0f); // below 10

        streakService.processRegistroUpdate(reg);

        Meta m = metaRepository.findById(meta.getId()).orElseThrow();
        Objetivo o = objetivoRepository.findById(obj.getId()).orElseThrow();

        assertEquals(3, m.getCurrentStreak(), "Streak must stay if target not met");
        assertEquals(today.plusDays(1), o.getStreakDeadline().toLocalDateTime().toLocalDate(),
                "Deadline must not move when target is not met");
    }

    // ── Multiple objectives in goal ───────────────────────────────────────────

    @Test
    void twoObjectives_oneComplete_streakNotIncremented() {
        Meta meta = savedMeta(4, today.minusDays(1));
        Objetivo obj1 = savedDailyObjetivo(meta, 10.0f, today.plusDays(1).atStartOfDay());
        savedDailyObjetivo(meta, 10.0f, today.plusDays(1).atStartOfDay()); // obj2 not completed

        Registro reg = savedRegistro(obj1, today.atTime(10, 0), 10.0f);

        streakService.processRegistroUpdate(reg);

        Meta m = metaRepository.findById(meta.getId()).orElseThrow();
        assertEquals(4, m.getCurrentStreak(), "Streak must not increment when one objective remains");
    }

    @Test
    void twoObjectives_bothComplete_streakIncrements() {
        Meta meta = savedMeta(4, today.minusDays(1));
        Objetivo obj1 = savedDailyObjetivo(meta, 10.0f, today.plusDays(1).atStartOfDay());
        Objetivo obj2 = savedDailyObjetivo(meta, 10.0f, today.plusDays(1).atStartOfDay());

        streakService.processRegistroUpdate(savedRegistro(obj1, today.atTime(9, 0), 10.0f));
        streakService.processRegistroUpdate(savedRegistro(obj2, today.atTime(10, 0), 10.0f));

        Meta m = metaRepository.findById(meta.getId()).orElseThrow();
        assertEquals(5, m.getCurrentStreak(), "Streak must increment once all objectives done");
    }

    // ── Idempotency ───────────────────────────────────────────────────────────

    @Test
    void idempotency_sameRegistroProcessedTwice_singleIncrement() {
        Meta meta = savedMeta(2, today.minusDays(1));
        Objetivo obj = savedDailyObjetivo(meta, 10.0f, today.plusDays(1).atStartOfDay());
        Registro reg = savedRegistro(obj, today.atTime(10, 0), 10.0f);

        streakService.processRegistroUpdate(reg);
        streakService.processRegistroUpdate(reg);

        Meta m = metaRepository.findById(meta.getId()).orElseThrow();
        assertEquals(3, m.getCurrentStreak(), "Double-processing must not double-increment");
    }

    // ── Already incremented today ─────────────────────────────────────────────

    @Test
    void alreadyIncrementedToday_noDoubleIncrement() {
        Meta meta = savedMeta(5, today); // lastStreakDay = today
        Objetivo obj = savedDailyObjetivo(meta, 10.0f, today.plusDays(2).atStartOfDay()); // already pushed
        Registro reg = savedRegistro(obj, today.atTime(15, 0), 10.0f);

        streakService.processRegistroUpdate(reg);

        Meta m = metaRepository.findById(meta.getId()).orElseThrow();
        assertEquals(5, m.getCurrentStreak());
    }

    // ── LONG_TERM_MILESTONE ───────────────────────────────────────────────────

    @Test
    void longTermMilestone_anyRegistro_targetMet() {
        Meta meta = savedMeta(1, today.minusDays(1));
        Objetivo obj = savedDailyObjetivo(meta, 100.0f, today.plusDays(1).atStartOfDay());
        obj.setType(ObjetivoType.LONG_TERM_MILESTONE);
        objetivoRepository.saveAndFlush(obj);

        // quantity is far below targetValue but must still count for milestone
        Registro reg = savedRegistro(obj, today.atTime(10, 0), 0.5f);

        streakService.processRegistroUpdate(reg);

        Objetivo o = objetivoRepository.findById(obj.getId()).orElseThrow();
        assertTrue(o.getStreakDeadline().toLocalDateTime().toLocalDate().isAfter(today),
                "Milestone deadline must be pushed regardless of quantity");
    }

    @Test
    void longTermMilestone_nullQuantity_targetMet() {
        Meta meta = savedMeta(1, today.minusDays(1));
        Objetivo obj = savedDailyObjetivo(meta, 50.0f, today.plusDays(1).atStartOfDay());
        obj.setType(ObjetivoType.LONG_TERM_MILESTONE);
        objetivoRepository.saveAndFlush(obj);

        Registro reg = savedRegistro(obj, today.atTime(10, 0), null);

        streakService.processRegistroUpdate(reg);

        Objetivo o = objetivoRepository.findById(obj.getId()).orElseThrow();
        assertTrue(o.getStreakDeadline().toLocalDateTime().toLocalDate().isAfter(today));
    }

    // ── Correct next-deadline calculation (Bug fix: include fromDate) ─────────

    @Test
    void deadlinePush_dailyObjective_nextDeadlineIsStartOfDayAfterTomorrow() {
        // After completing today, next occurrence = tomorrow.
        // deadline must be startOfDay(tomorrow + 1) = startOfDay(today + 2).
        // Buggy code would give startOfDay(today + 3) by skipping tomorrow.
        Meta meta = savedMeta(3, today.minusDays(1));
        Objetivo obj = savedDailyObjetivo(meta, 10.0f, today.plusDays(1).atStartOfDay());
        Registro reg = savedRegistro(obj, today.atTime(10, 0), 10.0f);

        streakService.processRegistroUpdate(reg);

        Objetivo o = objetivoRepository.findById(obj.getId()).orElseThrow();
        assertEquals(today.plusDays(2), o.getStreakDeadline().toLocalDateTime().toLocalDate(),
                "Daily objective completed today → deadline must be startOfDay(today+2)");
    }

    @Test
    void deadlinePush_futureDeadline_notMovedAgain() {
        Meta meta = savedMeta(5, today.minusDays(1));
        Timestamp original = Timestamp.valueOf(today.plusDays(5).atStartOfDay());
        Objetivo obj = savedDailyObjetivo(meta, 10.0f, today.plusDays(5).atStartOfDay());
        Registro reg = savedRegistro(obj, today.atTime(10, 0), 10.0f);

        streakService.processRegistroUpdate(reg);

        Objetivo o = objetivoRepository.findById(obj.getId()).orElseThrow();
        assertEquals(original, o.getStreakDeadline(), "A deadline far in the future must not be moved");
    }

    // ── nullFechaRegistro ─────────────────────────────────────────────────────

    @Test
    void nullFechaRegistro_usesTodayFallback_streakIncrements() {
        Meta meta = savedMeta(1, today.minusDays(1));
        Objetivo obj = savedDailyObjetivo(meta, 10.0f, today.plusDays(1).atStartOfDay());
        Registro reg = savedRegistro(obj, null, 10.0f);

        streakService.processRegistroUpdate(reg);

        Meta m = metaRepository.findById(meta.getId()).orElseThrow();
        assertEquals(2, m.getCurrentStreak());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Meta savedMeta(int streak, LocalDate lastStreakDay) {
        Meta m = new Meta();
        m.setCurrentStreak(streak);
        m.setLastStreakDay(Timestamp.valueOf(lastStreakDay.atStartOfDay()));
        return metaRepository.saveAndFlush(m);
    }

    private Objetivo savedDailyObjetivo(Meta meta, float target, java.time.LocalDateTime deadline) {
        Objetivo o = new Objetivo();
        o.setMeta(meta);
        o.setTargetValue(target);
        o.setStartDate(Timestamp.valueOf(today.minusDays(7).atStartOfDay()));
        o.setDayMask(127);
        o.setWeekRep(1);
        o.setStreakDeadline(Timestamp.valueOf(deadline));
        return objetivoRepository.saveAndFlush(o);
    }

    private Registro savedRegistro(Objetivo obj, java.time.LocalDateTime fechaRegistro, Float quantity) {
        Registro r = new Registro();
        r.setObjetivo(obj);
        r.setFechaRegistro(fechaRegistro != null ? Timestamp.valueOf(fechaRegistro) : null);
        r.setQuantity(quantity);
        return registroRepository.saveAndFlush(r);
    }
}