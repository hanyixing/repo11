package net.guides.springboot.todomanagement.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
public class SecurityConfigurationTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	public void testLoginEndpointAccessible() throws Exception {
		mockMvc.perform(get("/login"))
				.andExpect(status().isOk());
	}

	@Test
	public void testUnauthenticatedAccessRedirectsToLogin() throws Exception {
		mockMvc.perform(get("/list-todos"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("**/login"));
	}

	@Test
	public void testUnauthenticatedRootAccessRedirects() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("**/login"));
	}

	@Test
	@WithMockUser(username = "admin", roles = {"USER", "ADMIN"})
	public void testAuthenticatedUserCanAccessTodoList() throws Exception {
		// Authenticated user should get a response (200 or redirect), not 302 to login
		mockMvc.perform(get("/list-todos"))
				.andExpect(status().isOk());
	}

	@Test
	@WithMockUser(username = "admin", roles = {"USER", "ADMIN"})
	public void testAuthenticatedUserCanAccessAddTodo() throws Exception {
		mockMvc.perform(get("/add-todo"))
				.andExpect(status().isOk());
	}

	@Test
	public void testH2ConsolePermittedInSecurityConfig() throws Exception {
		// h2-console is permitted in security config (no redirect to login),
		// but actual H2 servlet may not be enabled, so 404 is acceptable (not 302 to login)
		int status = mockMvc.perform(get("/h2-console/"))
				.andReturn().getResponse().getStatus();
		// Should NOT redirect to login (302 to /login), meaning security permits it
		assertTrue(status != 302 || !mockMvc.perform(get("/h2-console/"))
				.andReturn().getResponse().getRedirectedUrl().contains("login"));
	}

	@Test
	public void testCsrfIsDisabled() throws Exception {
		// With CSRF disabled, POST without CSRF token should not return 403
		// We test this by posting to login endpoint (which is permitAll)
		mockMvc.perform(post("/login")
				.param("username", "admin")
				.param("password", "admin"))
				.andExpect(status().is3xxRedirection());
	}

	@Test
	public void testFormLoginEnabled() throws Exception {
		// Verify form login endpoint exists and processes login
		mockMvc.perform(post("/login")
				.param("username", "admin")
				.param("password", "admin"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/"));
	}

	@Test
	public void testFormLoginWithBadCredentials() throws Exception {
		mockMvc.perform(post("/login")
				.param("username", "admin")
				.param("password", "wrongpassword"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login?error"));
	}

	@Test
	@WithMockUser(username = "admin", roles = {"USER", "ADMIN"})
	public void testTodoEndpointsRequireUserRole() throws Exception {
		// With USER role, todo endpoints should be accessible
		mockMvc.perform(get("/add-todo"))
				.andExpect(status().isOk());
	}
}
