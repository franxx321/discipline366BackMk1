package back.mk1.controller;

import com.fasterxml.jackson.databind.JsonNode;
import back.mk1.TestBase;
import back.mk1.dto.ObjetivoDto;
import back.mk1.domain.Meta;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class ObjetivoLightControllerTest extends TestBase {

    @Test
    void byMetaLight_returnsOwnedObjetivos_and_forbiddenForOtherUsers() throws Exception {
        String tokenA = registerAndLogin("obj_user_a");
        String tokenB = registerAndLogin("obj_user_b");

        Meta m = new Meta();
        m.setNombre("Meta A");

        String createMetaResp = mockMvc.perform(post("/metas")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(m)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode metaNode = objectMapper.readTree(createMetaResp);
        Long metaId = metaNode.get("id").asLong();

        // create objetivo under meta A as user A
        ObjetivoDto odto = new ObjetivoDto();
        odto.setNombre("Obj 1");
        odto.setUnit("km");
        odto.setMetaId(metaId);
        odto.setStreakDeadline("2026-01-01 00:00:00");
        String createObjResp = mockMvc.perform(post("/objetivos")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(odto)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        // user A should see the light objetivos
        String listA = mockMvc.perform(get("/objetivos/meta/" + metaId + "/light")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode lightArray = objectMapper.readTree(listA);
        assertThat(lightArray.isArray()).isTrue();
        assertThat(lightArray.size()).isEqualTo(1);
        assertThat(lightArray.get(0).get("id").asLong()).isPositive();
        assertThat(lightArray.get(0).get("deadline").asText()).contains("2026-01-01 00:00:00");
        assertThat(lightArray.get(0).get("unit").asText()).isEqualTo("km");

        // user B should be forbidden
        mockMvc.perform(get("/objetivos/meta/" + metaId + "/light")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());
    }
}

