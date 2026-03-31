package com.example.speckittest.controller

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SessionApiControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Test
    fun `GET current 현재 세션 상태를 조회한다`() {
        mockMvc.perform(get("/api/v1/sessions/current"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.currentMode").value("POMODORO"))
            .andExpect(jsonPath("$.status").value("IDLE"))
            .andExpect(jsonPath("$.remainingSeconds").value(1500))
    }

    @Test
    fun `POST start 타이머를 시작한다`() {
        mockMvc.perform(post("/api/v1/sessions/start"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("RUNNING"))
    }

    @Test
    fun `POST pause 타이머를 일시정지한다`() {
        mockMvc.perform(post("/api/v1/sessions/start"))
        mockMvc.perform(post("/api/v1/sessions/pause"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("PAUSED"))
    }

    @Test
    fun `POST start 이미 RUNNING이면 400을 반환한다`() {
        mockMvc.perform(post("/api/v1/sessions/start"))
        mockMvc.perform(post("/api/v1/sessions/start"))
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `POST sync 남은 시간을 동기화한다`() {
        mockMvc.perform(post("/api/v1/sessions/start"))
        mockMvc.perform(
            post("/api/v1/sessions/sync")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"remainingSeconds": 1234}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.remainingSeconds").value(1234))
    }

    // === US2: 세션 전환 테스트 ===

    @Test
    fun `POST complete 뽀모도로 완료 시 짧은 휴식으로 전환한다`() {
        mockMvc.perform(post("/api/v1/sessions/complete"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.currentMode").value("SHORT_BREAK"))
            .andExpect(jsonPath("$.notification.message").exists())
            .andExpect(jsonPath("$.pomodoroCount").value(1))
    }

    @Test
    fun `POST reset 세션을 초기화한다`() {
        mockMvc.perform(post("/api/v1/sessions/complete"))
        mockMvc.perform(post("/api/v1/sessions/reset"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.currentMode").value("POMODORO"))
            .andExpect(jsonPath("$.pomodoroCount").value(0))
    }
}
