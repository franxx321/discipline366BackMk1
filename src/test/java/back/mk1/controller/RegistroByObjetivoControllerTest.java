package back.mk1.controller;

import com.fasterxml.jackson.databind.JsonNode;
import back.mk1.TestBase;
import back.mk1.dto.RegistroDto;
import back.mk1.dto.ObjetivoDto;
import back.mk1.domain.Meta;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class RegistroByObjetivoControllerTest extends TestBase {

    @Test
    void byObjetivo_returnsOwnedRegistros_and_forbiddenForOtherUsers() throws Exception {
        String tokenA = registerAndLogin("reg_user_a");
        String tokenB = registerAndLogin("reg_user_b");

        Meta m = new Meta();
        m.setNombre("Meta R");

        String createMetaResp = mockMvc.perform(post("/metas")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(m)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode metaNode = objectMapper.readTree(createMetaResp);
        Long metaId = metaNode.get("id").asLong();

        ObjetivoDto odto = new ObjetivoDto();
        odto.setNombre("Obj R");
        odto.setMetaId(metaId);
        odto.setStreakDeadline("2026-01-01 00:00:00");

        String createObjResp = mockMvc.perform(post("/objetivos")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(odto)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode objNode = objectMapper.readTree(createObjResp);
        Long objId = objNode.get("id").asLong();

        // create registro under the objetivo
        RegistroDto rdto = new RegistroDto();
        rdto.setFechaRegistro("2026-01-01 00:00:00");
        rdto.setObjetivoId(objId);

        mockMvc.perform(post("/registros")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rdto)))
                .andExpect(status().isOk());

        // user A should get registros
        String regs = mockMvc.perform(get("/registros/objetivo/" + objId)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(regs).isNotEmpty();

        // user B forbidden
        mockMvc.perform(get("/registros/objetivo/" + objId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());
    }
}

