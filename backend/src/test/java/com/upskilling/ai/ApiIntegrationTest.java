package com.upskilling.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.upskilling.ai.entity.Student;
import com.upskilling.ai.exception.RecommendationException;
import com.upskilling.ai.repository.BehaviorLogRepository;
import com.upskilling.ai.repository.StudentRepository;
import com.upskilling.ai.service.RecommendationProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = "dial.api-key=test-key")
@AutoConfigureMockMvc
@Transactional
class ApiIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    StudentRepository students;

    @Autowired
    BehaviorLogRepository logs;

    @MockitoBean
    RecommendationProvider provider;

    private Student student(String name) {
        return students.findAll().stream().filter(s -> s.getName().equals(name)).findFirst().orElseThrow();
    }

    @Test
    void listsSeededStudents() throws Exception {
        mvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[?(@.name=='Leo')].age").value(8))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].surname").exists())
                .andExpect(jsonPath("$[0].sex").exists());
    }

    @Test
    void listsLogsNewestFirstForThatStudentOnly() throws Exception {
        Long leo = student("Leo").getId();
        mvc.perform(get("/api/students/{id}/logs", leo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].behaviorRequest").value(org.hamcrest.Matchers.containsString("pencil")))
                .andExpect(jsonPath("$[1].behaviorRequest").value(org.hamcrest.Matchers.containsString("toys")))
                .andExpect(jsonPath("$[0].notes").exists());
    }

    @Test
    void studentWithoutLogsGetsEmptyList() throws Exception {
        mvc.perform(get("/api/students/{id}/logs", student("Ava").getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void unknownStudentLogsIs404() throws Exception {
        mvc.perform(get("/api/students/99999/logs"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void nonNumericIdIs400() throws Exception {
        mvc.perform(get("/api/students/abc/logs"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void createLogReturnsRecommendationAndPersists() throws Exception {
        Long ava = student("Ava").getId();
        given(provider.recommend(anyString())).willReturn("Try a calm talk.");

        mvc.perform(post("/api/behavior-logs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":" + ava + ",\"behaviorRequest\":\"Shouted in class\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.recommendation").value("Try a calm talk."))
                .andExpect(jsonPath("$.behaviorRequest").value("Shouted in class"))
                .andExpect(jsonPath("$.day").exists())
                .andExpect(jsonPath("$.notes").value(org.hamcrest.Matchers.nullValue()));

        assertThat(logs.findByStudentIdOrderByDayDescIdDesc(ava)).hasSize(1);
    }

    @Test
    void blankBehaviorRequestIs400() throws Exception {
        mvc.perform(post("/api/behavior-logs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":1,\"behaviorRequest\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void missingStudentIdIs400() throws Exception {
        mvc.perform(post("/api/behavior-logs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"behaviorRequest\":\"x\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void malformedJsonIs400() throws Exception {
        mvc.perform(post("/api/behavior-logs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void unknownStudentOnCreateIs404() throws Exception {
        mvc.perform(post("/api/behavior-logs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":99999,\"behaviorRequest\":\"x\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void llmFailureIs502AndNothingPersisted() throws Exception {
        Long ava = student("Ava").getId();
        given(provider.recommend(anyString())).willThrow(new RecommendationException("boom"));

        mvc.perform(post("/api/behavior-logs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":" + ava + ",\"behaviorRequest\":\"x\"}"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.error").value("Recommendation service is unavailable"));

        assertThat(logs.findByStudentIdOrderByDayDescIdDesc(ava)).isEmpty();
    }

    @Test
    void wrongContentTypeIs415() throws Exception {
        mvc.perform(post("/api/behavior-logs")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("studentId=1"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.error").value("Unsupported content type"));
    }

    @Test
    void unexpectedFailureIs500WithoutLeakingDetails() throws Exception {
        Long ava = student("Ava").getId();
        given(provider.recommend(anyString())).willThrow(new IllegalStateException("secret-internal-detail"));

        mvc.perform(post("/api/behavior-logs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":" + ava + ",\"behaviorRequest\":\"x\"}"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Internal server error"))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("secret-internal-detail"))));
    }

    @Test
    void corsAllowsViteOrigin() throws Exception {
        mvc.perform(get("/api/students").header("Origin", "http://localhost:5173"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
                        .string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }
}
