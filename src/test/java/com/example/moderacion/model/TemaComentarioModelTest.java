package com.example.moderacion.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class TemaComentarioModelTest {

	@Test
	void temaGettersSettersAndLombokData() {
		LocalDateTime ahora = LocalDateTime.of(2026, 3, 10, 12, 0);
		Tema tema = new Tema();
		tema.setId(1L);
		tema.setTitulo("Titulo");
		tema.setContenido("Contenido");
		tema.setUsuarioId(2L);
		tema.setCategoriaId(3L);
		tema.setEstado(EstadoContenido.BANEADO);
		tema.setFechaCreacion(ahora);

		assertEquals(1L, tema.getId());
		assertEquals("Titulo", tema.getTitulo());
		assertEquals("Contenido", tema.getContenido());
		assertEquals(2L, tema.getUsuarioId());
		assertEquals(3L, tema.getCategoriaId());
		assertEquals(EstadoContenido.BANEADO, tema.getEstado());
		assertEquals(ahora, tema.getFechaCreacion());
		assertNotNull(tema.toString());
		assertEquals(tema, tema);
		assertEquals(tema.hashCode(), tema.hashCode());

		Tema mismo = new Tema();
		mismo.setId(1L);
		mismo.setTitulo("Titulo");
		mismo.setContenido("Contenido");
		mismo.setUsuarioId(2L);
		mismo.setCategoriaId(3L);
		mismo.setEstado(EstadoContenido.BANEADO);
		mismo.setFechaCreacion(ahora);
		assertEquals(tema, mismo);
		assertEquals(tema.hashCode(), mismo.hashCode());

		Tema distinto = new Tema();
		distinto.setId(9L);
		assertNotEquals(tema, distinto);
		assertNotEquals(tema, null);
		assertNotEquals(tema, "x");
	}

	@Test
	void comentarioGettersSettersAndLombokData() {
		LocalDateTime ahora = LocalDateTime.of(2026, 3, 10, 12, 0);
		Comentario comentario = new Comentario();
		comentario.setId(5L);
		comentario.setContenido("Hola");
		comentario.setTemaId(1L);
		comentario.setUsuarioId(2L);
		comentario.setEstado(EstadoContenido.ACTIVO);
		comentario.setFechaCreacion(ahora);

		assertEquals(5L, comentario.getId());
		assertEquals("Hola", comentario.getContenido());
		assertEquals(1L, comentario.getTemaId());
		assertEquals(2L, comentario.getUsuarioId());
		assertEquals(EstadoContenido.ACTIVO, comentario.getEstado());
		assertEquals(ahora, comentario.getFechaCreacion());
		assertTrue(comentario.toString().contains("Hola"));
		assertEquals(comentario, comentario);

		Comentario mismo = new Comentario();
		mismo.setId(5L);
		mismo.setContenido("Hola");
		mismo.setTemaId(1L);
		mismo.setUsuarioId(2L);
		mismo.setEstado(EstadoContenido.ACTIVO);
		mismo.setFechaCreacion(ahora);
		assertEquals(comentario, mismo);
		assertEquals(comentario.hashCode(), mismo.hashCode());

		Comentario distinto = new Comentario();
		distinto.setId(8L);
		assertNotEquals(comentario, distinto);
		assertNotEquals(comentario, null);
		assertNotEquals(comentario, "x");
	}

	@Test
	void defaultsActivoYFecha() {
		Tema tema = new Tema();
		Comentario comentario = new Comentario();
		assertEquals(EstadoContenido.ACTIVO, tema.getEstado());
		assertEquals(EstadoContenido.ACTIVO, comentario.getEstado());
		assertNotNull(tema.getFechaCreacion());
		assertNotNull(comentario.getFechaCreacion());
	}
}
