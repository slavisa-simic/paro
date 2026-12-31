package rs.paro;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("demo")
@AutoConfigureMockMvc
@Testcontainers
class AccountApiTest {
    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:18.6");

    @Autowired
    MockMvc api;

    private MockHttpSession signUp(String email) throws Exception {
        String body = """
                {"name":"Ana","email":"%s","password":"test-lozinka"}
                """.formatted(email);
        api.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        var login = api.perform(post("/api/auth/login").with(csrf())
                        .param("email", email).param("password", "test-lozinka"))
                .andExpect(status().isNoContent()).andReturn();
        return (MockHttpSession) login.getRequest().getSession(false);
    }

    @Test
    void logsInAndOut() throws Exception {
        MockHttpSession session = signUp("ana@example.com");
        api.perform(get("/api/auth/session").session(session))
                .andExpect(jsonPath("$.account.name").value("Ana"));
        api.perform(post("/api/auth/logout").session(session).with(csrf()))
                .andExpect(status().isNoContent());
        api.perform(get("/api/auth/session")).andExpect(jsonPath("$.account").doesNotExist());
    }
}
