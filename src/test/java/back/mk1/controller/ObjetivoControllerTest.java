package back.mk1.controller;

import com.fasterxml.jackson.databind.JsonNode;
import back.mk1.TestBase;
import back.mk1.domain.Meta;
import back.mk1.dto.ObjetivoDto;
import back.mk1.dto.RegistroDto;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class ObjetivoControllerTest extends TestBase {

    @Test
    void createRunningObjetivo() throws Exception {
        String token = registerAndLogin("obj_user_1");

        // create a running objective using polymorphic "type" field
        String payload = "{\"type\":\"running\",\"nombre\":\"Run 5k\",\"unit\":\"km\",\"categoria\":\"cardio\",\"targetDistance\":5000}";

        String createResp = mockMvc.perform(post("/objetivos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode node = objectMapper.readTree(createResp);
        assertThat(node.get("nombre").asText()).isEqualTo("Run 5k");
        assertThat(node.get("unit").asText()).isEqualTo("km");

        String list = mockMvc.perform(get("/objetivos")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(list).contains("Run 5k");

        // extract id, update the objetivo
        Long id = node.get("id").asLong();
        String updatePayload = "{\"type\":\"running\",\"nombre\":\"Run 10k\",\"unit\":\"m\",\"categoria\":\"cardio\",\"targetDistance\":10000}";

        String updResp = mockMvc.perform(put("/objetivos/{id}", id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode updNode = objectMapper.readTree(updResp);
        assertThat(updNode.get("nombre").asText()).isEqualTo("Run 10k");
        assertThat(updNode.get("unit").asText()).isEqualTo("m");

        // delete and ensure it's gone
        mockMvc.perform(delete("/objetivos/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        // get by id should return 404
        mockMvc.perform(get("/objetivos/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void byDay_returnsOnlyCurrentUserObjectives_and_includesRegisterWhenExists() throws Exception {
        String tokenA = registerAndLogin("obj_day_user_a");
        String tokenB = registerAndLogin("obj_day_user_b");

        Meta metaA = new Meta();
        metaA.setNombre("Meta Day A");
        String metaAResp = mockMvc.perform(post("/metas")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(metaA)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Long metaAId = objectMapper.readTree(metaAResp).get("id").asLong();

        Meta metaB = new Meta();
        metaB.setNombre("Meta Day B");
        String metaBResp = mockMvc.perform(post("/metas")
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(metaB)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Long metaBId = objectMapper.readTree(metaBResp).get("id").asLong();

        ObjetivoDto aWithRegister = new ObjetivoDto();
        aWithRegister.setNombre("A with register");
        aWithRegister.setUnit("hours");
        aWithRegister.setMetaId(metaAId);
        aWithRegister.setDeadline("2026-01-15 00:00:00");
        String objAWithRegisterResp = mockMvc.perform(post("/objetivos")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(aWithRegister)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Long objAWithRegisterId = objectMapper.readTree(objAWithRegisterResp).get("id").asLong();

        ObjetivoDto aWithoutRegister = new ObjetivoDto();
        aWithoutRegister.setNombre("A without register");
        aWithoutRegister.setUnit("liters");
        aWithoutRegister.setMetaId(metaAId);
        aWithoutRegister.setDeadline("2026-01-15 00:00:00");
        mockMvc.perform(post("/objetivos")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(aWithoutRegister)))
                .andExpect(status().isOk());

        ObjetivoDto bObjective = new ObjetivoDto();
        bObjective.setNombre("B objective");
        bObjective.setUnit("kg");
        bObjective.setMetaId(metaBId);
        bObjective.setDeadline("2026-01-15 00:00:00");
        mockMvc.perform(post("/objetivos")
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bObjective)))
                .andExpect(status().isOk());

        ObjetivoDto aOtherDay = new ObjetivoDto();
        aOtherDay.setNombre("A other day");
        aOtherDay.setUnit("reps");
        aOtherDay.setMetaId(metaAId);
        aOtherDay.setDeadline("2026-01-16 00:00:00");
        mockMvc.perform(post("/objetivos")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(aOtherDay)))
                .andExpect(status().isOk());

        RegistroDto registro = new RegistroDto();
        registro.setObjetivoId(objAWithRegisterId);
        registro.setFechaRegistro("2026-01-15 09:00:00");
        registro.setQuantity(12.5f);
        mockMvc.perform(post("/registros")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registro)))
                .andExpect(status().isOk());

        String response = mockMvc.perform(get("/objetivos/dia?fecha=2026-01-15")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode array = objectMapper.readTree(response);
        assertThat(array.isArray()).isTrue();
        assertThat(array.size()).isEqualTo(2);

        JsonNode withRegisterNode = null;
        JsonNode withoutRegisterNode = null;
        for (JsonNode node : array) {
            if ("A with register".equals(node.get("nombre").asText())) withRegisterNode = node;
            if ("A without register".equals(node.get("nombre").asText())) withoutRegisterNode = node;
            assertThat(node.get("metaId").asLong()).isEqualTo(metaAId);
            assertThat(node.get("deadline").asText()).contains("2026-01-15");
        }

        assertThat(withRegisterNode).isNotNull();
        assertThat(withRegisterNode.get("unit").asText()).isEqualTo("hours");
        assertThat(withRegisterNode.get("registro").get("objetivoId").asLong()).isEqualTo(objAWithRegisterId);
        assertThat(withRegisterNode.get("registro").get("fechaRegistro").asText()).contains("2026-01-15 09:00:00");

        assertThat(withoutRegisterNode).isNotNull();
        assertThat(withoutRegisterNode.get("unit").asText()).isEqualTo("liters");
        assertThat(withoutRegisterNode.get("registro").isNull()).isTrue();
    }
}

