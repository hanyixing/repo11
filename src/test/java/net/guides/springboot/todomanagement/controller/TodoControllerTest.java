package net.guides.springboot.todomanagement.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.Arrays;
import java.util.Date;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import net.guides.springboot.todomanagement.model.Todo;
import net.guides.springboot.todomanagement.security.SecurityConfiguration;
import net.guides.springboot.todomanagement.service.ITodoService;

/**
 * Web-layer slice tests for {@link TodoController}.
 *
 * Loads only the MVC infrastructure plus the real {@link SecurityConfiguration}
 * (imported explicitly, since {@code @WebMvcTest} does not scan {@code @Configuration}
 * classes). The service layer is mocked with {@code @MockBean}.
 */
@ExtendWith(SpringExtension.class)
@WebMvcTest(TodoController.class)
@Import(SecurityConfiguration.class)
class TodoControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private ITodoService todoService;

	@Test
	@WithMockUser(username = "admin")
	void showTodos_returnsListView() throws Exception {
		when(todoService.getTodosByUser("admin"))
				.thenReturn(Arrays.asList(new Todo("admin", "Learn Spring", new Date(), false)));

		mockMvc.perform(get("/list-todos"))
				.andExpect(status().isOk())
				.andExpect(view().name("list-todos"))
				.andExpect(model().attributeExists("todos"));

		verify(todoService).getTodosByUser("admin");
	}

	@Test
	@WithMockUser(username = "admin")
	void showAddTodoPage_returnsTodoView() throws Exception {
		mockMvc.perform(get("/add-todo"))
				.andExpect(status().isOk())
				.andExpect(view().name("todo"))
				.andExpect(model().attributeExists("todo"));
	}

	@Test
	@WithMockUser(username = "admin")
	void addTodo_validInput_redirectsToList() throws Exception {
		mockMvc.perform(post("/add-todo")
				.param("description", "Buy groceries today")
				.param("targetDate", "15/06/2026"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/list-todos"));

		verify(todoService).saveTodo(any(Todo.class));
	}

	@Test
	@WithMockUser(username = "admin")
	void addTodo_invalidInput_returnsTodoView() throws Exception {
		mockMvc.perform(post("/add-todo")
				.param("description", "short")
				.param("targetDate", "15/06/2026"))
				.andExpect(status().isOk())
				.andExpect(view().name("todo"));

		verify(todoService, never()).saveTodo(any(Todo.class));
	}

	@Test
	@WithMockUser(username = "admin")
	void showUpdateTodoPage_returnsTodoView() throws Exception {
		when(todoService.getTodoById(1L))
				.thenReturn(Optional.of(new Todo("admin", "Existing todo item", new Date(), false)));

		mockMvc.perform(get("/update-todo").param("id", "1"))
				.andExpect(status().isOk())
				.andExpect(view().name("todo"))
				.andExpect(model().attributeExists("todo"));

		verify(todoService).getTodoById(1L);
	}

	@Test
	@WithMockUser(username = "admin")
	void updateTodo_validInput_redirectsToList() throws Exception {
		mockMvc.perform(post("/update-todo")
				.param("id", "1")
				.param("description", "Updated description text")
				.param("targetDate", "15/06/2026"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/list-todos"));

		verify(todoService).updateTodo(any(Todo.class));
	}

	@Test
	@WithMockUser(username = "admin")
	void updateTodo_invalidInput_returnsTodoView() throws Exception {
		mockMvc.perform(post("/update-todo")
				.param("id", "1")
				.param("description", "bad")
				.param("targetDate", "15/06/2026"))
				.andExpect(status().isOk())
				.andExpect(view().name("todo"));

		verify(todoService, never()).updateTodo(any(Todo.class));
	}

	@Test
	@WithMockUser(username = "admin")
	void deleteTodo_redirectsToList() throws Exception {
		mockMvc.perform(get("/delete-todo").param("id", "1"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/list-todos"));

		verify(todoService).deleteTodo(1L);
	}
}
