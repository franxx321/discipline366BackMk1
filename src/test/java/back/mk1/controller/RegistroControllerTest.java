package back.mk1.controller;

import com.fasterxml.jackson.databind.JsonNode;
import back.mk1.TestBase;
import back.mk1.domain.Registro;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class RegistroControllerTest extends TestBase {

    @Test
    void createAndGetRegistro() throws Exception {
        String token = registerAndLogin("reg_user_1");

        Registro r = new Registro();
        r.setWeight(70.5f);
        r.setDistance(5.0f);
        r.setTime(3600L);
        r.setReps(0);
        r.setSeries(0);

        String createResp = mockMvc.perform(post("/registros")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(r)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode node = objectMapper.readTree(createResp);
        assertThat(node.get("weight").asDouble()).isEqualTo(70.5);

        String list = mockMvc.perform(get("/registros")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(list).contains("70.5");
    }
}

