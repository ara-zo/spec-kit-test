package com.example.speckittest.controller

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SettingsApiControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Test
    fun `GET settings 기본 설정을 반환한다`() {
        mockMvc.perform(get("/api/v1/settings"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.pomodoroMinutes").value(25))
            .andExpect(jsonPath("$.shortBreakMinutes").value(5))
            .andExpect(jsonPath("$.longBreakMinutes").value(15))
            .andExpect(jsonPath("$.longBreakInterval").value(4))
    }

    @Test
    fun `PUT settings 설정을 업데이트한다`() {
        mockMvc.perform(
            put("/api/v1/settings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"pomodoroMinutes":30,"shortBreakMinutes":10,"longBreakMinutes":20,"longBreakInterval":6,"autoStartBreak":true,"autoStartPomodoro":false}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.pomodoroMinutes").value(30))
            .andExpect(jsonPath("$.autoStartBreak").value(true))
    }
}
