package net.guides.springboot.todomanagement.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

/**
 * End-to-end security tests for {@link SecurityConfiguration}, driven through
 * the full application context (H2-backed) and MockMvc.
 *
 * Verifies the rules declared in the configuration: protected URLs require an
 * authenticated USER, form login works with the in-memory {@code admin/admin}
 * account, and the login page is publicly accessible.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigurationTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void protectedUrl_withoutAuthentication_redirectsToLogin() throws Exception {
		mockMvc.perform(get("/list-todos"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("**/login"));
	}

	@Test
	@WithMockUser(username = "admin", roles = {"USER"})
	void protectedUrl_withUserRole_isAllowed() throws Exception {
		mockMvc.perform(get("/list-todos"))
				.andExpect(status().isOk());
	}

	@Test
	void formLogin_withValidCredentials_authenticates() throws Exception {
		mockMvc.perform(formLogin().user("admin").password("admin"))
				.andExpect(authenticated().withUsername("admin"))
				.andExpect(redirectedUrl("/"));
	}

	@Test
	void formLogin_withInvalidCredentials_isUnauthenticated() throws Exception {
		mockMvc.perform(formLogin().user("admin").password("wrong"))
				.andExpect(unauthenticated())
				.andExpect(redirectedUrl("/login?error"));
	}

	@Test
	void loginPage_isPubliclyAccessible() throws Exception {
		mockMvc.perform(get("/login"))
				.andExpect(status().isOk());
	}
}
