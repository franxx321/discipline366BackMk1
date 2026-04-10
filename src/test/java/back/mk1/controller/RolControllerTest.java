package back.mk1.controller;

import com.fasterxml.jackson.databind.JsonNode;
import back.mk1.TestBase;
import back.mk1.domain.Rol;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class RolControllerTest extends TestBase {

    @Test
    void createAndGetRole() throws Exception {
        String token = registerAndLogin("rol_user_1");

        Rol r = new Rol();
        r.setNombre("ROLE_TEST");

        String createResp = mockMvc.perform(post("/roles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(r)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode node = objectMapper.readTree(createResp);
        assertThat(node.get("nombre").asText()).isEqualTo("ROLE_TEST");

        String list = mockMvc.perform(get("/roles")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(list).contains("ROLE_TEST");
    }
}

