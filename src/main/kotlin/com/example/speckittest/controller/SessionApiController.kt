package com.example.speckittest.controller

import com.example.speckittest.dto.SessionResponse
import com.example.speckittest.dto.SessionTransitionResponse
import com.example.speckittest.dto.SyncRequest
import com.example.speckittest.service.PomodoroSessionService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/sessions")
class SessionApiController(
    private val sessionService: PomodoroSessionService
) {

    @GetMapping("/current")
    fun getCurrentSession(): ResponseEntity<SessionResponse> =
        ResponseEntity.ok(sessionService.getCurrentSession())

    @PostMapping("/start")
    fun startSession(): ResponseEntity<SessionResponse> =
        ResponseEntity.ok(sessionService.startSession())

    @PostMapping("/pause")
    fun pauseSession(): ResponseEntity<SessionResponse> =
        ResponseEntity.ok(sessionService.pauseSession())

    @PostMapping("/complete")
    fun completeSession(): ResponseEntity<SessionTransitionResponse> =
        ResponseEntity.ok(sessionService.completeSession())

    @PostMapping("/reset")
    fun resetSession(): ResponseEntity<SessionResponse> =
        ResponseEntity.ok(sessionService.resetSession())

    @PostMapping("/sync")
    fun syncSession(@RequestBody request: SyncRequest): ResponseEntity<SessionResponse> =
        ResponseEntity.ok(sessionService.syncRemainingSeconds(request.remainingSeconds))
}
