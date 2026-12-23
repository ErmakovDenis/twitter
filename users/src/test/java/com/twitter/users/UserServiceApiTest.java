package com.twitter.users;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserServiceApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void registersUserWithDefaultRole() throws Exception {
        String email = uniqueEmail();

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("Олег", "Фомин", email, null, "oleg_f1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(201))
                .andExpect(jsonPath("$.data.email").value(email))
                .andExpect(jsonPath("$.data.roles[0]").value("guest"))
                .andExpect(jsonPath("$.message").value("created"));
    }

    @Test
    void rejectsDuplicateEmail() throws Exception {
        String email = uniqueEmail();
        register(email);

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("Другой", "Юзер", email, null, "password1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(409))
                .andExpect(jsonPath("$.message").value("email already exists"));
    }

    @Test
    void rejectsInvalidRegistration() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("", "Фомин", "bad", "123", "12")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    void logsInAndIssuesJwt() throws Exception {
        String email = uniqueEmail();
        long userId = register(email);

        mockMvc.perform(post("/api/v1/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(email, "secret12")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.userId").value((int) userId))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.expiresAt").isNotEmpty());

        String token = loginToken(email, "secret12");
        mockMvc.perform(get("/api/v1/me").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value((int) userId))
                .andExpect(jsonPath("$.data.roles[0]").value("guest"));
    }

    @Test
    void rejectsBadCredentials() throws Exception {
        String email = uniqueEmail();
        register(email);

        mockMvc.perform(post("/api/v1/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(email, "wrong-password")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    void logoutAcceptsValidToken() throws Exception {
        String email = uniqueEmail();
        register(email);
        String token = loginToken(email, "secret12");

        mockMvc.perform(post("/api/v1/logout").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.message").value("logged out"));
    }

    @Test
    void meRequiresToken() throws Exception {
        mockMvc.perform(get("/api/v1/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    void returnsProfile() throws Exception {
        long userId = register(uniqueEmail());

        mockMvc.perform(get("/api/v1/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value((int) userId))
                .andExpect(jsonPath("$.data.roles[0]").value("guest"))
                .andExpect(jsonPath("$.data.password").doesNotExist());
    }

    @Test
    void adminCanAssignRole() throws Exception {
        long userId = register(uniqueEmail());
        String adminToken = loginToken("admin@twitter.local", "admin12345");

        mockMvc.perform(post("/api/v1/users/{id}/roles", userId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"role":"subscriber"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.role").value("subscriber"));
    }

    @Test
    void assignRoleRequiresAdminToken() throws Exception {
        long userId = register(uniqueEmail());
        String userToken = loginToken(uniqueEmailAndRegister(), "secret12");

        mockMvc.perform(post("/api/v1/users/{id}/roles", userId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(userToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"role":"producer"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    void listsRolesAndUsers() throws Exception {
        String email = uniqueEmail();
        register(email);

        mockMvc.perform(get("/api/v1/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[*].name", hasItem("guest")))
                .andExpect(jsonPath("$.data[*].name", hasItem("administrator")));

        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[*].email", hasItem("admin@twitter.local")))
                .andExpect(jsonPath("$.data[*].email", hasItem(email)));
    }

    @Test
    void updatesUserAndResyncsRoles() throws Exception {
        long userId = register(uniqueEmail());
        String email = "updated-" + UUID.randomUUID() + "@example.ru";

        mockMvc.perform(put("/api/v1/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstname":"Светлана",
                                  "lastname":"Белова",
                                  "email":"%s",
                                  "phone_number":"+79505550001",
                                  "roles":["producer","subscriber"]
                                }
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.firstname").value("Светлана"))
                .andExpect(jsonPath("$.data.email").value(email))
                .andExpect(jsonPath("$.data.roles", hasItem("producer")))
                .andExpect(jsonPath("$.data.roles", hasItem("subscriber")))
                .andExpect(jsonPath("$.data.roles", not(hasItem("guest"))));
    }

    @Test
    void adminCanRemoveRole() throws Exception {
        long userId = register(uniqueEmail());
        String adminToken = loginToken("admin@twitter.local", "admin12345");

        mockMvc.perform(post("/api/v1/users/{id}/roles", userId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"role":"subscriber"}
                                """))
                .andExpect(jsonPath("$.code").value(200));

        mockMvc.perform(delete("/api/v1/users/{id}/roles/{role}", userId, "subscriber")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.role").value("subscriber"))
                .andExpect(jsonPath("$.data.status").value("role removed"));

        mockMvc.perform(get("/api/v1/users/{id}", userId))
                .andExpect(jsonPath("$.data.roles", hasItem("guest")))
                .andExpect(jsonPath("$.data.roles", not(hasItem("subscriber"))));
    }

    @Test
    void removeRoleRequiresAdminToken() throws Exception {
        long userId = register(uniqueEmail());
        String userToken = loginToken(uniqueEmailAndRegister(), "secret12");

        mockMvc.perform(delete("/api/v1/users/{id}/roles/{role}", userId, "guest")
                        .header(HttpHeaders.AUTHORIZATION, bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    void patchesProfileFields() throws Exception {
        long userId = register(uniqueEmail());
        String email = "patched-" + UUID.randomUUID() + "@example.ru";

        mockMvc.perform(patch("/api/v1/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstname":"Дарья"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.firstname").value("Дарья"))
                .andExpect(jsonPath("$.data.lastname").value("Фомин"));

        mockMvc.perform(patch("/api/v1/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","phone_number":null}
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value(email))
                .andExpect(jsonPath("$.data.phone_number").value(nullValue()));
    }

    @Test
    void deletesUser() throws Exception {
        long userId = register(uniqueEmail());

        mockMvc.perform(delete("/api/v1/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.message").value("deleted"));

        mockMvc.perform(get("/api/v1/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404));
    }

    private long register(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("Олег", "Фомин", email, "+79505550999", "secret12")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(201))
                .andReturn();
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.path("data").path("id").asLong();
    }

    private String uniqueEmailAndRegister() throws Exception {
        String email = uniqueEmail();
        register(email);
        return email;
    }

    private String loginToken(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(email, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data")
                .path("token")
                .asText();
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }

    private static String uniqueEmail() {
        return "u-" + UUID.randomUUID() + "@example.ru";
    }

    private static String registerBody(
            String firstname,
            String lastname,
            String email,
            String phone,
            String password
    ) {
        String phoneJson = phone == null ? "null" : "\"" + phone + "\"";
        return """
                {
                  "firstname":"%s",
                  "lastname":"%s",
                  "email":"%s",
                  "phone_number":%s,
                  "password":"%s"
                }
                """.formatted(firstname, lastname, email, phoneJson, password);
    }

    private static String loginBody(String email, String password) {
        return """
                {"email":"%s","password":"%s"}
                """.formatted(email, password);
    }
}
