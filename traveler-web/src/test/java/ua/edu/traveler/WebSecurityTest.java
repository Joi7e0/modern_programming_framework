package ua.edu.traveler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.traveler.repository.AppUserRepository;
import ua.edu.traveler.web.security.AppUserPrincipal;

/** Сторінки, ролі, валідація та коди помилок через HTTP. Зміни в БД відкочуються. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@ExtendWith(OutputCaptureExtension.class)
class WebSecurityTest {

    private static final String LVIV = "/plans/10000000-0000-0000-0000-000000000001";
    private static final String OLENA_DRAFT = "/plans/10000000-0000-0000-0000-000000000003";

    @Autowired MockMvc mvc;
    @Autowired AppUserRepository users;

    @Test
    void guestReadsCatalogButMustLogInToChange() throws Exception {
        mvc.perform(get("/plans")).andExpect(status().isOk()).andExpect(content().string(containsString("Вихідні у Львові")));
        mvc.perform(get(LVIV)).andExpect(status().isOk()).andExpect(content().string(not(containsString("Редагувати"))));
        mvc.perform(get("/plans/new")).andExpect(redirectedUrl("/login"));
        mvc.perform(post(LVIV + "/delete").with(csrf())).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/admin")).andExpect(redirectedUrl("/login"));
    }

    @Test
    void userChangesOnlyOwnPlans() throws Exception {
        mvc.perform(get(LVIV + "/edit").with(user(principal("olena")))).andExpect(status().isOk());
        mvc.perform(get(LVIV + "/edit").with(user(principal("mandriv")))).andExpect(status().isForbidden());
        mvc.perform(post(LVIV + "/delete").with(user(principal("mandriv"))).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(get(OLENA_DRAFT).with(user(principal("mandriv")))).andExpect(status().isNotFound());
        mvc.perform(get("/admin/users").with(user(principal("olena")))).andExpect(status().isForbidden());
    }

    @Test
    void adminHasFullControl() throws Exception {
        for (String page : new String[] {"/admin", "/admin/users", "/admin/plans", LVIV + "/edit", OLENA_DRAFT}) {
            mvc.perform(get(page).with(user(principal("admin")))).andExpect(status().isOk());
        }
        mvc.perform(post(LVIV + "/delete").with(user(principal("admin"))).with(csrf())).andExpect(redirectedUrl("/my/plans"));
    }

    @Test
    void adminRightsCannotBeRequestedWithParameter() throws Exception {
        mvc.perform(post(LVIV + "/delete").param("admin", "true").with(user(principal("mandriv"))).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void changeWithoutCsrfTokenIsRejected() throws Exception {
        mvc.perform(post(LVIV + "/delete").with(user(principal("olena")))).andExpect(status().isForbidden());
    }

    @Test
    void invalidPlanReturnsFormWithMessages() throws Exception {
        mvc.perform(post("/plans").with(user(principal("olena"))).with(csrf())
                        .param("title", "  ").param("startDate", "2027-05-10").param("endDate", "2027-05-01")
                        .param("budget", "abc").param("currency", "UAH"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Вкажіть назву")))
                .andExpect(content().string(containsString("Кінець подорожі не може бути раніше початку")))
                .andExpect(content().string(containsString("Введіть число")));
    }

    @Test
    void budgetSearchNeedsCurrency() throws Exception {
        mvc.perform(get("/plans").param("maxBudget", "100")).andExpect(status().isOk())
                .andExpect(content().string(containsString("виберіть валюту")));
    }

    @Test
    void unknownAndMalformedAddressesShowErrorPage() throws Exception {
        mvc.perform(get("/plans/20000000-0000-0000-0000-000000000000")).andExpect(status().isNotFound());
        mvc.perform(get("/plans/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void registrationThenLogin() throws Exception {
        mvc.perform(post("/register").with(csrf()).param("username", "new_user")
                        .param("password", "secret-123").param("confirmation", "secret-123"))
                .andExpect(redirectedUrl("/login?registered"));
        mvc.perform(formLogin().user("new_user").password("secret-123")).andExpect(redirectedUrl("/my/plans"));
        mvc.perform(post("/register").with(csrf()).param("username", "OLENA")
                        .param("password", "secret-123").param("confirmation", "secret-123"))
                .andExpect(content().string(containsString("Такий логін уже зайнято")));
    }

    @Test
    void blockingEndsOpenSessionAndForbidsLogin() throws Exception {
        MockHttpSession session = (MockHttpSession) mvc.perform(formLogin().user("mandriv").password("mandriv12345"))
                .andExpect(redirectedUrl("/my/plans")).andReturn().getRequest().getSession();
        mvc.perform(get("/my/plans").session(session)).andExpect(status().isOk());

        mvc.perform(post("/admin/users/" + principal("mandriv").getId() + "/enabled").param("value", "false")
                .with(user(principal("admin"))).with(csrf())).andExpect(redirectedUrl("/admin/users"));

        mvc.perform(get("/my/plans").session(session)).andExpect(redirectedUrl("/login?expired"));
        mvc.perform(formLogin().user("mandriv").password("mandriv12345")).andExpect(redirectedUrl("/login?blocked"));
    }

    @Test
    void adminCannotBlockSelf() throws Exception {
        AppUserPrincipal admin = principal("admin");
        mvc.perform(post("/admin/users/" + admin.getId() + "/enabled").param("value", "false").with(user(admin)).with(csrf()))
                .andExpect(status().isConflict());
    }

    @Test
    void passwordKeepsOuterSpaces() throws Exception {
        mvc.perform(post("/register").with(csrf()).param("username", "space_user")
                        .param("password", " secret-12 ").param("confirmation", " secret-12 "))
                .andExpect(redirectedUrl("/login?registered"));
        mvc.perform(formLogin().user("space_user").password("secret-12")).andExpect(redirectedUrl("/login?error"));
        mvc.perform(formLogin().user("space_user").password(" secret-12 ")).andExpect(redirectedUrl("/my/plans"));
    }

    @Test
    void loginIsPausedAfterFiveFailures() throws Exception {
        for (int i = 0; i < 5; i++) {
            mvc.perform(formLogin().user("nobody_here").password("wrong")).andExpect(redirectedUrl("/login?error"));
        }
        mvc.perform(formLogin().user(" Nobody_Here ").password("wrong")).andExpect(redirectedUrl("/login?locked"));
        mvc.perform(formLogin().user("olena").password("olena12345")).andExpect(redirectedUrl("/my/plans"));
    }

    @Test
    void refusalsAreLogged(CapturedOutput output) throws Exception {
        mvc.perform(get("/admin").with(user(principal("olena")))).andExpect(status().isForbidden());
        mvc.perform(post(LVIV + "/delete").with(user(principal("olena")))).andExpect(status().isForbidden());
        mvc.perform(get(LVIV + "/edit").with(user(principal("mandriv")))).andExpect(status().isForbidden());
        assertThat(output).contains("GET /admin, користувач olena", "POST " + LVIV + "/delete, користувач olena",
                "GET " + LVIV + "/edit, користувач mandriv");
    }

    @Test
    void skippedHourAndZeroCharacterDoNotBreakSaving() throws Exception {
        mvc.perform(post(LVIV + "/locations").with(user(principal("olena"))).with(csrf()).param("name", "Ніч")
                        .param("arrival", "2027-03-28T03:30").param("departure", "2027-03-28T04:00"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Такого часу немає")));
        mvc.perform(post(LVIV + "/locations").with(user(principal("olena"))).with(csrf()).param("name", "Ка\0ва"))
                .andExpect(redirectedUrl(LVIV));
        mvc.perform(get(LVIV)).andExpect(content().string(containsString("Кава")));
    }

    @Test
    void hidingIsShownToAuthorAndStatisticsAreCounted() throws Exception {
        mvc.perform(get("/admin").with(user(principal("admin")))).andExpect(content().string(containsString("7 833,33")));
        mvc.perform(post("/admin" + LVIV + "/hide").with(user(principal("admin"))).with(csrf()))
                .andExpect(redirectedUrl("/admin/plans"));
        mvc.perform(get(LVIV)).andExpect(status().isNotFound());
        mvc.perform(get(LVIV).with(user(principal("olena"))))
                .andExpect(content().string(containsString("приховано адміністратором")));
        mvc.perform(post(LVIV).with(user(principal("olena"))).with(csrf()).param("title", "Львів").param("currency", "UAH")
                        .param("version", "2").param("publicPlan", "true"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("План приховав адміністратор")));
    }

    private AppUserPrincipal principal(String username) {
        return new AppUserPrincipal(users.findByUsernameIgnoreCase(username).orElseThrow());
    }
}
