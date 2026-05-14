package vacaciones_backend.service;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class NotificationService {
    // Guardamos los suscriptores activos (DNI -> Emitter)
    private final Map<String, SseEmitter> emitters = new ConcurrentHashMap<>();

    public SseEmitter subscribe(String codigo) {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE); // Conexión permanente
        this.emitters.put(codigo, emitter);

        emitter.onCompletion(() -> this.emitters.remove(codigo));
        emitter.onTimeout(() -> this.emitters.remove(codigo));

        return emitter;
    }

    public void notifyUser(String codigo, Object message) {
        if (emitters.containsKey(codigo)) {
            try {
                // Es vital enviar el evento como un objeto SseEmitter.event()
                emitters.get(codigo).send(SseEmitter.event().data(message));
            } catch (IOException e) {
                emitters.remove(codigo);
            }
        }
    }

    public void notifyAdmins(Object message) {
        emitters.forEach((codigo, emitter) -> {
            try {
                emitter.send(SseEmitter.event().data(message));
            } catch (IOException e) {
                emitters.remove(codigo);
            }
        });
    }
}