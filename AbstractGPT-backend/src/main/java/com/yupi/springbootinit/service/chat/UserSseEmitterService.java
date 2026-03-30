package com.yupi.springbootinit.service.chat;

import com.yupi.springbootinit.common.ErrorCode;
import com.yupi.springbootinit.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class UserSseEmitterService {

    private static final long SSE_TIMEOUT_MILLIS = 600000L;

    private final ConcurrentMap<Long, SseEmitter> emitters = new ConcurrentHashMap<>();

    public SseEmitter register(Long userId) throws IOException {
        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT_MILLIS);
        SseEmitter previous = emitters.put(userId, emitter);
        if (previous != null) {
            previous.complete();
        }
        emitter.onCompletion(() -> emitters.remove(userId));
        emitter.onTimeout(() -> emitters.remove(userId));
        emitter.onError(ex -> emitters.remove(userId));
        emitter.send(SseEmitter.event().name("open").data("CONNECTED"));
        return emitter;
    }

    public SseEmitter getRequiredEmitter(Long userId) {
        SseEmitter emitter = emitters.get(userId);
        if (emitter == null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "SSE连接未建立");
        }
        return emitter;
    }

    public void complete(Long userId) {
        SseEmitter emitter = emitters.remove(userId);
        if (emitter != null) {
            emitter.complete();
        }
    }

    public void completeWithError(Long userId, Throwable throwable) {
        SseEmitter emitter = emitters.remove(userId);
        if (emitter != null) {
            emitter.completeWithError(throwable);
        }
    }
}
