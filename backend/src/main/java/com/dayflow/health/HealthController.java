package com.dayflow.health;

import com.dayflow.common.api.ApiResponse;
import java.time.Instant;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Lightweight application health endpoint used by the frontend foundation
 * shell and by deployment checks. Actuator remains the detailed operational
 * health endpoint.
 */
@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    @GetMapping
    public ApiResponse<Map<String, Object>> health() {
        return ApiResponse.success("DayFlow API is running", Map.of(
                "status", "UP",
                "service", "dayflow-backend",
                "timestamp", Instant.now().toString()
        ));
    }
}
