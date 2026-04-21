package back.mk1.service;

import back.mk1.domain.Meta;
import back.mk1.domain.Objetivo;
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

    @Mock
    private ObjetivoRepository objetivoRepository;

    @Mock
    private MetaRepository metaRepository;

    @InjectMocks
    private StreakService streakService;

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
        objetivo.setDayMask(127); // All days (Mon-Sun)
        objetivo.setWeekRep(1); // Every week
        objetivo.setDeadline(Timestamp.valueOf(today.atStartOfDay()));

        registro = new Registro();
        registro.setId(1L);
        registro.setObjetivo(objetivo);
        registro.setFechaRegistro(Timestamp.valueOf(today.atTime(12, 0)));
        registro.setQuantity(5.0f); // Target not met by default
    }

    @Test
    void processRegistroUpdate_NullInputs_ShouldReturnEarly() {
        streakService.processRegistroUpdate(null);
        verifyNoInteractions(objetivoRepository, metaRepository);

        registro.setObjetivo(null);
        streakService.processRegistroUpdate(registro);
        verifyNoInteractions(objetivoRepository, metaRepository);

        registro.setObjetivo(objetivo);
        objetivo.setMeta(null);
        streakService.processRegistroUpdate(registro);
        verifyNoInteractions(objetivoRepository, metaRepository);
    }

    @Test
    void processRegistroUpdate_CatchUpBoundaryDeadlineAtStartOfToday_ShouldNotResetOrPush() {
        Objetivo boundary = new Objetivo();
        boundary.setId(99L);
        boundary.setMeta(meta);
        boundary.setStartDate(Timestamp.valueOf(today.minusDays(7).atStartOfDay()));
        boundary.setDayMask(127);
        boundary.setWeekRep(1);
        boundary.setDeadline(Timestamp.valueOf(today.atStartOfDay()));

        when(objetivoRepository.findByMetaIdAndDeadlineLessThanEqual(eq(meta.getId()), any(Timestamp.class)))
                .thenReturn(List.of(boundary));
        when(objetivoRepository.countByMetaIdAndDeadlineLessThanEqual(eq(meta.getId()), any(Timestamp.class)))
                .thenReturn(1L);

        streakService.processRegistroUpdate(registro);

        assertEquals(5, meta.getCurrentStreak());
        assertEquals(today, boundary.getDeadline().toLocalDateTime().toLocalDate());
        verify(objetivoRepository, never()).save(boundary);
        verify(metaRepository, never()).save(meta);
    }

    @Test
    void processRegistroUpdate_CatchUpPhase_BrokenStreak() {
        // Arrange
            Objetivo overdue = new Objetivo();
        overdue.setId(2L);
        overdue.setStartDate(Timestamp.valueOf(today.minusDays(10).atStartOfDay()));
        overdue.setDayMask(127);
        overdue.setWeekRep(1);
        overdue.setDeadline(Timestamp.valueOf(today.minusDays(2).atStartOfDay())); // Set the deadline strictly before today
        
        // Use any(Timestamp.class) to ensure the mock matches even if timestamps have slight discrepancies
        when(objetivoRepository.findByMetaIdAndDeadlineLessThanEqual(eq(meta.getId()), any(Timestamp.class)))
                .thenReturn(List.of(overdue));
        // Force the count to return > 0 so that it doesn't accidentally trigger a streak increment in Step 3
        when(objetivoRepository.countByMetaIdAndDeadlineLessThanEqual(eq(meta.getId()), any(Timestamp.class)))
                .thenReturn(1L);
                
        // Act
        streakService.processRegistroUpdate(registro);
        
        // Assert
        assertEquals(0, meta.getCurrentStreak(), "Streak should be reset to 0 because of overdue objective");
        verify(objetivoRepository).save(overdue);
        assertNotNull(overdue.getDeadline(), "Overdue objective deadline should be pushed to the future");
    }

    @Test
    void processRegistroUpdate_TargetNotMet_NoDeadlineUpdate() {
        // Arrange
        when(objetivoRepository.findByMetaIdAndDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
                
        // Act
        streakService.processRegistroUpdate(registro);
        
        // Assert
        verify(objetivoRepository, never()).save(objetivo); // Deadline shouldn't update if target not met
    }

    @Test
    void processRegistroUpdate_TargetMet_DeadlineUpdated() {
        // Arrange
        registro.setQuantity(10.0f); // Meet the target
        when(objetivoRepository.findByMetaIdAndDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
                
        // Act
        streakService.processRegistroUpdate(registro);
        
        // Assert
        verify(objetivoRepository).save(objetivo);
        LocalDate newDeadlineDate = objetivo.getDeadline().toLocalDateTime().toLocalDate();
        assertTrue(newDeadlineDate.isAfter(today), "Deadline should be pushed to tomorrow or later");
    }

    @Test
    void processRegistroUpdate_TargetMet_WithAlreadyFutureDeadline_ShouldNotUpdateDeadlineAgain() {
        registro.setQuantity(10.0f);
        objetivo.setDeadline(Timestamp.valueOf(today.plusDays(5).atStartOfDay()));

        when(objetivoRepository.findByMetaIdAndDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
        when(objetivoRepository.countByMetaIdAndDeadlineLessThanEqual(eq(meta.getId()), any(Timestamp.class)))
                .thenReturn(1L);

        streakService.processRegistroUpdate(registro);

        assertEquals(today.plusDays(5), objetivo.getDeadline().toLocalDateTime().toLocalDate());
        verify(objetivoRepository, never()).save(objetivo);
    }

    @Test
    void processRegistroUpdate_StreakIncremented_WhenAllObjectivesCompleted() {
        // Arrange
        registro.setQuantity(10.0f); 

        when(objetivoRepository.findByMetaIdAndDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
        when(objetivoRepository.countByMetaIdAndDeadlineLessThanEqual(eq(meta.getId()), any(Timestamp.class)))
                .thenReturn(0L); // No pending objectives today
                
        // Act
        streakService.processRegistroUpdate(registro);
        
        // Assert
        assertEquals(6, meta.getCurrentStreak(), "Streak should be incremented from 5 to 6");
        assertEquals(today, meta.getLastStreakDay().toLocalDateTime().toLocalDate(), "Last streak day should be today");
        verify(metaRepository).save(meta);
    }

    @Test
    void processRegistroUpdate_StreakNotIncremented_WhenObjectivesPending() {
        // Arrange
        registro.setQuantity(10.0f);
        when(objetivoRepository.findByMetaIdAndDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
        when(objetivoRepository.countByMetaIdAndDeadlineLessThanEqual(eq(meta.getId()), any(Timestamp.class)))
                .thenReturn(1L); // 1 pending objective today
                
        // Act
        streakService.processRegistroUpdate(registro);
        
        // Assert
        assertEquals(5, meta.getCurrentStreak(), "Streak should NOT be incremented if other objectives are pending");
        verify(metaRepository, never()).save(meta); // Should not save unless streak was incremented or reset
    }

    @Test
    void processRegistroUpdate_StreakNotIncremented_WhenAlreadyCompletedToday() {
        // Arrange
        registro.setQuantity(10.0f);
        meta.setLastStreakDay(Timestamp.valueOf(today.atStartOfDay())); // Already completed today!
        
        when(objetivoRepository.findByMetaIdAndDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
        when(objetivoRepository.countByMetaIdAndDeadlineLessThanEqual(eq(meta.getId()), any(Timestamp.class)))
                .thenReturn(0L); 
                
        // Act
        streakService.processRegistroUpdate(registro);
        
        // Assert
        assertEquals(5, meta.getCurrentStreak(), "Streak should NOT double-increment for the same day");
        verify(metaRepository, never()).save(meta); // If it hasn't changed, do not save it!
    }

    @Test
    void processRegistroUpdate_StreakNotIncremented_WhenLastStreakIsTodayDifferentTime() {
        registro.setQuantity(10.0f);
        meta.setLastStreakDay(Timestamp.valueOf(today.atTime(23, 59)));

        when(objetivoRepository.findByMetaIdAndDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
        when(objetivoRepository.countByMetaIdAndDeadlineLessThanEqual(eq(meta.getId()), any(Timestamp.class)))
                .thenReturn(0L);

        streakService.processRegistroUpdate(registro);

        assertEquals(5, meta.getCurrentStreak());
        verify(metaRepository, never()).save(meta);
    }

    @Test
    void processRegistroUpdate_UsesCurrentDate_WhenFechaRegistroIsNull() {
        registro.setFechaRegistro(null);
        registro.setQuantity(10.0f);

        when(objetivoRepository.findByMetaIdAndDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
        when(objetivoRepository.countByMetaIdAndDeadlineLessThanEqual(eq(meta.getId()), any(Timestamp.class)))
                .thenReturn(0L);

        streakService.processRegistroUpdate(registro);

        assertEquals(6, meta.getCurrentStreak());
        assertNotNull(meta.getLastStreakDay());
        verify(metaRepository).save(meta);
    }

    @Test
    void processRegistroUpdate_DefaultSchedule_WhenDayMaskAndWeekRepAreNull() {
        registro.setQuantity(10.0f);
        objetivo.setDayMask(null);
        objetivo.setWeekRep(null);

        when(objetivoRepository.findByMetaIdAndDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
        when(objetivoRepository.countByMetaIdAndDeadlineLessThanEqual(eq(meta.getId()), any(Timestamp.class)))
                .thenReturn(1L);

        streakService.processRegistroUpdate(registro);

        assertTrue(objetivo.getDeadline().toLocalDateTime().toLocalDate().isAfter(today));
        verify(objetivoRepository).save(objetivo);
    }

    @Test
    void processRegistroUpdate_DefaultSchedule_WhenDayMaskAndWeekRepAreZero() {
        registro.setQuantity(10.0f);
        objetivo.setDayMask(0);
        objetivo.setWeekRep(0);

        when(objetivoRepository.findByMetaIdAndDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
        when(objetivoRepository.countByMetaIdAndDeadlineLessThanEqual(eq(meta.getId()), any(Timestamp.class)))
                .thenReturn(1L);

        streakService.processRegistroUpdate(registro);

        assertTrue(objetivo.getDeadline().toLocalDateTime().toLocalDate().isAfter(today));
        verify(objetivoRepository).save(objetivo);
    }

    @Test
    void processRegistroUpdate_TargetMet_WithFutureStartDate_ShouldClampToScheduleStart() {
        registro.setQuantity(10.0f);
        objetivo.setStartDate(Timestamp.valueOf(today.plusDays(5).atStartOfDay()));

        when(objetivoRepository.findByMetaIdAndDeadlineLessThanEqual(anyLong(), any()))
                .thenReturn(Collections.emptyList());
        when(objetivoRepository.countByMetaIdAndDeadlineLessThanEqual(eq(meta.getId()), any(Timestamp.class)))
                .thenReturn(1L);

        streakService.processRegistroUpdate(registro);

        LocalDate newDeadlineDate = objetivo.getDeadline().toLocalDateTime().toLocalDate();
        assertFalse(newDeadlineDate.isBefore(today.plusDays(6)), "Deadline should not be earlier than the first valid day after startDate");
    }

    @Test
    void processRegistroUpdate_CatchUpPhase_MultipleOverdues_ShouldResetAndPushAllPastDeadlines() {
        Objetivo overdue1 = new Objetivo();
        overdue1.setId(11L);
        overdue1.setStartDate(Timestamp.valueOf(today.minusDays(10).atStartOfDay()));
        overdue1.setDayMask(127);
        overdue1.setWeekRep(1);
        overdue1.setDeadline(Timestamp.valueOf(today.minusDays(1).atStartOfDay()));

        Objetivo overdue2 = new Objetivo();
        overdue2.setId(12L);
        overdue2.setStartDate(Timestamp.valueOf(today.minusDays(10).atStartOfDay()));
        overdue2.setDayMask(127);
        overdue2.setWeekRep(1);
        overdue2.setDeadline(Timestamp.valueOf(today.minusDays(3).atStartOfDay()));

        when(objetivoRepository.findByMetaIdAndDeadlineLessThanEqual(eq(meta.getId()), any(Timestamp.class)))
                .thenReturn(List.of(overdue1, overdue2));
        when(objetivoRepository.countByMetaIdAndDeadlineLessThanEqual(eq(meta.getId()), any(Timestamp.class)))
                .thenReturn(1L);

        streakService.processRegistroUpdate(registro);

        assertEquals(0, meta.getCurrentStreak());
        assertTrue(overdue1.getDeadline().toLocalDateTime().toLocalDate().isAfter(today));
        assertTrue(overdue2.getDeadline().toLocalDateTime().toLocalDate().isAfter(today));
        verify(objetivoRepository).save(overdue1);
        verify(objetivoRepository).save(overdue2);
        verify(metaRepository).save(meta);
    }

    @Test
    void calculateNextValidDay_InactiveWeek_JumpToNextActiveWeek() {
        // Arrange - Setup an objective that only happens every 2 weeks
        objetivo.setWeekRep(2); 
        objetivo.setStartDate(Timestamp.valueOf(today.minusDays(14).atStartOfDay())); // Started 2 weeks ago (Active)
        
        // CRITICAL FIX: The objective must only be valid on TODAY's day of the week,
        // so that there are no other days left in the current active week, forcing it to jump weeks.
        objetivo.setDayMask(1 << (today.getDayOfWeek().getValue() - 1));
        
        registro.setFechaRegistro(Timestamp.valueOf(today.atTime(12, 0)));
        registro.setQuantity(10.0f); 
        
        when(objetivoRepository.findByMetaIdAndDeadlineLessThanEqual(anyLong(), any(Timestamp.class)))
                .thenReturn(Collections.emptyList());
        // Don't care about streak increment for this test
        when(objetivoRepository.countByMetaIdAndDeadlineLessThanEqual(eq(meta.getId()), any(Timestamp.class)))
                .thenReturn(1L);
                
        // Act
        streakService.processRegistroUpdate(registro);
        
        // Assert
        verify(objetivoRepository).save(objetivo);
        LocalDate newDeadlineDate = objetivo.getDeadline().toLocalDateTime().toLocalDate();
        
        // Because weekRep = 2, and we are completing it this week, 
        // the next valid deadline should skip the inactive week.
        // It should be at least 7 days from tomorrow.
        assertTrue(newDeadlineDate.isAfter(today.plusDays(6)), "Deadline should skip the inactive week. Actual deadline: " + newDeadlineDate);
    }
}
