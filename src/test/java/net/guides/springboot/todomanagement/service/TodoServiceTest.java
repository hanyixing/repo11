package net.guides.springboot.todomanagement.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import net.guides.springboot.todomanagement.model.Todo;
import net.guides.springboot.todomanagement.repository.TodoRepository;

@ExtendWith(MockitoExtension.class)
public class TodoServiceTest {

	@Mock
	private TodoRepository todoRepository;

	@InjectMocks
	private TodoService todoService;

	private Todo testTodo;
	private Date testDate;

	@BeforeEach
	public void setUp() {
		testDate = new Date();
		testTodo = new Todo("testuser", "Test Description 12345", testDate, false);
		testTodo.setId(1L);
	}

	@Test
	public void testGetTodosByUser() {
		List<Todo> todos = Arrays.asList(testTodo);
		when(todoRepository.findByUserName("testuser")).thenReturn(todos);

		List<Todo> result = todoService.getTodosByUser("testuser");

		assertNotNull(result);
		assertEquals(1, result.size());
		assertEquals("testuser", result.get(0).getUserName());
		verify(todoRepository).findByUserName("testuser");
	}

	@Test
	public void testGetTodosByUserEmpty() {
		when(todoRepository.findByUserName("unknown")).thenReturn(Arrays.asList());

		List<Todo> result = todoService.getTodosByUser("unknown");

		assertNotNull(result);
		assertTrue(result.isEmpty());
		verify(todoRepository).findByUserName("unknown");
	}

	@Test
	public void testGetTodoById() {
		when(todoRepository.findById(1L)).thenReturn(Optional.of(testTodo));

		Optional<Todo> result = todoService.getTodoById(1L);

		assertTrue(result.isPresent());
		assertEquals(1L, result.get().getId());
		assertEquals("Test Description 12345", result.get().getDescription());
		verify(todoRepository).findById(1L);
	}

	@Test
	public void testGetTodoByIdNotFound() {
		when(todoRepository.findById(999L)).thenReturn(Optional.empty());

		Optional<Todo> result = todoService.getTodoById(999L);

		assertFalse(result.isPresent());
		verify(todoRepository).findById(999L);
	}

	@Test
	public void testUpdateTodo() {
		testTodo.setDescription("Updated Description 12345");
		when(todoRepository.save(testTodo)).thenReturn(testTodo);

		todoService.updateTodo(testTodo);

		verify(todoRepository).save(testTodo);
	}

	@Test
	public void testAddTodo() {
		when(todoRepository.save(any(Todo.class))).thenReturn(testTodo);

		todoService.addTodo("testuser", "New Todo Description 12345", testDate, false);

		verify(todoRepository).save(any(Todo.class));
	}

	@Test
	public void testDeleteTodoExists() {
		when(todoRepository.findById(1L)).thenReturn(Optional.of(testTodo));

		todoService.deleteTodo(1L);

		verify(todoRepository).findById(1L);
		verify(todoRepository).delete(testTodo);
	}

	@Test
	public void testDeleteTodoNotExists() {
		when(todoRepository.findById(999L)).thenReturn(Optional.empty());

		todoService.deleteTodo(999L);

		verify(todoRepository).findById(999L);
		verify(todoRepository, never()).delete(any(Todo.class));
	}

	@Test
	public void testSaveTodo() {
		when(todoRepository.save(testTodo)).thenReturn(testTodo);

		todoService.saveTodo(testTodo);

		verify(todoRepository).save(testTodo);
	}
}
