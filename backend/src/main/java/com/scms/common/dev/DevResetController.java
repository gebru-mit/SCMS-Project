package com.scms.common.dev;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Dev-only: POST /api/dev/reset-db clears all table data for local smoke tests.
 * Only registered when spring.profiles.active=dev. Do not enable in production.
 */
@RestController
@RequestMapping("/api/dev")
@Profile("dev")
public class DevResetController {

    private final DevResetService devResetService;

    public DevResetController(DevResetService devResetService) {
        this.devResetService = devResetService;
    }

    @PostMapping("/reset-db")
    public ResponseEntity<Map<String, String>> resetDb() {
        devResetService.resetAllData();
        return ResponseEntity.ok(Map.of("message", "Database reset complete"));
    }
}
