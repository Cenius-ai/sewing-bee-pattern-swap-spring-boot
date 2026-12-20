package swap.sewingbee;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import swap.sewingbee.domain.User;
import swap.sewingbee.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Shared MockMvc plumbing: signed-in sessions for the seeded demo members. */
@SpringBootTest
@AutoConfigureMockMvc
abstract class WebTestSupport {

    static final String DEMO_EMAIL = "cenius@cenius.ai";
    static final String DEMO_PASSWORD = "cenius";

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected UserRepository users;

    @BeforeEach
    void requireSeedData() {
        assertNotNull(users.findByEmailIgnoreCase(DEMO_EMAIL).orElse(null),
                "the demo member must be seeded before the web tests run");
    }

    /** Signs in through the real form-login endpoint and returns the session. */
    protected MockHttpSession login(String email, String password) throws Exception {
        MockHttpSession session = new MockHttpSession();
        mockMvc.perform(post("/login")
                        .param("username", email)
                        .param("password", password)
                        .session(session)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());
        return session;
    }

    protected MockHttpSession loginAsCenius() throws Exception {
        return login(DEMO_EMAIL, DEMO_PASSWORD);
    }

    protected User member(String email) {
        return users.findByEmailIgnoreCase(email).orElseThrow();
    }
}
