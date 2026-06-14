package net.guides.springboot.todomanagement.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import net.guides.springboot.todomanagement.model.Todo;
import net.guides.springboot.todomanagement.repository.TodoRepository;

/**
 * Unit tests for {@link TodoService} using JUnit 5 and Mockito.
 * The repository is mocked so these tests exercise service logic only,
 * with no database involvement.
 */
@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

	@Mock
	private TodoRepository todoRepository;

	@InjectMocks
	private TodoService todoService;

	@Test
	void getTodosByUser_returnsRepositoryResult() {
		List<Todo> todos = Arrays.asList(new Todo("admin", "Learn Spring", new Date(), false));
		when(todoRepository.findByUserName("admin")).thenReturn(todos);

		List<Todo> result = todoService.getTodosByUser("admin");

		assertThat(result).isEqualTo(todos);
		verify(todoRepository).findByUserName("admin");
	}

	@Test
	void getTodoById_returnsTodo() {
		Todo todo = new Todo("admin", "Learn Spring Boot", new Date(), false);
		when(todoRepository.findById(1L)).thenReturn(Optional.of(todo));

		Optional<Todo> result = todoService.getTodoById(1L);

		assertThat(result).isPresent().contains(todo);
		verify(todoRepository).findById(1L);
	}

	@Test
	void updateTodo_savesTodo() {
		Todo todo = new Todo("admin", "Update something", new Date(), false);

		todoService.updateTodo(todo);

		verify(todoRepository).save(todo);
	}

	@Test
	void saveTodo_savesTodo() {
		Todo todo = new Todo("admin", "Save something", new Date(), false);

		todoService.saveTodo(todo);

		verify(todoRepository).save(todo);
	}

	@Test
	void addTodo_buildsAndSavesTodo() {
		Date target = new Date();

		todoService.addTodo("admin", "Buy groceries", target, false);

		ArgumentCaptor<Todo> captor = ArgumentCaptor.forClass(Todo.class);
		verify(todoRepository).save(captor.capture());
		Todo saved = captor.getValue();
		assertThat(saved.getUserName()).isEqualTo("admin");
		assertThat(saved.getDescription()).isEqualTo("Buy groceries");
		assertThat(saved.getTargetDate()).isEqualTo(target);
	}

	@Test
	void deleteTodo_whenPresent_deletesTodo() {
		Todo todo = new Todo("admin", "Delete me please", new Date(), false);
		when(todoRepository.findById(1L)).thenReturn(Optional.of(todo));

		todoService.deleteTodo(1L);

		verify(todoRepository).findById(1L);
		verify(todoRepository).delete(todo);
	}

	@Test
	void deleteTodo_whenAbsent_doesNotDelete() {
		when(todoRepository.findById(99L)).thenReturn(Optional.empty());

		todoService.deleteTodo(99L);

		verify(todoRepository).findById(99L);
		verify(todoRepository, never()).delete(any(Todo.class));
	}
}
