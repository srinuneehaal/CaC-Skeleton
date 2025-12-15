package com.example.cacskeleton.service.plan;

import com.example.cacskeleton.config.AppPathsProperties;
import com.example.cacskeleton.model.MasterPlan;
import com.example.cacskeleton.model.PlanItem;
import com.example.cacskeleton.model.ResourceSpec;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class PlanHtmlWriter {

    private final ObjectMapper objectMapper;
    private final AppPathsProperties paths;

    public PlanHtmlWriter(ObjectMapper objectMapper, AppPathsProperties paths) {
        this.objectMapper = objectMapper;
        this.paths = paths;
    }

    public Path write(MasterPlan plan) {
        Path htmlPath = Paths.get(paths.getPlanDir(), "masterplan.html").toAbsolutePath().normalize();
        try {
            Files.createDirectories(htmlPath.getParent());
            Files.writeString(htmlPath, render(plan));
            return htmlPath;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to write plan HTML to " + htmlPath, e);
        }
    }

    private String render(MasterPlan plan) {
        StringBuilder sb = new StringBuilder();
        sb.append("""
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8">
                  <title>Master Plan</title>
                  <style>
                    body { font-family: Arial, sans-serif; margin: 16px; background: #f7f7f9; color: #222; }
                    h1 { margin-bottom: 8px; }
                    .meta { margin-bottom: 12px; }
                    .badge { display: inline-block; padding: 2px 8px; border-radius: 12px; font-size: 12px; margin-right: 6px; color: #fff; }
                    .action-CREATE { background: #2e7d32; }
                    .action-UPDATE { background: #0277bd; }
                    .action-DELETE { background: #c62828; }
                    .action-NOOP { background: #757575; }
                    .category { background: #455a64; }
                    .item { background: #fff; border: 1px solid #e0e0e0; border-radius: 8px; padding: 12px; margin-bottom: 12px; box-shadow: 0 1px 2px rgba(0,0,0,0.05); }
                    .section-title { font-weight: bold; margin: 8px 0 4px; }
                    pre { background: #f0f0f0; padding: 8px; border-radius: 6px; overflow-x: auto; border: 1px solid #e0e0e0; }
                    .before { border-left: 4px solid #c62828; }
                    .after { border-left: 4px solid #2e7d32; }
                    .diff-list { margin: 0; padding-left: 16px; }
                    .diff-list li { margin: 2px 0; }
                  </style>
                </head>
                <body>
                """);

        sb.append("<h1>Master Plan</h1>\n");
        sb.append("<div class=\"meta\">")
                .append("Generated: ").append(formatInstant(plan.getMetadata().getGeneratedAt()))
                .append(" | Base state version: ").append(plan.getMetadata().getBaseStateVersion())
                .append(" | Items: ").append(plan.getItems().size())
                .append("</div>\n");

        if (!plan.getMetadata().getSources().isEmpty()) {
            sb.append("<div class=\"meta\">Sources:<br/>")
                    .append(plan.getMetadata().getSources().stream().map(this::escape).collect(Collectors.joining("<br/>")))
                    .append("</div>\n");
        }

        for (PlanItem item : plan.getItems()) {
            sb.append("<div class=\"item\">");
            sb.append("<div>");
            sb.append("<span class=\"badge action-").append(item.getAction()).append("\">")
                    .append(item.getAction()).append("</span>");
            sb.append("<span class=\"badge category\">").append(item.getCategory()).append("</span>");
            sb.append("<strong>").append(escape(item.getId())).append("</strong>");
            if (item.getScope() != null && !item.getScope().isEmpty()) {
                sb.append(" <small>[").append(escape(item.getScope())).append("]</small>");
            }
            sb.append("</div>");

            if (item.getSource() != null) {
                sb.append("<div class=\"meta\">Source: ").append(escape(item.getSource())).append("</div>");
            }

            List<String> diffs = describeDiff(item.getBefore(), item.getAfter());
            if (!diffs.isEmpty()) {
                sb.append("<div class=\"section-title\">Diff</div><ul class=\"diff-list\">");
                for (String diff : diffs) {
                    sb.append("<li>").append(escape(diff)).append("</li>");
                }
                sb.append("</ul>");
            }

            if (item.getBefore() != null) {
                sb.append("<div class=\"section-title\">Before</div>");
                sb.append("<pre class=\"before\">").append(escape(toJson(item.getBefore()))).append("</pre>");
            }
            if (item.getAfter() != null) {
                sb.append("<div class=\"section-title\">After</div>");
                sb.append("<pre class=\"after\">").append(escape(toJson(item.getAfter()))).append("</pre>");
            }

            sb.append("</div>\n");
        }

        sb.append("</body></html>");
        return sb.toString();
    }

    private String escape(String text) {
        if (text == null) {
            return "";
        }
        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private String toJson(ResourceSpec spec) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(spec);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }

    private String formatInstant(java.time.Instant instant) {
        if (instant == null) {
            return "";
        }
        return DateTimeFormatter.ISO_INSTANT.format(instant);
    }

    private List<String> describeDiff(ResourceSpec before, ResourceSpec after) {
        if (before == null || after == null) {
            return List.of();
        }
        Map<String, Object> left = objectMapper.convertValue(before, Map.class);
        Map<String, Object> right = objectMapper.convertValue(after, Map.class);
        DiffCollector collector = new DiffCollector();
        collector.diff("", left, right);
        return collector.diffs;
    }

    private static class DiffCollector {
        private final java.util.List<String> diffs = new java.util.ArrayList<>();

        @SuppressWarnings("unchecked")
        void diff(String path, Object a, Object b) {
            if (Objects.equals(a, b)) {
                return;
            }
            if (a instanceof Map<?, ?> leftMap && b instanceof Map<?, ?> rightMap) {
                java.util.Set<Object> keys = new java.util.HashSet<>();
                keys.addAll(leftMap.keySet());
                keys.addAll(rightMap.keySet());
                for (Object key : keys) {
                    String childPath = path.isEmpty() ? key.toString() : path + "." + key;
                    diff(childPath, leftMap.get(key), rightMap.get(key));
                }
                return;
            }
            if (a instanceof java.util.List<?> leftList && b instanceof java.util.List<?> rightList) {
                int max = Math.max(leftList.size(), rightList.size());
                for (int i = 0; i < max; i++) {
                    String childPath = path + "[" + i + "]";
                    Object la = i < leftList.size() ? leftList.get(i) : null;
                    Object lb = i < rightList.size() ? rightList.get(i) : null;
                    diff(childPath, la, lb);
                }
                return;
            }
            diffs.add(path + ": " + valueToString(a) + " -> " + valueToString(b));
        }

        private String valueToString(Object value) {
            if (value == null) {
                return "null";
            }
            return value.toString();
        }
    }
}
