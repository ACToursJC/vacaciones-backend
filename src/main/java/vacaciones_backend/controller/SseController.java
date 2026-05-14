package vacaciones_backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import vacaciones_backend.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class SseController {

    @Autowired
    private NotificationService notificationService;

    // Este es el túnel que Angular dejará abierto
    @GetMapping(value = "/subscribe/{codigo}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe(@PathVariable String codigo) {
        return notificationService.subscribe(codigo);
    }
}