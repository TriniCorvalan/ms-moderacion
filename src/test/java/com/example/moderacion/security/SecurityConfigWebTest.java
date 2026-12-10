package com.example.moderacion.security;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.moderacion.controller.HealthController;
import com.example.moderacion.controller.ModeracionController;
import com.example.moderacion.model.Tema;
import com.example.moderacion.service.ModeracionService;

@WebMvcTest(controllers = { ModeracionController.class, HealthController.class })
@Import({ SecurityConfig.class, JwtService.class, JwtAuthenticationFilter.class })
@TestPropertySource(properties = {
		"jwt.secret=ForoJwtSecretKey2026DuocFullstackIIIExp1Semana2Segura"
})
class SecurityConfigWebTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ModeracionService moderacionService;

	@Test
	void healthIsPublic() throws Exception {
		mockMvc.perform(get("/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"));
	}

	@Test
	void moderacionRequiresAuth() throws Exception {
		mockMvc.perform(get("/moderacion/temas"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.error").exists());
	}

	@Test
	void moderacionForbiddenForUsuario() throws Exception {
		mockMvc.perform(get("/moderacion/temas").with(user("juan").roles("USUARIO")))
				.andExpect(status().isForbidden());
	}

	@Test
	void moderacionAllowedForAdmin() throws Exception {
		Tema tema = new Tema();
		tema.setId(1L);
		tema.setTitulo("T");
		when(moderacionService.listarTemas(null)).thenReturn(List.of(tema));

		mockMvc.perform(get("/moderacion/temas").with(user("admin").roles("ADMIN")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].titulo").value("T"));
	}

	@Test
	void banearRequiresAdmin() throws Exception {
		Tema tema = new Tema();
		tema.setId(1L);
		when(moderacionService.banearTema(1L)).thenReturn(tema);

		mockMvc.perform(put("/moderacion/temas/1/banear").with(user("admin").roles("ADMIN")))
				.andExpect(status().isOk());
	}

	@Test
	void optionsIsPermitted() throws Exception {
		mockMvc.perform(options("/moderacion/temas")).andExpect(status().isOk());
	}
}
