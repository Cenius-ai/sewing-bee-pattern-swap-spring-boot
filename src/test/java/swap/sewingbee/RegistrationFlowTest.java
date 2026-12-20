package swap.sewingbee;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import swap.sewingbee.domain.User;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** F1 / T4 / T5: the sign-in wall, the demo credential and self-service registration. */
class RegistrationFlowTest extends WebTestSupport {

    @Test
    void anonymousVisitorIsSentToSignInAndReturnedToTheRequestedPage() throws Exception {
        MockHttpSession session = new MockHttpSession();
        mockMvc.perform(get("/dashboard").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));

        // the saved request wins over the default landing page
        mockMvc.perform(post("/login")
                        .param("username", DEMO_EMAIL)
                        .param("password", DEMO_PASSWORD)
                        .session(session)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/dashboard*"));

        mockMvc.perform(get("/dashboard").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Needs your answer")));
    }

    @Test
    void loginPageShowsTheDemoCredentialAndKeepsTheTypedEmailAfterAFailure() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("cenius@cenius.ai")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Demo:")));

        mockMvc.perform(post("/login")
                        .param("username", "wrong@example.com")
                        .param("password", "not-the-password")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error&email=wrong%40example.com"));
    }

    @Test
    void registrationSignsTheNewMemberInAndCreatesTheAccount() throws Exception {
        String email = "morag.denholm@example.com";
        mockMvc.perform(post("/register")
                        .param("displayName", "Morag Denholm")
                        .param("email", email)
                        .param("city", "Dundee")
                        .param("password", "thimbleandthread")
                        .param("confirmPassword", "thimbleandthread")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));

        User created = users.findByEmailIgnoreCase(email).orElseThrow();
        assertThat(created.getDisplayName()).isEqualTo("Morag Denholm");
        assertThat(created.getCity()).isEqualTo("Dundee");
        assertThat(created.getPasswordHash()).startsWith("$2");
        assertThat(created.getPasswordHash()).isNotEqualTo("thimbleandthread");

        MockHttpSession session = login(email, "thimbleandthread");
        mockMvc.perform(get("/patterns/new").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("List a pattern")));
    }

    @Test
    void duplicateEmailComesBackAsAFieldErrorWithoutCreatingASecondAccount() throws Exception {
        long before = users.count();
        mockMvc.perform(post("/register")
                        .param("displayName", "Copy Cat")
                        .param("email", DEMO_EMAIL)
                        .param("city", "Leeds")
                        .param("password", "thimbleandthread")
                        .param("confirmPassword", "thimbleandthread")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("form", "email"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("already exists")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Copy Cat")));

        assertThat(users.count()).isEqualTo(before);
    }

    @Test
    void shortPasswordIsRejectedWithAnInlineMessageAndNoAccount() throws Exception {
        String email = "too.short@example.com";
        mockMvc.perform(post("/register")
                        .param("displayName", "Short Pass")
                        .param("email", email)
                        .param("password", "abc")
                        .param("confirmPassword", "abc")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("form", "password"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("at least 8 characters")));

        assertThat(users.findByEmailIgnoreCase(email)).isEmpty();
    }

    @Test
    void signOutEndsTheSession() throws Exception {
        MockHttpSession session = loginAsCenius();
        mockMvc.perform(post("/logout").session(session).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        mockMvc.perform(get("/dashboard").session(session))
                .andExpect(status().is3xxRedirection());
    }
}
