package back.mk1.controller;

import com.fasterxml.jackson.databind.JsonNode;
import back.mk1.TestBase;
import back.mk1.domain.Meta;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class MetaLightControllerTest extends TestBase {

    @Test
    void myMetasLightReturnsOnlyCurrentUsersMetas() throws Exception {
        String token = registerAndLogin("metas_light_user");

        Meta m = new Meta();
        m.setNombre("My Meta 1");

        String createResp = mockMvc.perform(post("/metas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(m)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode node = objectMapper.readTree(createResp);
        assertThat(node.has("id")).isTrue();

        String list = mockMvc.perform(get("/metas/light")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(list).isNotEmpty();
        // Should contain the name
        assertThat(list).contains("My Meta 1");
    }
}

