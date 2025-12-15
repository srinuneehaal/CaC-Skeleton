package com.example.cacskeleton.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class PayloadComparator {
    private static final Logger log = LoggerFactory.getLogger(PayloadComparator.class);
    private final ObjectMapper objectMapper;

    public PayloadComparator(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public boolean equals(Object left, Object right) {
        if (left == right) {
            return true;
        }
        if (left == null || right == null) {
            return false;
        }
        try {
            ObjectNode l = objectMapper.valueToTree(left);
            ObjectNode r = objectMapper.valueToTree(right);
            return l.equals(r);
        } catch (IllegalArgumentException e) {
            log.warn("Failed to compare payloads: {}", e.getMessage());
            return false;
        }
    }

    public String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize payload: {}", e.getMessage());
            return "";
        }
    }
}
