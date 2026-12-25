package ua.edu.catalog.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import ua.edu.catalog.core.service.CatalogService;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.logout;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Лаба 9: Spring Security - гості, вхід і вихід, реєстрація, ролі USER / ADMIN, HTTP Basic для API,
 * @RolesAllowed у сервісах. Тестові користувачі з Flyway (V2, V3): пароль "password", maksym - ADMIN.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:webtest;DB_CLOSE_DELAY=-1")
class SecurityTest {

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private CatalogService catalog;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void guestIsRedirectedToLoginAndGetsUnauthorizedOnApi() throws Exception {
        mvc.perform(get("/books")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/users/1/comments")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/api/books")).andExpect(status().isUnauthorized());
        mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(view().name("auth/login"));
        mvc.perform(get("/register")).andExpect(status().isOk()).andExpect(view().name("auth/register"));
    }

    @Test
    void seededUsersLogInWithTheirRoles() throws Exception {
        mvc.perform(formLogin("/login").user("maksym").password("password"))
                .andExpect(authenticated().withUsername("maksym").withRoles("ADMIN"))
                .andExpect(redirectedUrl("/books"));
        mvc.perform(formLogin("/login").user("olena").password("password"))
                .andExpect(authenticated().withRoles("USER"));
        mvc.perform(formLogin("/login").user("olena").password("wrong"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void registrationHashesPasswordAndGivesRoleUser() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("username", "newreader").param("password", "secret12").param("confirmPassword", "secret12"))
                .andExpect(redirectedUrl("/login?registered"));

        mvc.perform(formLogin("/login").user("newreader").password("secret12"))
                .andExpect(authenticated().withUsername("newreader").withRoles("USER"));
    }

    @Test
    void registrationErrors() throws Exception {
        mvc.perform(post("/register").with(csrf()).header("Accept-Language", "uk")
                        .param("username", "olena").param("password", "secret12").param("confirmPassword", "other12"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("registerForm", "confirmPassword"))
                .andExpect(content().string(containsString("Паролі не збігаються")));
        mvc.perform(post("/register").with(csrf()).header("Accept-Language", "uk")
                        .param("username", "olena").param("password", "secret12").param("confirmPassword", "secret12"))
                .andExpect(model().attributeHasFieldErrors("registerForm", "username"))
                .andExpect(content().string(containsString("вже зайняте")));
    }

    @Test
    @WithMockUser(username = "andriy", roles = "USER")
    void userCanReadAndCommentButNotManageBooks() throws Exception {
        mvc.perform(get("/books")).andExpect(status().isOk());
        mvc.perform(get("/books/1").header("Accept-Language", "uk"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Видалити книгу"))))
                .andExpect(content().string(not(containsString("href=\"/books/add\""))))
                .andExpect(content().string(containsString("Вийти")));
        mvc.perform(post("/books/1/comments").with(csrf()).param("text", "Відгук USER"))
                .andExpect(redirectedUrl("/books/1"));

        mvc.perform(get("/books/add")).andExpect(status().isForbidden());
        mvc.perform(post("/books/add").with(csrf()).param("title", "T").param("author", "A").param("year", "2000"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/books/1/delete").with(csrf())).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "maksym", roles = "ADMIN")
    void adminSeesAdminButtons() throws Exception {
        mvc.perform(get("/books/1").header("Accept-Language", "uk"))
                .andExpect(content().string(containsString("Видалити книгу")))
                .andExpect(content().string(containsString("href=\"/books/add\"")))
                .andExpect(content().string(containsString("maksym")));
        mvc.perform(get("/books/add")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "andriy", roles = "USER")
    void rolesAllowedProtectsServiceMethods() {
        // навіть без HTTP: сервіс core відмовляє USER у додаванні книги
        assertThrows(AccessDeniedException.class, () -> catalog.addBook("T", "A", 2000, null));
    }

    @Test
    void apiWithHttpBasic() throws Exception {
        mvc.perform(get("/api/books").with(httpBasic("andriy", "password"))).andExpect(status().isOk());
        mvc.perform(get("/api/books").with(httpBasic("andriy", "wrong"))).andExpect(status().isUnauthorized());

        MvcResult created = mvc.perform(post("/api/comments").with(httpBasic("andriy", "password"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"bookId\": 3, \"text\": \"API USER\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        Matcher m = Pattern.compile("\"id\":(\\d+)").matcher(created.getResponse().getContentAsString());
        assertTrue(m.find());

        mvc.perform(delete("/api/books/3/comments/" + m.group(1)).with(httpBasic("andriy", "password")))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/books/3/comments/" + m.group(1)).with(httpBasic("maksym", "password")))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(username = "andriy", roles = "USER")
    void logoutRedirectsToLogin() throws Exception {
        mvc.perform(logout()).andExpect(redirectedUrl("/login?logout"));
    }
}
