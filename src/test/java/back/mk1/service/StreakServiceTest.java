package back.mk1.service;

import back.mk1.domain.Meta;
import back.mk1.domain.Objetivo;
import back.mk1.domain.ObjetivoType;
import back.mk1.domain.Registro;
import back.mk1.repository.MetaRepository;
import back.mk1.repository.ObjetivoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StreakServiceTest {

    @Mock private ObjetivoRepository objetivoRepository;
    @Mock private MetaRepository metaRepository;
    @InjectMocks private StreakService streakService;

    private Meta meta;
    private Objetivo objetivo;
    private Registro registro;
    private LocalDate today;

    @BeforeEach
    void setUp() {
        today = LocalDate.now();

        meta = new Meta();
        meta.setId(1L);
        meta.setCurrentStreak(5);
        meta.setLastStreakDay(Timestamp.valueOf(today.minusDays(1).atStartOfDay()));

        objetivo = new Objetivo();
        objetivo.setId(1L);
        objetivo.setMeta(meta);
        objetivo.setTargetValue(10.0f);
        objetivo.setStartDate(Timestamp.valueOf(today.minusDays(7).atStartOfDay()));
        objetivo.setDayMask(127);
        objetivo.setWeekRep(1);
        // Default: deadline = startOfTomorrow (due today, not overdue)
        objetivo.setStreakDeadline(Timestamp.valueOf(today.plusDays(1).atStartOfDay()));

        registro = new Registro();
        registro.setId(1L);
        registro.setObjetivo(objetivo);
        registro.setFechaRegistro(Timestamp.valueOf(today.atTime(12, 0)));
        registro.setQuantity(5.0f);
    }

    // ── Null guard ────────────────────────────────────────────────────────────

    @Test
    void nullRegistro_returnsEarly() {
        streakService.processRegistroUpdate(null);
        verifyNoInteractions(objetivoRepository, metaRepository);
    }

    @Test
    void nullObjetivo_returnsEarly() {
        registro.setObjetivo(null);
        streakService.processRegistroUpdate(registro);
        verifyNoInteractions(objetivoRepository, metaRepository);
    }

    @Test
    void nullMeta_returnsEarly() {
        objetivo.setMeta(null);
        streakService.processRegistroUpdate(registro);
        verifyNoInteractions(objetivoRepository, metaRepository);
    }

    // ── Overdue detection (Bug fix: deadline == startOfToday is overdue) ──────

    @Test
    void overdueDetection_deadlineExactlyAtStartOfToday_resetsStreak() {
        // deadline = startOfToday means the window closed at midnight today
        // i.e., it was due yesterday and was not completed — genuinely overdue.
        objetivo.setStreakDeadline(Timestamp.valueOf(today.atStartOfDay()));

        when(objetivoRepository.findByMetaIdAndStreakDeadlineLessThanEqual(eq(meta.getId()), any()))
                .thenReturn(List.of(objetivo));
        when(objetivoRepository.countByMetaIdAndStreakDeadlineLessThanEqual(eq(meta.getId()), any()))
                .thenReturn(1L);

        streakService.processRegistroUpdate(registro);

        assertEquals(0, meta.getCurrentStreak(), "deadline == startOfToday must reset streak");
        verify(metaRepository).save(meta);
    }

    @Test
    void overdueDetection_deadlineClearlyBeforeToday_resetsStreak() {
        objetivo.setStreakDeadline(Timestamp.valueOf(today.minusDays(2).atStartOfDay()));

        when(objetivoRepository.findByMetaIdAndStreakDeadlineLessThanEqual(eq(meta.getId()), any()))
                .thenReturn(List.of(objetivo));
        when(objetivoRepository.countByMetaIdAndStreakDeadlineLessThanEqual(eq(meta.getId()), any()))
                .thenReturn(1L);

        streakService.processRegistroUpdate(registro);

        assertEquals(0, meta.getCurrentStreak());
        verify(objetivoRepository).save(objetivo);
    }

    @Test
    void overdueDetection_deadlineAtStartOfTomorrow_notOverdue_streakPreserved() {
        // deadline = startOfTomorrow means it's due TODAY — no reset.
        objetivo.setStreakDeadline(Timestamp.valueOf(today.plusDays(1).atStartOfDay()));

        when(objetivoRepository.findByMetaIdAndStreakDeadlineLessThanEqual(eq(meta.getId()), any()))
                .thenReturn(Collections.emptyList());
        when(objetivoRepository.countByMetaIdAndStreakDeadlineLessThanEqual(eq(meta.getId()), any()))
                .thenReturn(1L);

        streakService.processRegistroUpdate(registro);

        assertEquals(5, meta.getCurrentStreak(), "due-today objective must not reset streak");
    }

    @Test
    void overdueDetection_multipleOverdue_allPushedAndStreakReset() {
        Objetivo overdue1 = buildDailyObjetivo(2L, today.minusDays(3).atStartOfDay());
        Objetivo overdue2 = buildDailyObjetivo(3L, today.atStartOfDay());

        when(objetivoRepository.findByMetaIdAndStreakDeadlineLessThanEqual(eq(meta.getId()), any()))
                .thenReturn(List.of(overdue1, overdue2));
        when(objetivoRepository.countByMetaIdAndStreakDeadlineLessThanEqual(eq(meta.getId()), any()))
                .thenReturn(1L);

        streakService.processRegistroUpdate(registro);

        assertEquals(0, meta.getCurrentStreak());
        assertTrue(overdue1.getStreakDeadline().toLocalDateTime().toLocalDate().isAfter(today));
        assertTrue(overdue2.getStreakDeadline().toLocalDateTime().toLocalDate().isAfter(today));
        verify(objetivoRepository).save(overdue1);
        verify(objetivoRepository).save(overdue2);
    }

    // ── Deadline push on target met (Bug fix: next valid is ON/AFTER tomorrow) ─

    @Test
    void targetMet_dailyObjective_deadlinePushedToStartOfDayAfterTomorrow() {
        // For a daily objective completed today: next occurrence = tomorrow,
        // deadline = startOfDay(tomorrow + 1) = startOfDay(today + 2).
        // Buggy code would give startOfDay(today + 3) because it excluded tomorrow.
        registro.setQuantity(10.0f);

        when(objetivoRepository.findByMetaIdAndStreakDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
        when(objetivoRepository.countByMetaIdAndStreakDeadlineLessThanEqual(eq(meta.getId()), any()))
                .thenReturn(1L);

        streakService.processRegistroUpdate(registro);

        LocalDate expectedDeadlineDate = today.plusDays(2);
        assertEquals(expectedDeadlineDate, objetivo.getStreakDeadline().toLocalDateTime().toLocalDate(),
                "After completing a daily objective today, deadline must be startOfDay(today+2)");
    }

    @Test
    void targetNotMet_deadlineUnchanged() {
        registro.setQuantity(3.0f); // below targetValue of 10.0f
        LocalDate originalDate = objetivo.getStreakDeadline().toLocalDateTime().toLocalDate();

        when(objetivoRepository.findByMetaIdAndStreakDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());

        streakService.processRegistroUpdate(registro);

        assertEquals(originalDate, objetivo.getStreakDeadline().toLocalDateTime().toLocalDate());
        verify(objetivoRepository, never()).save(objetivo);
    }

    @Test
    void targetMet_futureDeadline_deadlineNotPushedAgain() {
        // If the objective is already scheduled for a future occurrence, don't pre-advance it.
        registro.setQuantity(10.0f);
        LocalDate farFuture = today.plusDays(5);
        objetivo.setStreakDeadline(Timestamp.valueOf(farFuture.atStartOfDay()));

        when(objetivoRepository.findByMetaIdAndStreakDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
        when(objetivoRepository.countByMetaIdAndStreakDeadlineLessThanEqual(eq(meta.getId()), any()))
                .thenReturn(1L);

        streakService.processRegistroUpdate(registro);

        assertEquals(farFuture, objetivo.getStreakDeadline().toLocalDateTime().toLocalDate(),
                "A future deadline must not be moved when target is met today");
        verify(objetivoRepository, never()).save(objetivo);
    }

    @Test
    void targetMet_nullDeadline_deadlineComputed() {
        registro.setQuantity(10.0f);
        objetivo.setStreakDeadline(null);

        when(objetivoRepository.findByMetaIdAndStreakDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
        when(objetivoRepository.countByMetaIdAndStreakDeadlineLessThanEqual(eq(meta.getId()), any()))
                .thenReturn(1L);

        streakService.processRegistroUpdate(registro);

        assertNotNull(objetivo.getStreakDeadline());
        assertTrue(objetivo.getStreakDeadline().toLocalDateTime().toLocalDate().isAfter(today));
    }

    // ── LONG_TERM_MILESTONE ───────────────────────────────────────────────────

    @Test
    void longTermMilestone_withQuantity_targetAlwaysMet() {
        objetivo.setType(ObjetivoType.LONG_TERM_MILESTONE);
        registro.setQuantity(1.0f);

        when(objetivoRepository.findByMetaIdAndStreakDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
        when(objetivoRepository.countByMetaIdAndStreakDeadlineLessThanEqual(eq(meta.getId()), any()))
                .thenReturn(0L);

        streakService.processRegistroUpdate(registro);

        verify(objetivoRepository).save(objetivo);
        assertEquals(6, meta.getCurrentStreak());
    }

    @Test
    void longTermMilestone_nullQuantity_targetStillMet() {
        objetivo.setType(ObjetivoType.LONG_TERM_MILESTONE);
        registro.setQuantity(null);

        when(objetivoRepository.findByMetaIdAndStreakDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
        when(objetivoRepository.countByMetaIdAndStreakDeadlineLessThanEqual(eq(meta.getId()), any()))
                .thenReturn(0L);

        streakService.processRegistroUpdate(registro);

        verify(objetivoRepository).save(objetivo);
        assertEquals(6, meta.getCurrentStreak());
    }

    // ── Streak increment / no-increment ──────────────────────────────────────

    @Test
    void allObjectivesDone_streakIncrements() {
        registro.setQuantity(10.0f);

        when(objetivoRepository.findByMetaIdAndStreakDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
        when(objetivoRepository.countByMetaIdAndStreakDeadlineLessThanEqual(eq(meta.getId()), any()))
                .thenReturn(0L);

        streakService.processRegistroUpdate(registro);

        assertEquals(6, meta.getCurrentStreak());
        assertEquals(today, meta.getLastStreakDay().toLocalDateTime().toLocalDate());
        verify(metaRepository).save(meta);
    }

    @Test
    void someObjectivesPending_streakNotIncremented() {
        registro.setQuantity(10.0f);

        when(objetivoRepository.findByMetaIdAndStreakDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
        when(objetivoRepository.countByMetaIdAndStreakDeadlineLessThanEqual(eq(meta.getId()), any()))
                .thenReturn(1L);

        streakService.processRegistroUpdate(registro);

        assertEquals(5, meta.getCurrentStreak());
        verify(metaRepository, never()).save(meta);
    }

    @Test
    void alreadyIncrementedToday_noDoubleIncrement() {
        registro.setQuantity(10.0f);
        meta.setLastStreakDay(Timestamp.valueOf(today.atStartOfDay()));

        when(objetivoRepository.findByMetaIdAndStreakDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
        when(objetivoRepository.countByMetaIdAndStreakDeadlineLessThanEqual(eq(meta.getId()), any()))
                .thenReturn(0L);

        streakService.processRegistroUpdate(registro);

        assertEquals(5, meta.getCurrentStreak(), "Must not double-increment within the same day");
        verify(metaRepository, never()).save(meta);
    }

    @Test
    void alreadyIncrementedToday_differentTime_noDoubleIncrement() {
        registro.setQuantity(10.0f);
        meta.setLastStreakDay(Timestamp.valueOf(today.atTime(23, 59)));

        when(objetivoRepository.findByMetaIdAndStreakDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
        when(objetivoRepository.countByMetaIdAndStreakDeadlineLessThanEqual(eq(meta.getId()), any()))
                .thenReturn(0L);

        streakService.processRegistroUpdate(registro);

        assertEquals(5, meta.getCurrentStreak());
        verify(metaRepository, never()).save(meta);
    }

    // ── nullFechaRegistro falls back to LocalDate.now() ──────────────────────

    @Test
    void nullFechaRegistro_usesCurrentDate() {
        registro.setFechaRegistro(null);
        registro.setQuantity(10.0f);

        when(objetivoRepository.findByMetaIdAndStreakDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
        when(objetivoRepository.countByMetaIdAndStreakDeadlineLessThanEqual(eq(meta.getId()), any()))
                .thenReturn(0L);

        streakService.processRegistroUpdate(registro);

        assertEquals(6, meta.getCurrentStreak());
        assertNotNull(meta.getLastStreakDay());
    }

    // ── Weekly repetition (weekRep > 1) ──────────────────────────────────────

    @Test
    void weeklyObjective_activeWeek_deadlineSkipsInactiveWeek() {
        // weekRep=2 with a mask that only includes today's day of week
        // → after completing, must skip the inactive week
        objetivo.setWeekRep(2);
        objetivo.setStartDate(Timestamp.valueOf(today.minusDays(14).atStartOfDay()));
        objetivo.setDayMask(1 << (today.getDayOfWeek().getValue() - 1));
        objetivo.setStreakDeadline(Timestamp.valueOf(today.plusDays(1).atStartOfDay()));
        registro.setQuantity(10.0f);

        when(objetivoRepository.findByMetaIdAndStreakDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
        when(objetivoRepository.countByMetaIdAndStreakDeadlineLessThanEqual(eq(meta.getId()), any()))
                .thenReturn(1L);

        streakService.processRegistroUpdate(registro);

        LocalDate newDeadline = objetivo.getStreakDeadline().toLocalDateTime().toLocalDate();
        assertTrue(newDeadline.isAfter(today.plusDays(7)),
                "Deadline must skip the inactive week (must be > today+7). Actual: " + newDeadline);
    }

    @Test
    void nullDayMaskAndWeekRep_defaultsToDaily() {
        objetivo.setDayMask(null);
        objetivo.setWeekRep(null);
        registro.setQuantity(10.0f);

        when(objetivoRepository.findByMetaIdAndStreakDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
        when(objetivoRepository.countByMetaIdAndStreakDeadlineLessThanEqual(eq(meta.getId()), any()))
                .thenReturn(1L);

        streakService.processRegistroUpdate(registro);

        assertTrue(objetivo.getStreakDeadline().toLocalDateTime().toLocalDate().isAfter(today));
        verify(objetivoRepository).save(objetivo);
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private Objetivo buildDailyObjetivo(Long id, java.time.LocalDateTime deadline) {
        Objetivo o = new Objetivo();
        o.setId(id);
        o.setMeta(meta);
        o.setTargetValue(10.0f);
        o.setStartDate(Timestamp.valueOf(today.minusDays(10).atStartOfDay()));
        o.setDayMask(127);
        o.setWeekRep(1);
        o.setStreakDeadline(Timestamp.valueOf(deadline));
        return o;
    }
}