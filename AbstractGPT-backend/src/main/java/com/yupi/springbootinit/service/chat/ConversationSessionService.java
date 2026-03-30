package com.yupi.springbootinit.service.chat;

import com.alibaba.dashscope.common.Message;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class ConversationSessionService {

    private final ConcurrentMap<String, List<Message>> conversationCache = new ConcurrentHashMap<>();

    public void put(String sessionId, List<Message> messages) {
        conversationCache.put(sessionId, new ArrayList<>(messages));
    }

    public Optional<List<Message>> get(String sessionId) {
        List<Message> messages = conversationCache.get(sessionId);
        if (messages == null) {
            return Optional.empty();
        }
        return Optional.of(new ArrayList<>(messages));
    }

    public void remove(String sessionId) {
        conversationCache.remove(sessionId);
    }
}
