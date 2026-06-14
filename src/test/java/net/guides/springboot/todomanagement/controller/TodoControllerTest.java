package net.guides.springboot.todomanagement.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Arrays;
import java.util.Date;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import net.guides.springboot.todomanagement.model.Todo;
import net.guides.springboot.todomanagement.security.SecurityConfiguration;
import net.guides.springboot.todomanagement.service.ITodoService;

@ExtendWith(SpringExtension.class)
@WebMvcTest(TodoController.class)
public class TodoControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private ITodoService todoService;

	private Todo testTodo;
	private Date testDate;

	@BeforeEach
	public void setUp() {
		testDate = new Date();
		testTodo = new Todo("admin", "Test Description 12345", testDate, false);
		testTodo.setId(1L);
	}

	@Test
	@WithMockUser(username = "admin", roles = {"USER", "ADMIN"})
	public void testShowTodos() throws Exception {
		when(todoService.getTodosByUser("admin")).thenReturn(Arrays.asList(testTodo));

		mockMvc.perform(get("/list-todos"))
				.andExpect(status().isOk())
				.andExpect(model().attributeExists("todos"))
				.andExpect(view().name("list-todos"));

		verify(todoService).getTodosByUser("admin");
	}

	@Test
	@WithMockUser(username = "admin", roles = {"USER", "ADMIN"})
	public void testShowTodosEmpty() throws Exception {
		when(todoService.getTodosByUser("admin")).thenReturn(Arrays.asList());

		mockMvc.perform(get("/list-todos"))
				.andExpect(status().isOk())
				.andExpect(model().attributeExists("todos"))
				.andExpect(view().name("list-todos"));
	}

	@Test
	@WithMockUser(username = "admin", roles = {"USER", "ADMIN"})
	public void testShowAddTodoPage() throws Exception {
		mockMvc.perform(get("/add-todo"))
				.andExpect(status().isOk())
				.andExpect(model().attributeExists("todo"))
				.andExpect(view().name("todo"));
	}

	@Test
	@WithMockUser(username = "admin", roles = {"USER", "ADMIN"})
	public void testAddTodoPost() throws Exception {
		mockMvc.perform(post("/add-todo")
				.param("description", "New Todo Description 12345")
				.param("targetDate", "15/06/2026")
				.with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/list-todos"));

		verify(todoService).saveTodo(any(Todo.class));
	}

	@Test
	@WithMockUser(username = "admin", roles = {"USER", "ADMIN"})
	public void testAddTodoPostValidationFails() throws Exception {
		// Description less than 10 chars triggers validation error
		mockMvc.perform(post("/add-todo")
				.param("description", "short")
				.param("targetDate", "15/06/2026")
				.with(csrf()))
				.andExpect(status().isOk())
				.andExpect(view().name("todo"));

		verify(todoService, never()).saveTodo(any(Todo.class));
	}

	@Test
	@WithMockUser(username = "admin", roles = {"USER", "ADMIN"})
	public void testDeleteTodo() throws Exception {
		mockMvc.perform(get("/delete-todo").param("id", "1"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/list-todos"));

		verify(todoService).deleteTodo(1L);
	}

	@Test
	@WithMockUser(username = "admin", roles = {"USER", "ADMIN"})
	public void testShowUpdateTodoPage() throws Exception {
		when(todoService.getTodoById(1L)).thenReturn(Optional.of(testTodo));

		mockMvc.perform(get("/update-todo").param("id", "1"))
				.andExpect(status().isOk())
				.andExpect(model().attributeExists("todo"))
				.andExpect(view().name("todo"));

		verify(todoService).getTodoById(1L);
	}

	@Test
	@WithMockUser(username = "admin", roles = {"USER", "ADMIN"})
	public void testUpdateTodoPost() throws Exception {
		mockMvc.perform(post("/update-todo")
				.param("id", "1")
				.param("description", "Updated Description 12345")
				.param("targetDate", "15/06/2026")
				.with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/list-todos"));

		verify(todoService).updateTodo(any(Todo.class));
	}

	@Test
	@WithMockUser(username = "admin", roles = {"USER", "ADMIN"})
	public void testUpdateTodoPostValidationFails() throws Exception {
		mockMvc.perform(post("/update-todo")
				.param("id", "1")
				.param("description", "short")
				.param("targetDate", "15/06/2026")
				.with(csrf()))
				.andExpect(status().isOk())
				.andExpect(view().name("todo"));

		verify(todoService, never()).updateTodo(any(Todo.class));
	}

	@Test
	public void testUnauthenticatedAccess() throws Exception {
		// Without authentication, Spring Security returns 401 or redirects to login
		int status = mockMvc.perform(get("/list-todos"))
				.andReturn().getResponse().getStatus();
		assertTrue(status == 401 || status == 302, "Expected 401 or 302 but got " + status);
	}
}
