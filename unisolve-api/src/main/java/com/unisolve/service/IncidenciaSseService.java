package com.unisolve.service;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
public class IncidenciaSseService {

    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    public SseEmitter suscribir() {
        SseEmitter emitter = new SseEmitter(0L);
        emitters.add(emitter);

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> {
            emitter.complete();
            emitters.remove(emitter);
        });
        emitter.onError(ex -> emitters.remove(emitter));

        try {
            emitter.send(SseEmitter.event()
                    .name("conectado")
                    .data(Map.of("status", "ok", "timestamp", Instant.now().toString())));
        } catch (IOException ex) {
            emitters.remove(emitter);
        }

        return emitter;
    }

    public void notificarCambio(String accion, Integer idIncidencia, String titulo, String estado) {
        Map<String, Object> payload = Map.of(
                "accion", accion,
                "idIncidencia", idIncidencia != null ? idIncidencia : 0,
                "titulo", titulo != null ? titulo : "",
                "estado", estado != null ? estado : "",
                "timestamp", Instant.now().toString()
        );

        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event()
                        .name("incidencia-actualizada")
                        .data(payload));
            } catch (IOException | IllegalStateException ex) {
                emitter.complete();
                emitters.remove(emitter);
            }
        }
    }

    @Scheduled(fixedRate = 25000)
    public void enviarHeartbeat() {
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event().comment("keep-alive"));
            } catch (IOException | IllegalStateException ex) {
                emitter.complete();
                emitters.remove(emitter);
            }
        }
    }
}
