package com.osinthub.api;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class HubController {

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of(
            "application", "OSINT Research Hub",
            "status", "online",
            "version", "1.0"
        );
    }

    @GetMapping("/modules")
    public List<Map<String, String>> modules() {
        return List.of(
            Map.of("id", "domain", "name", "Domain Intelligence"),
            Map.of("id", "ip", "name", "IP Intelligence"),
            Map.of("id", "username", "name", "Username Intelligence"),
            Map.of("id", "email", "name", "Email Intelligence"),
            Map.of("id", "telegram", "name", "Telegram Intelligence"),
            Map.of("id", "reports", "name", "Reports")
        );
    }
}
