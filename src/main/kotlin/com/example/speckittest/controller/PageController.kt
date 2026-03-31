package com.example.speckittest.controller

import com.example.speckittest.service.PomodoroSessionService
import com.example.speckittest.service.SettingsService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping

@Controller
class PageController(
    private val sessionService: PomodoroSessionService,
    private val settingsService: SettingsService
) {

    @GetMapping("/")
    fun index(model: Model): String {
        model.addAttribute("timerSession", sessionService.getCurrentSession())
        model.addAttribute("timerSettings", settingsService.getSettingsResponse())
        return "index"
    }
}
