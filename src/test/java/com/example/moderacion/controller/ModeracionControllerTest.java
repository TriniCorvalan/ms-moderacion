package com.example.moderacion.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.moderacion.model.Comentario;
import com.example.moderacion.model.EstadoContenido;
import com.example.moderacion.model.Tema;
import com.example.moderacion.security.JwtAuthenticationFilter;
import com.example.moderacion.security.SecurityConfig;
import com.example.moderacion.service.ModeracionService;

@WebMvcTest(controllers = ModeracionController.class,
		excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = {
				SecurityConfig.class,
				JwtAuthenticationFilter.class
		}))
@AutoConfigureMockMvc(addFilters = false)
class ModeracionControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ModeracionService moderacionService;

	@Test
	void listarTemasOk() throws Exception {
		Tema tema = new Tema();
		tema.setId(1L);
		tema.setTitulo("Debate");
		tema.setEstado(EstadoContenido.ACTIVO);
		when(moderacionService.listarTemas(null)).thenReturn(List.of(tema));

		mockMvc.perform(get("/moderacion/temas"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].titulo").value("Debate"));
	}

	@Test
	void listarTemasConEstado() throws Exception {
		when(moderacionService.listarTemas("BANEADO")).thenReturn(List.of());
		mockMvc.perform(get("/moderacion/temas").param("estado", "BANEADO"))
				.andExpect(status().isOk());
	}

	@Test
	void banearTemaOk() throws Exception {
		Tema tema = new Tema();
		tema.setId(1L);
		tema.setEstado(EstadoContenido.BANEADO);
		when(moderacionService.banearTema(1L)).thenReturn(tema);

		mockMvc.perform(put("/moderacion/temas/1/banear"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.estado").value("BANEADO"));
	}

	@Test
	void banearTemaNotFound() throws Exception {
		when(moderacionService.banearTema(99L)).thenThrow(new RuntimeException("Tema no encontrado"));
		mockMvc.perform(put("/moderacion/temas/99/banear")).andExpect(status().isNotFound());
	}

	@Test
	void desbanearTemaOk() throws Exception {
		Tema tema = new Tema();
		tema.setId(1L);
		tema.setEstado(EstadoContenido.ACTIVO);
		when(moderacionService.desbanearTema(1L)).thenReturn(tema);

		mockMvc.perform(put("/moderacion/temas/1/desbanear"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.estado").value("ACTIVO"));
	}

	@Test
	void desbanearTemaNotFound() throws Exception {
		when(moderacionService.desbanearTema(99L)).thenThrow(new RuntimeException("Tema no encontrado"));
		mockMvc.perform(put("/moderacion/temas/99/desbanear")).andExpect(status().isNotFound());
	}

	@Test
	void listarComentariosOk() throws Exception {
		Comentario comentario = new Comentario();
		comentario.setId(2L);
		comentario.setContenido("Hola");
		when(moderacionService.listarComentarios(null)).thenReturn(List.of(comentario));

		mockMvc.perform(get("/moderacion/comentarios"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].contenido").value("Hola"));
	}

	@Test
	void listarComentariosConEstado() throws Exception {
		when(moderacionService.listarComentarios("ACTIVO")).thenReturn(List.of());
		mockMvc.perform(get("/moderacion/comentarios").param("estado", "ACTIVO"))
				.andExpect(status().isOk());
	}

	@Test
	void banearComentarioOk() throws Exception {
		Comentario comentario = new Comentario();
		comentario.setId(2L);
		comentario.setEstado(EstadoContenido.BANEADO);
		when(moderacionService.banearComentario(2L)).thenReturn(comentario);

		mockMvc.perform(put("/moderacion/comentarios/2/banear"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.estado").value("BANEADO"));
	}

	@Test
	void banearComentarioNotFound() throws Exception {
		when(moderacionService.banearComentario(99L)).thenThrow(new RuntimeException("Comentario no encontrado"));
		mockMvc.perform(put("/moderacion/comentarios/99/banear")).andExpect(status().isNotFound());
	}

	@Test
	void desbanearComentarioOk() throws Exception {
		Comentario comentario = new Comentario();
		comentario.setId(2L);
		comentario.setEstado(EstadoContenido.ACTIVO);
		when(moderacionService.desbanearComentario(2L)).thenReturn(comentario);

		mockMvc.perform(put("/moderacion/comentarios/2/desbanear"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.estado").value("ACTIVO"));
	}

	@Test
	void desbanearComentarioNotFound() throws Exception {
		when(moderacionService.desbanearComentario(99L)).thenThrow(new RuntimeException("Comentario no encontrado"));
		mockMvc.perform(put("/moderacion/comentarios/99/desbanear")).andExpect(status().isNotFound());
	}
}
