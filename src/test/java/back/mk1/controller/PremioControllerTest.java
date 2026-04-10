package back.mk1.controller;

import com.fasterxml.jackson.databind.JsonNode;
import back.mk1.TestBase;
import back.mk1.domain.Premio;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class PremioControllerTest extends TestBase {

    @Test
    void createAndGetPremio() throws Exception {
        String token = registerAndLogin("prem_user_1");

        Premio p = new Premio();
        p.setNombre("PREM_TEST");
        p.setDescripcion("Desc");

        String createResp = mockMvc.perform(post("/premios")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(p)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode node = objectMapper.readTree(createResp);
        assertThat(node.get("nombre").asText()).isEqualTo("PREM_TEST");

        String list = mockMvc.perform(get("/premios")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(list).contains("PREM_TEST");
    }
}

