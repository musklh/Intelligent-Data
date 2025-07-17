package edu.jimei.projecttachy.service;

import edu.jimei.projecttachy.repository.MessageRepository;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DataScreenService {

    private final MessageRepository messageRepository;

    public DataScreenService(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    public List<Map<String, Object>> getMainScreenData() {
        // --- Chart 1: Total Messages ---
        long totalMessages = messageRepository.count();

        Map<String, Object> title = new HashMap<>();
        title.put("text", "消息总量 (Mock)");
        title.put("subtext", "系统中的消息总数");
        title.put("left", "center");

        Map<String, Object> tooltip = new HashMap<>();
        tooltip.put("trigger", "item");

        Map<String, Object> series = new HashMap<>();
        series.put("name", "消息来源");
        series.put("type", "pie");
        series.put("radius", "50%");
        series.put("data", Arrays.asList(
                Map.of("value", totalMessages, "name", "用户消息"),
                Map.of("value", totalMessages, "name", "AI 回复") // Mock data
        ));
        series.put("emphasis", Map.of(
                "itemStyle", Map.of(
                        "shadowBlur", 10,
                        "shadowOffsetX", 0,
                        "shadowColor", "rgba(0, 0, 0, 0.5)"
                )
        ));


        Map<String, Object> chartOption = new HashMap<>();
        chartOption.put("title", title);
        chartOption.put("tooltip", tooltip);
        chartOption.put("series", Arrays.asList(series));


        // --- Widget Layout Info ---
        Map<String, Object> widget = new HashMap<>();
        widget.put("id", "totalMessagesChart");
        widget.put("x", 0);
        widget.put("y", 0);
        widget.put("w", 4);
        widget.put("h", 4);
        widget.put("option", chartOption);


        return List.of(widget);
    }
} 