package back.mk1.controller;

import com.fasterxml.jackson.databind.JsonNode;
import back.mk1.TestBase;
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
        String payload = "{\"type\":\"running\",\"nombre\":\"Run 5k\",\"categoria\":\"cardio\",\"targetDistance\":5000}";

        String createResp = mockMvc.perform(post("/objetivos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode node = objectMapper.readTree(createResp);
        assertThat(node.get("nombre").asText()).isEqualTo("Run 5k");

        String list = mockMvc.perform(get("/objetivos")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(list).contains("Run 5k");

        // extract id, update the objetivo
        Long id = node.get("id").asLong();
        String updatePayload = "{\"type\":\"running\",\"nombre\":\"Run 10k\",\"categoria\":\"cardio\",\"targetDistance\":10000}";

        String updResp = mockMvc.perform(put("/objetivos/{id}", id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode updNode = objectMapper.readTree(updResp);
        assertThat(updNode.get("nombre").asText()).isEqualTo("Run 10k");

        // delete and ensure it's gone
        mockMvc.perform(delete("/objetivos/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        // get by id should return 404
        mockMvc.perform(get("/objetivos/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }
}

