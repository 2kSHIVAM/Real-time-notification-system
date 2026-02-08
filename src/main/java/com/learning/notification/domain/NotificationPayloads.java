package com.learning.notification.domain;


import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

public class NotificationPayloads {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static ObjectNode commentPayload(Long postId, Long commenterId) {
        ObjectNode node = mapper.createObjectNode();
        node.put("postId", postId);
        node.put("commenterId", commenterId);
        return node;
    }
}
