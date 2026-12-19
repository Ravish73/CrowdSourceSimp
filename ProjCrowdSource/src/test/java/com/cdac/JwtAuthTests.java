package com.cdac;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.cdac.entities.Role;
import com.cdac.entities.User;
import com.cdac.repository.UserRepository;
import com.cdac.security.JwtAuthenticationFilter;

import jakarta.servlet.Filter;
import jakarta.servlet.http.Cookie;

@SpringBootTest
@Transactional
class JwtAuthTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    @Qualifier("springSecurityFilterChain")
    private Filter springSecurityFilterChain;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(springSecurityFilterChain)
                .build();

        userRepository.save(new User(
                "JWT Tourist",
                "jwt.tourist@test.com",
                passwordEncoder.encode("Test@123"),
                Role.ROLE_TOURIST
        ));
        userRepository.save(new User(
                "JWT Admin",
                "jwt.admin@test.com",
                passwordEncoder.encode("Admin@123"),
                Role.ROLE_ADMIN
        ));
    }

    @Test
    void unauthenticatedRequestsAreRejected() throws Exception {
        mockMvc.perform(get("/user"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/api/protected-check"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void jwtFormLoginAndLogoutAndRoleAuthorizationWork() throws Exception {
        // 1. Tourist login via /login sets HttpOnly JWT_TOKEN cookie and redirects to /user
        MvcResult touristLogin = mockMvc.perform(post("/login")
                        .param("username", "jwt.tourist@test.com")
                        .param("password", "Test@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/user"))
                .andExpect(cookie().exists(JwtAuthenticationFilter.JWT_COOKIE_NAME))
                .andExpect(cookie().httpOnly(JwtAuthenticationFilter.JWT_COOKIE_NAME, true))
                .andReturn();

        Cookie touristCookie = touristLogin.getResponse().getCookie(JwtAuthenticationFilter.JWT_COOKIE_NAME);
        assertThat(touristCookie).isNotNull();

        // 2. Tourist cookie allows /user and Bearer token also works; /admin/places is 403 Forbidden
        mockMvc.perform(get("/user").cookie(touristCookie))
                .andExpect(status().isOk());

        mockMvc.perform(get("/user").header("Authorization", "Bearer " + touristCookie.getValue()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/places").cookie(touristCookie))
                .andExpect(status().isForbidden());

        // 3. Forgot password endpoint is completely removed (unauthenticated -> /login, authenticated -> 404)
        mockMvc.perform(get("/forgot-password").cookie(touristCookie))
                .andExpect(status().isNotFound());

        // 4. Logout clears JWT_TOKEN cookie
        mockMvc.perform(post("/logout").cookie(touristCookie))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"))
                .andExpect(cookie().maxAge(JwtAuthenticationFilter.JWT_COOKIE_NAME, 0));

        // 5. Admin API login returns Bearer JWT and accesses /admin/places
        MvcResult adminApiLogin = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"jwt.admin@test.com\",\"password\":\"Admin@123\"}"))
                .andExpect(status().isOk())
                .andReturn();

        String body = adminApiLogin.getResponse().getContentAsString();
        assertThat(body).contains("\"tokenType\":\"Bearer\"");
        assertThat(body).contains("\"role\":\"ROLE_ADMIN\"");

        Cookie adminCookie = adminApiLogin.getResponse().getCookie(JwtAuthenticationFilter.JWT_COOKIE_NAME);
        mockMvc.perform(get("/admin/places").header("Authorization", "Bearer " + adminCookie.getValue()))
                .andExpect(status().isOk());
    }
}
