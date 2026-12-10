package com.example.moderacion.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.moderacion.model.Comentario;
import com.example.moderacion.model.EstadoContenido;
import com.example.moderacion.model.Tema;
import com.example.moderacion.repository.ComentarioRepository;
import com.example.moderacion.repository.TemaRepository;

@ExtendWith(MockitoExtension.class)
class ModeracionServiceImplTest {

	@Mock
	private TemaRepository temaRepository;

	@Mock
	private ComentarioRepository comentarioRepository;

	@InjectMocks
	private ModeracionServiceImpl service;

	@Test
	void listarTemasSinEstadoDevuelveTodos() {
		Tema tema = new Tema();
		when(temaRepository.findAllByOrderByFechaCreacionDesc()).thenReturn(List.of(tema));
		assertEquals(1, service.listarTemas(null).size());
		assertEquals(1, service.listarTemas("  ").size());
	}

	@Test
	void listarTemasConEstadoFiltraYNormaliza() {
		Tema tema = new Tema();
		when(temaRepository.findByEstadoOrderByFechaCreacionDesc("BANEADO")).thenReturn(List.of(tema));
		assertEquals(1, service.listarTemas(" baneado ").size());
		verify(temaRepository).findByEstadoOrderByFechaCreacionDesc("BANEADO");
	}

	@Test
	void banearTema_cambiaEstadoABaneado() {
		Tema tema = new Tema();
		tema.setId(1L);
		tema.setEstado(EstadoContenido.ACTIVO);
		when(temaRepository.findById(1L)).thenReturn(Optional.of(tema));
		when(temaRepository.save(any(Tema.class))).thenAnswer(inv -> inv.getArgument(0));

		Tema result = service.banearTema(1L);

		assertEquals(EstadoContenido.BANEADO, result.getEstado());
		verify(temaRepository).save(tema);
	}

	@Test
	void banearTema_inexistente_lanzaError() {
		when(temaRepository.findById(99L)).thenReturn(Optional.empty());
		assertThrows(RuntimeException.class, () -> service.banearTema(99L));
	}

	@Test
	void desbanearTema_cambiaEstadoAActivo() {
		Tema tema = new Tema();
		tema.setId(1L);
		tema.setEstado(EstadoContenido.BANEADO);
		when(temaRepository.findById(1L)).thenReturn(Optional.of(tema));
		when(temaRepository.save(any(Tema.class))).thenAnswer(inv -> inv.getArgument(0));

		Tema result = service.desbanearTema(1L);

		assertEquals(EstadoContenido.ACTIVO, result.getEstado());
		verify(temaRepository).save(tema);
	}

	@Test
	void desbanearTema_inexistente_lanzaError() {
		when(temaRepository.findById(99L)).thenReturn(Optional.empty());
		assertThrows(RuntimeException.class, () -> service.desbanearTema(99L));
	}

	@Test
	void listarComentariosSinEstadoDevuelveTodos() {
		Comentario comentario = new Comentario();
		when(comentarioRepository.findAllByOrderByFechaCreacionDesc()).thenReturn(List.of(comentario));
		assertEquals(1, service.listarComentarios(null).size());
		assertEquals(1, service.listarComentarios("").size());
	}

	@Test
	void listarComentariosConEstadoFiltraYNormaliza() {
		Comentario comentario = new Comentario();
		when(comentarioRepository.findByEstadoOrderByFechaCreacionDesc("ACTIVO")).thenReturn(List.of(comentario));
		assertEquals(1, service.listarComentarios("activo").size());
		verify(comentarioRepository).findByEstadoOrderByFechaCreacionDesc("ACTIVO");
	}

	@Test
	void banearComentario_cambiaEstadoABaneado() {
		Comentario comentario = new Comentario();
		comentario.setId(5L);
		comentario.setEstado(EstadoContenido.ACTIVO);
		when(comentarioRepository.findById(5L)).thenReturn(Optional.of(comentario));
		when(comentarioRepository.save(any(Comentario.class))).thenAnswer(inv -> inv.getArgument(0));

		Comentario result = service.banearComentario(5L);

		assertEquals(EstadoContenido.BANEADO, result.getEstado());
		verify(comentarioRepository).save(comentario);
	}

	@Test
	void banearComentario_inexistente_lanzaError() {
		when(comentarioRepository.findById(99L)).thenReturn(Optional.empty());
		assertThrows(RuntimeException.class, () -> service.banearComentario(99L));
	}

	@Test
	void desbanearComentario_cambiaEstadoAActivo() {
		Comentario comentario = new Comentario();
		comentario.setId(5L);
		comentario.setEstado(EstadoContenido.BANEADO);
		when(comentarioRepository.findById(5L)).thenReturn(Optional.of(comentario));
		when(comentarioRepository.save(any(Comentario.class))).thenAnswer(inv -> inv.getArgument(0));

		Comentario result = service.desbanearComentario(5L);

		assertEquals(EstadoContenido.ACTIVO, result.getEstado());
		verify(comentarioRepository).save(comentario);
	}

	@Test
	void desbanearComentario_inexistente_lanzaError() {
		when(comentarioRepository.findById(99L)).thenReturn(Optional.empty());
		assertThrows(RuntimeException.class, () -> service.desbanearComentario(99L));
	}
}
