package com.example.speckittest.controller

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TaskApiControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @Test
    fun `GET tasks 빈 목록을 반환한다`() {
        mockMvc.perform(get("/api/v1/tasks"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(0))
    }

    @Test
    fun `POST tasks 작업을 추가하고 201을 반환한다`() {
        mockMvc.perform(
            post("/api/v1/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"name": "새 작업"}""")
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.name").value("새 작업"))
            .andExpect(jsonPath("$.completed").value(false))
    }

    @Test
    fun `PATCH toggle 작업 완료 상태를 토글한다`() {
        val result = mockMvc.perform(
            post("/api/v1/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"name": "토글 작업"}""")
        ).andReturn()
        val id = com.jayway.jsonpath.JsonPath.read<Int>(result.response.contentAsString, "$.id")

        mockMvc.perform(patch("/api/v1/tasks/$id/toggle"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.completed").value(true))
    }

    @Test
    fun `DELETE task 작업을 삭제하고 204를 반환한다`() {
        val result = mockMvc.perform(
            post("/api/v1/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"name": "삭제 작업"}""")
        ).andReturn()
        val id = com.jayway.jsonpath.JsonPath.read<Int>(result.response.contentAsString, "$.id")

        mockMvc.perform(delete("/api/v1/tasks/$id"))
            .andExpect(status().isNoContent)
    }

    @Test
    fun `PATCH strikethrough 작업 취소선 상태를 토글한다`() {
        val result = mockMvc.perform(
            post("/api/v1/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"name": "취소선 작업"}""")
        ).andReturn()
        val id = com.jayway.jsonpath.JsonPath.read<Int>(result.response.contentAsString, "$.id")

        mockMvc.perform(patch("/api/v1/tasks/$id/strikethrough"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.strikethrough").value(true))

        mockMvc.perform(patch("/api/v1/tasks/$id/strikethrough"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.strikethrough").value(false))
    }

    @Test
    fun `GET tasks 응답에 strikethrough 필드가 포함된다`() {
        mockMvc.perform(
            post("/api/v1/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"name": "필드 확인"}""")
        )

        mockMvc.perform(get("/api/v1/tasks"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].strikethrough").value(false))
    }

    @Test
    fun `DELETE completed 완료 작업을 일괄 삭제한다`() {
        mockMvc.perform(delete("/api/v1/tasks/completed"))
            .andExpect(status().isNoContent)
    }
}
