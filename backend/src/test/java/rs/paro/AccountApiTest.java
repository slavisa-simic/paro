package rs.paro;

import com.fasterxml.jackson.databind.ObjectMapper;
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

import java.time.YearMonth;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
        assertThat(session.isInvalid()).isTrue();
    }

    @Test
    void onlyTheOwnerCanReadOrChangeASavedBasket() throws Exception {
        MockHttpSession ana = signUp("ana.list@example.com");
        MockHttpSession bojan = signUp("bojan@example.com");
        String basket = """
                {"name":"Za vikend","items":[{"barcode":"8606018311750","quantity":2}]}
                """;
        String response = api.perform(post("/api/lists").session(bojan).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(basket))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String path = "/api/lists/" + new ObjectMapper().readTree(response).get("id").asLong();

        api.perform(get("/api/lists").session(ana)).andExpect(jsonPath("$.length()").value(0));
        api.perform(get(path).session(ana)).andExpect(status().isNotFound());
        api.perform(put(path).session(ana).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(basket))
                .andExpect(status().isNotFound());
        api.perform(delete(path).session(ana).with(csrf())).andExpect(status().isNotFound());
        api.perform(get(path).session(bojan)).andExpect(jsonPath("$.items[0].quantity").value(2));

        String favorite = "/api/favorites/8606018311750";
        api.perform(put(favorite).session(bojan).with(csrf())).andExpect(status().isNoContent());
        api.perform(delete(favorite).session(ana).with(csrf())).andExpect(status().isNoContent());
        api.perform(get("/api/favorites").session(bojan)).andExpect(jsonPath("$[0]").value("8606018311750"));
    }

    @Test
    void countsTheActualAmountOncePerPurchase() throws Exception {
        MockHttpSession session = signUp("budget@example.com");
        YearMonth month = YearMonth.now(ZoneId.of("Europe/Belgrade"));
        String limit = """
                {"month":"%s","amount":1000}
                """.formatted(month);
        api.perform(put("/api/budget").session(session).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(limit))
                .andExpect(status().isNoContent());

        String purchase = """
                {"confirmationId":"acec6653-46f0-4697-b2ce-2391915f125f","actualAmount":420,
                 "items":[{"barcode":"8606018311750","quantity":1}]}
                """;
        for (int i = 0; i < 2; i++) {
            api.perform(post("/api/purchases").session(session).with(csrf())
                            .contentType(MediaType.APPLICATION_JSON).content(purchase))
                    .andExpect(status().isNoContent());
        }
        api.perform(get("/api/budget").session(session))
                .andExpect(jsonPath("$.purchases.length()").value(1))
                .andExpect(jsonPath("$.purchases[0].estimatedAmount").value(429.99))
                .andExpect(jsonPath("$.remaining").value(580.0));
    }
}
