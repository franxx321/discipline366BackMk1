package back.mk1.controller;

import back.mk1.TestBase;
import back.mk1.domain.Meta;
import back.mk1.domain.Objetivo;
import back.mk1.domain.Registro;
import back.mk1.domain.Usuario;
import back.mk1.repository.MetaRepository;
import back.mk1.repository.ObjetivoRepository;
import back.mk1.repository.RegistroRepository;
import back.mk1.repository.UsuarioRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.sql.Timestamp;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class StatsControllerTest extends TestBase {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private MetaRepository metaRepository;

    @Autowired
    private ObjetivoRepository objetivoRepository;

    @Autowired
    private RegistroRepository registroRepository;

    @Test
    void statsEndpoints_returnExpectedMetrics_forCurrentUser() throws Exception {
        String tokenA = registerAndLogin("stats_user_a");
        String tokenB = registerAndLogin("stats_user_b");

        Usuario userA = usuarioRepository.findByUsername("stats_user_a").orElseThrow();
        Usuario userB = usuarioRepository.findByUsername("stats_user_b").orElseThrow();

        Meta metaA1 = new Meta();
        metaA1.setNombre("Meta A1");
        metaA1.setUsuario(userA);
        metaA1.setCurrentStreak(4);
        metaA1.setLastStreakDay(Timestamp.valueOf(LocalDateTime.parse("2026-01-16T00:00:00")));
        metaA1 = metaRepository.saveAndFlush(metaA1);

        Meta metaA2 = new Meta();
        metaA2.setNombre("Meta A2");
        metaA2.setUsuario(userA);
        metaA2.setCurrentStreak(2);
        metaA2.setLastStreakDay(Timestamp.valueOf(LocalDateTime.parse("2026-01-15T00:00:00")));
        metaA2 = metaRepository.saveAndFlush(metaA2);

        Meta metaB = new Meta();
        metaB.setNombre("Meta B");
        metaB.setUsuario(userB);
        metaB.setCurrentStreak(9);
        metaB.setLastStreakDay(Timestamp.valueOf(LocalDateTime.parse("2026-01-15T00:00:00")));
        metaB = metaRepository.saveAndFlush(metaB);

        Objetivo o1 = new Objetivo();
        o1.setNombre("A-Obj-1");
        o1.setMeta(metaA1);
        o1.setStreakDeadline(Timestamp.valueOf(LocalDateTime.parse("2026-01-15T00:00:00")));
        o1.setStartDate(Timestamp.valueOf(LocalDateTime.parse("2026-01-15T00:00:00")));
        o1.setDayMask(1 << 3); // Thursday
        o1.setWeekRep(1);
        o1.setTargetValue(10.0f);
        o1 = objetivoRepository.saveAndFlush(o1);

        Objetivo o2 = new Objetivo();
        o2.setNombre("A-Obj-2");
        o2.setMeta(metaA1);
        o2.setStreakDeadline(Timestamp.valueOf(LocalDateTime.parse("2026-01-15T00:00:00")));
        o2.setStartDate(Timestamp.valueOf(LocalDateTime.parse("2026-01-15T00:00:00")));
        o2.setDayMask(1 << 3); // Thursday
        o2.setWeekRep(1);
        o2.setTargetValue(5.0f);
        o2 = objetivoRepository.saveAndFlush(o2);

        Objetivo o3 = new Objetivo();
        o3.setNombre("A-Obj-3");
        o3.setMeta(metaA2);
        o3.setStreakDeadline(Timestamp.valueOf(LocalDateTime.parse("2026-01-16T00:00:00")));
        o3.setStartDate(Timestamp.valueOf(LocalDateTime.parse("2026-01-16T00:00:00")));
        o3.setDayMask(1 << 4); // Friday
        o3.setWeekRep(1);
        o3.setTargetValue(3.0f);
        o3 = objetivoRepository.saveAndFlush(o3);

        Objetivo ob = new Objetivo();
        ob.setNombre("B-Obj-1");
        ob.setMeta(metaB);
        ob.setStreakDeadline(Timestamp.valueOf(LocalDateTime.parse("2026-01-15T00:00:00")));
        ob.setStartDate(Timestamp.valueOf(LocalDateTime.parse("2026-01-15T00:00:00")));
        ob.setDayMask(1 << 3); // Thursday
        ob.setWeekRep(1);
        ob.setTargetValue(1.0f);
        ob = objetivoRepository.saveAndFlush(ob);

        Registro r1 = new Registro();
        r1.setObjetivo(o1);
        r1.setFechaRegistro(Timestamp.valueOf(LocalDateTime.parse("2026-01-15T09:00:00")));
        r1.setQuantity(10.0f); // equal target => completed
        registroRepository.saveAndFlush(r1);

        Registro r2 = new Registro();
        r2.setObjetivo(o2);
        r2.setFechaRegistro(Timestamp.valueOf(LocalDateTime.parse("2026-01-15T11:00:00")));
        r2.setQuantity(4.0f);
        registroRepository.saveAndFlush(r2);

        Registro r3 = new Registro();
        r3.setObjetivo(o3);
        r3.setFechaRegistro(Timestamp.valueOf(LocalDateTime.parse("2026-01-16T08:00:00")));
        r3.setQuantity(4.0f);
        registroRepository.saveAndFlush(r3);

        Registro r4 = new Registro();
        r4.setObjetivo(o1);
        r4.setFechaRegistro(Timestamp.valueOf(LocalDateTime.parse("2026-01-16T12:00:00")));
        r4.setQuantity(20.0f); // activity on another day should not complete day 16 objective count
        registroRepository.saveAndFlush(r4);

        Registro rb = new Registro();
        rb.setObjetivo(ob);
        rb.setFechaRegistro(Timestamp.valueOf(LocalDateTime.parse("2026-01-15T10:00:00")));
        rb.setQuantity(5.0f);
        registroRepository.saveAndFlush(rb);

        String dailyResp = mockMvc.perform(get("/stats/daily?fecha=2026-01-15")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode daily = objectMapper.readTree(dailyResp);
        assertThat(daily.get("objetivosProgramados").asInt()).isEqualTo(2);
        assertThat(daily.get("objetivosCompletados").asInt()).isEqualTo(1);
        assertThat(daily.get("objetivosPendientes").asInt()).isEqualTo(1);
        assertThat(daily.get("registrosDelDia").asInt()).isEqualTo(2);

        String summaryResp = mockMvc.perform(get("/stats/summary?from=2026-01-15&to=2026-01-16")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode summary = objectMapper.readTree(summaryResp);
        assertThat(summary.get("objetivosProgramados").asInt()).isEqualTo(3);
        assertThat(summary.get("objetivosCompletados").asInt()).isEqualTo(2);
        assertThat(summary.get("diasConAlMenosUnObjetivoCompletado").asInt()).isEqualTo(2);
        assertThat(summary.get("bestDayByCompletionRate").asText()).isEqualTo("2026-01-16");

        String trendResp = mockMvc.perform(get("/stats/trend/completion?from=2026-01-15&to=2026-01-16&bucket=day")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode trend = objectMapper.readTree(trendResp);
        assertThat(trend.get("points").size()).isEqualTo(2);
        assertThat(trend.get("points").get(0).get("scheduled").asInt()).isEqualTo(2);
        assertThat(trend.get("points").get(0).get("completed").asInt()).isEqualTo(1);

        String metasResp = mockMvc.perform(get("/stats/metas/performance?from=2026-01-15&to=2026-01-16")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode metas = objectMapper.readTree(metasResp).get("metas");
        assertThat(metas.size()).isEqualTo(2);
        assertThat(metas.get(0).get("nombre").asText()).isEqualTo("Meta A2");

        String objetivosResp = mockMvc.perform(get("/stats/objetivos/performance?from=2026-01-15&to=2026-01-16&sort=completionRate&limit=10")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode objetivos = objectMapper.readTree(objetivosResp).get("objetivos");
        assertThat(objetivos.size()).isEqualTo(3);
        assertThat(objetivos.get(0).get("completionRate").asDouble()).isEqualTo(1.0);

        String streakResp = mockMvc.perform(get("/stats/streak")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode streak = objectMapper.readTree(streakResp);
        assertThat(streak.get("currentStreak").asInt()).isEqualTo(4);
        assertThat(streak.get("lastStreakDay").asText()).isEqualTo("2026-01-16");

        String calendarResp = mockMvc.perform(get("/stats/calendar?month=2026-01")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode calendar = objectMapper.readTree(calendarResp);
        JsonNode day15 = calendar.get("days").get(14);
        JsonNode day16 = calendar.get("days").get(15);
        assertThat(day15.get("scheduled").asInt()).isEqualTo(2);
        assertThat(day15.get("completed").asInt()).isEqualTo(1);
        assertThat(day16.get("scheduled").asInt()).isEqualTo(1);
        assertThat(day16.get("completed").asInt()).isEqualTo(1);

        // user scoping: user B sees only their own data
        String dailyRespUserB = mockMvc.perform(get("/stats/daily?fecha=2026-01-15")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode dailyB = objectMapper.readTree(dailyRespUserB);
        assertThat(dailyB.get("objetivosProgramados").asInt()).isEqualTo(1);
        assertThat(dailyB.get("objetivosCompletados").asInt()).isEqualTo(1);
    }

    @Test
    void statsEndpoints_requireAuthentication() throws Exception {
        mockMvc.perform(get("/stats/daily?fecha=2026-01-15"))
                .andExpect(status().isUnauthorized());
    }
}

