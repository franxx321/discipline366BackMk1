package back.mk1.controller;

import com.fasterxml.jackson.databind.JsonNode;
import back.mk1.TestBase;
import back.mk1.domain.Premio;
import back.mk1.domain.Usuario;
import back.mk1.repository.PremioRepository;
import back.mk1.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.ArrayList;

public class UsuarioExtrasControllerTest extends TestBase {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PremioRepository premioRepository;

    @Test
    void premiosForUsuario_returnsPremios() throws Exception {
        String token = registerAndLogin("test_prem_user");

        Usuario u = new Usuario();
        u.setUsername("prem_u1");
        u.setPwd("p");
        u.setRacha(5);
        u = usuarioRepository.save(u);

        Premio p = new Premio();
        p.setNombre("PREM_ONE");
        p.setDescripcion("desc");
        p.setRachaRequerida(3);
        p = premioRepository.save(p);

        // associate premio with usuario
        u.setPremios(new ArrayList<>(List.of(p)));
        usuarioRepository.save(u);

        String resp = mockMvc.perform(get("/usuarios/" + u.getId() + "/premios")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode node = objectMapper.readTree(resp);
        assertThat(node.isArray()).isTrue();
        assertThat(node.size()).isEqualTo(1);
        assertThat(node.get(0).get("nombre").asText()).isEqualTo("PREM_ONE");
    }

    @Test
    void usersSortedByStreak_returnsAllSortedDesc() throws Exception {
        String token = registerAndLogin("sort_user_all");

        Usuario a = new Usuario(); a.setUsername("u_low"); a.setPwd("p"); a.setRacha(1); usuarioRepository.save(a);
        Usuario b = new Usuario(); b.setUsername("u_high"); b.setPwd("p"); b.setRacha(10); usuarioRepository.save(b);
        Usuario c = new Usuario(); c.setUsername("u_mid"); c.setPwd("p"); c.setRacha(5); usuarioRepository.save(c);

        String resp = mockMvc.perform(get("/usuarios/sorted-by-streak")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode arr = objectMapper.readTree(resp);
        assertThat(arr.isArray()).isTrue();
        // first should be u_high, then u_mid, then u_low (at least these usernames present in order)
        assertThat(arr.get(0).get("username").asText()).isEqualTo("u_high");
        assertThat(arr.get(1).get("username").asText()).isEqualTo("u_mid");
        // u_low may be not immediately after if other users exist, but ensure u_low appears later
        boolean containsLow = false;
        for (JsonNode n : arr) if (n.get("username").asText().equals("u_low")) containsLow = true;
        assertThat(containsLow).isTrue();
    }

    @Test
    void usersSortedByStreakPaged_returnsPage() throws Exception {
        String token = registerAndLogin("sort_user_paged");

        // create 5 users with descending racha values
        usuarioRepository.save(new Usuario(null, null, null, "u1", "p", null, null, null, 100, null));
        usuarioRepository.save(new Usuario(null, null, null, "u2", "p", null, null, null, 80, null));
        usuarioRepository.save(new Usuario(null, null, null, "u3", "p", null, null, null, 60, null));
        usuarioRepository.save(new Usuario(null, null, null, "u4", "p", null, null, null, 40, null));
        usuarioRepository.save(new Usuario(null, null, null, "u5", "p", null, null, null, 20, null));

        String resp = mockMvc.perform(get("/usuarios/sorted-by-streak/parted?page=0&size=2")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode page = objectMapper.readTree(resp);
        JsonNode content = page.get("content");
        assertThat(content.isArray()).isTrue();
        assertThat(content.size()).isEqualTo(2);
        assertThat(content.get(0).get("username").asText()).isEqualTo("u1");
        assertThat(content.get(1).get("username").asText()).isEqualTo("u2");
    }
}

