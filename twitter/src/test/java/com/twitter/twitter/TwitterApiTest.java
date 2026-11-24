package com.twitter.twitter;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import okhttp3.mockwebserver.Dispatcher;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest
@AutoConfigureWebTestClient
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TwitterApiTest {

    private static final MockWebServer USERS = new MockWebServer();
    private static final Map<Long, String> SESSION_USERS = new ConcurrentHashMap<>();
    private static final Map<Long, String> USERS_BY_ID = new ConcurrentHashMap<>();

    static {
        try {
            USERS.start();
        } catch (IOException exception) {
            throw new ExceptionInInitializerError(exception);
        }
        USERS.setDispatcher(new Dispatcher() {
            @Override
            public MockResponse dispatch(RecordedRequest request) {
                String path = request.getPath() == null ? "" : request.getPath();
                if (path.matches("/api/v1/sessions/\\d+/user")) {
                    long sessionId = Long.parseLong(path.split("/")[4]);
                    String body = SESSION_USERS.get(sessionId);
                    if (body == null) {
                        return json(404, null, "session not found");
                    }
                    return json(200, body, "ok");
                }
                if (path.matches("/api/v1/users/\\d+")) {
                    long userId = Long.parseLong(path.substring(path.lastIndexOf('/') + 1));
                    String body = USERS_BY_ID.get(userId);
                    if (body == null) {
                        return json(404, null, "user not found");
                    }
                    return json(200, body, "ok");
                }
                if (path.startsWith("/api/v1/users?ids=")) {
                    return json(200, """
                            [{"id":2,"firstname":"Кристина","lastname":"Лысенко"}]
                            """, "ok");
                }
                return new MockResponse().setResponseCode(404);
            }
        });
    }

    @DynamicPropertySource
    static void usersUrl(DynamicPropertyRegistry registry) {
        registry.add("app.users-base-url", () -> USERS.url("/").toString().replaceAll("/$", ""));
    }

    @AfterAll
    void shutdown() throws IOException {
        USERS.shutdown();
    }

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void producerCanCreateMessage() {
        registerSession(10, 2, "Кристина", "Лысенко", "[\"producer\"]");

        webTestClient.post()
                .uri("/api/v1/messages")
                .header("X-Session-Id", "10")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"text":"Выложила конспект по микросервисам!"}
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo(201)
                .jsonPath("$.data.authorId").isEqualTo(2)
                .jsonPath("$.data.text").isEqualTo("Выложила конспект по микросервисам!");
    }

    @Test
    void rejectsCreateWithoutProducerRole() {
        registerSession(11, 3, "Андрей", "Павлов", "[\"subscriber\"]");

        webTestClient.post()
                .uri("/api/v1/messages")
                .header("X-Session-Id", "11")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"text":"нельзя"}
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo(403);
    }

    @Test
    void subscribeAndBuildFeed() throws Exception {
        registerSession(20, 3, "Андрей", "Павлов", "[\"subscriber\"]");
        registerSession(21, 2, "Кристина", "Лысенко", "[\"producer\"]");
        registerUser(2, "Кристина", "Лысенко", "[\"producer\"]");

        webTestClient.post()
                .uri("/api/v1/subscribers")
                .header("X-Session-Id", "20")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"authorId":2}
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo(201);

        webTestClient.post()
                .uri("/api/v1/messages")
                .header("X-Session-Id", "21")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"text":"Сегодня стрим про Docker."}
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo(201);

        byte[] body = webTestClient.get()
                .uri("/api/v1/messages/feed?limit=20")
                .header("X-Session-Id", "20")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo(200)
                .jsonPath("$.data[0].text").isEqualTo("Сегодня стрим про Docker.")
                .jsonPath("$.data[0].author.name").isEqualTo("Кристина Лысенко")
                .returnResult()
                .getResponseBody();

        JsonNode root = objectMapper.readTree(body);
        assertThat(root.path("data").isArray()).isTrue();
    }

    @Test
    void cannotSubscribeToSelf() {
        registerSession(30, 5, "Василий", "Смирнов", "[\"subscriber\",\"producer\"]");

        webTestClient.post()
                .uri("/api/v1/subscribers")
                .header("X-Session-Id", "30")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"authorId":5}
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.code").isEqualTo(400)
                .jsonPath("$.message").isEqualTo("cannot subscribe to self");
    }

    private static void registerSession(long sessionId, long userId, String first, String last, String roles) {
        String body = userJson(userId, first, last, roles);
        SESSION_USERS.put(sessionId, body);
        USERS_BY_ID.put(userId, body);
    }

    private static void registerUser(long userId, String first, String last, String roles) {
        USERS_BY_ID.put(userId, userJson(userId, first, last, roles));
    }

    private static String userJson(long id, String first, String last, String roles) {
        return """
                {"id":%d,"firstname":"%s","lastname":"%s","roles":%s}
                """.formatted(id, first, last, roles);
    }

    private static MockResponse json(int code, String data, String message) {
        String body = data == null
                ? "{\"code\":%d,\"message\":\"%s\"}".formatted(code, message)
                : "{\"code\":%d,\"data\":%s,\"message\":\"%s\"}".formatted(code, data, message);
        return new MockResponse().setHeader("Content-Type", "application/json").setBody(body);
    }
}
