package back.mk1.service;

import back.mk1.domain.Meta;
import back.mk1.domain.Objetivo;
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
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class StreakServiceIntegrationTest {

    @Autowired
    private StreakService streakService;

    @Autowired
    private MetaRepository metaRepository;

    @Autowired
    private ObjetivoRepository objetivoRepository;

    @Autowired
    private RegistroRepository registroRepository;

    private LocalDate today;

    @BeforeEach
    void setUp() {
        today = LocalDate.now();
    }

    @Test
    void testNormalCase_TargetMet_StreakIncremented() {
        Meta meta = new Meta();
        meta.setCurrentStreak(5);
        meta.setLastStreakDay(Timestamp.valueOf(today.minusDays(1).atStartOfDay()));
        meta = metaRepository.saveAndFlush(meta);

        Objetivo obj = new Objetivo();
        obj.setMeta(meta);
        obj.setTargetValue(10.0f);
        obj.setStartDate(Timestamp.valueOf(today.minusDays(7).atStartOfDay()));
        obj.setDayMask(127); 
        obj.setWeekRep(1);
        obj.setDeadline(Timestamp.valueOf(today.atStartOfDay()));
        obj = objetivoRepository.saveAndFlush(obj);

        Registro reg = new Registro();
        reg.setObjetivo(obj);
        reg.setFechaRegistro(Timestamp.valueOf(today.atTime(10, 0)));
        reg.setQuantity(10.0f);
        reg = registroRepository.saveAndFlush(reg);

        streakService.processRegistroUpdate(reg);

        Meta updatedMeta = metaRepository.findById(meta.getId()).orElseThrow();
        Objetivo updatedObj = objetivoRepository.findById(obj.getId()).orElseThrow();

        assertEquals(6, updatedMeta.getCurrentStreak(), "Streak should increment to 6");
        assertEquals(today, updatedMeta.getLastStreakDay().toLocalDateTime().toLocalDate(), "Last streak day should be today");
        assertTrue(updatedObj.getDeadline().toLocalDateTime().toLocalDate().isAfter(today), "Deadline should move to tomorrow");
    }

    @Test
    void testEdgeCase_OverdueObjectives_StreakReset() {
        Meta meta = new Meta();
        meta.setCurrentStreak(10);
        meta.setLastStreakDay(Timestamp.valueOf(today.minusDays(3).atStartOfDay()));
        meta = metaRepository.saveAndFlush(meta);

        Objetivo missedObj = new Objetivo();
        missedObj.setMeta(meta);
        missedObj.setTargetValue(5.0f);
        missedObj.setStartDate(Timestamp.valueOf(today.minusDays(10).atStartOfDay()));
        missedObj.setDayMask(127); 
        missedObj.setWeekRep(1);
        missedObj.setDeadline(Timestamp.valueOf(today.minusDays(1).atStartOfDay())); 
        missedObj = objetivoRepository.saveAndFlush(missedObj);

        Objetivo todaysObj = new Objetivo();
        todaysObj.setMeta(meta);
        todaysObj.setTargetValue(10.0f);
        todaysObj.setStartDate(Timestamp.valueOf(today.minusDays(10).atStartOfDay()));
        todaysObj.setDayMask(127);
        todaysObj.setWeekRep(1);
        todaysObj.setDeadline(Timestamp.valueOf(today.atStartOfDay()));
        todaysObj = objetivoRepository.saveAndFlush(todaysObj);

        Registro reg = new Registro();
        reg.setObjetivo(todaysObj);
        reg.setFechaRegistro(Timestamp.valueOf(today.atTime(10, 0)));
        reg.setQuantity(10.0f); 
        reg = registroRepository.saveAndFlush(reg);

        streakService.processRegistroUpdate(reg);

        Meta updatedMeta = metaRepository.findById(meta.getId()).orElseThrow();
        Objetivo updatedMissedObj = objetivoRepository.findById(missedObj.getId()).orElseThrow();

        assertEquals(1, updatedMeta.getCurrentStreak(), "Streak MUST reset to 0, then increment to 1 since today's is completed");
        assertTrue(updatedMissedObj.getDeadline().toLocalDateTime().toLocalDate().isAfter(today), 
            "Overdue objective's deadline should have been pushed to the future during catch-up");
    }

    @Test
    void testEdgeCase_PartialUpdate_StreakNotIncremented() {
        Meta meta = new Meta();
        meta.setCurrentStreak(3);
        meta.setLastStreakDay(Timestamp.valueOf(today.minusDays(1).atStartOfDay()));
        meta = metaRepository.saveAndFlush(meta);

        Objetivo obj = new Objetivo();
        obj.setMeta(meta);
        obj.setTargetValue(10.0f);
        obj.setStartDate(Timestamp.valueOf(today.minusDays(7).atStartOfDay()));
        obj.setDayMask(127);
        obj.setWeekRep(1);
        obj.setDeadline(Timestamp.valueOf(today.atStartOfDay()));
        obj = objetivoRepository.saveAndFlush(obj);

        Registro reg = new Registro();
        reg.setObjetivo(obj);
        reg.setFechaRegistro(Timestamp.valueOf(today.atTime(10, 0)));
        reg.setQuantity(4.0f); 
        reg = registroRepository.saveAndFlush(reg);

        streakService.processRegistroUpdate(reg);

        Meta updatedMeta = metaRepository.findById(meta.getId()).orElseThrow();
        assertEquals(3, updatedMeta.getCurrentStreak(), "Streak should remain 3 because target is not met");
        
        Objetivo updatedObj = objetivoRepository.findById(obj.getId()).orElseThrow();
        assertEquals(today, updatedObj.getDeadline().toLocalDateTime().toLocalDate(), "Deadline should not move yet");
    }
}
