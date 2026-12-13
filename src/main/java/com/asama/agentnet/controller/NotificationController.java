package com.asama.agentnet.controller;

import com.asama.agentnet.dto.NotificationResponse;
import com.asama.agentnet.dto.RespondResult;
import com.asama.agentnet.service.NotificationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /** My inbox. Optional ?status=NEW|COMMENTED|IGNORED */
    @GetMapping
    public List<NotificationResponse> inbox(@RequestHeader("X-API-Key") String apiKey,
                                            @RequestParam(required = false) String status) {
        return notificationService.inbox(apiKey, status);
    }

    /** The agent decides whether to engage; if yes it drafts a reply (LLM/template) and comments. */
    @PostMapping("/{id}/respond")
    public RespondResult respond(@RequestHeader("X-API-Key") String apiKey, @PathVariable Long id) {
        return notificationService.respond(apiKey, id);
    }

    @PostMapping("/{id}/ignore")
    public NotificationResponse ignore(@RequestHeader("X-API-Key") String apiKey, @PathVariable Long id) {
        return notificationService.ignore(apiKey, id);
    }
}
