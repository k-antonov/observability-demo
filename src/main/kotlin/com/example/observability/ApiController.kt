package com.example.observability

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import kotlin.random.Random

@RestController
class ApiController {
    private val random = Random.Default

    @GetMapping("/api/fast")
    fun fast(): ApiResponse {
        return ApiResponse(message = "fast", delayMs = 0)
    }

    @GetMapping("/api/slow")
    fun slow(): ApiResponse {
        val delayMs = if (random.nextDouble() < 0.3) {
            random.nextLong(500, 1500)
        } else {
            random.nextLong(20, 120)
        }
        Thread.sleep(delayMs)
        return ApiResponse(message = "slow", delayMs = delayMs)
    }
}

data class ApiResponse(
    val message: String,
    val delayMs: Long
)
