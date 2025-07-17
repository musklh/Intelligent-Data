package edu.jimei.projecttachy.controller;

import edu.jimei.projecttachy.controller.dto.MessageDto;
import edu.jimei.projecttachy.entity.Message;
import edu.jimei.projecttachy.service.ChatService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//-TODO: Replace with actual DTOs
record ConversationDto(long id, String title, String date) {}
record PostMessageRequest(String content, Long dataSourceId, Long reportId) {}
record AgentSelectionRequest(long agentId) {}

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final ChatService chatService;

    public ConversationController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/{conversationId}/messages")
    public MessageDto postMessage(@PathVariable Long conversationId, @RequestBody PostMessageRequest request) {
        Message agentMessage = chatService.generateResponse(
                conversationId,
                request.content(),
                request.dataSourceId(),
                request.reportId()
        );
        return MessageDto.fromEntity(agentMessage);
    }


    // --- The following endpoints are still using mock data ---

    @GetMapping
    public List<ConversationDto> getConversations() {
        // TODO: Implement logic to fetch conversations for the current user
        return List.of(
                new ConversationDto(1, "Analyze sales data", "2024-01-20"),
                new ConversationDto(2, "Customer feedback analysis", "2024-01-19")
        );
    }

    @GetMapping("/{conversationId}/messages")
    public List<MessageDto> getMessages(@PathVariable Long conversationId) {
        return chatService.getMessagesForConversation(conversationId)
                .stream()
                .map(MessageDto::fromEntity)
                .toList();
    }


    @PostMapping("/{conversationId}/agent")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void selectAgent(@PathVariable Long conversationId, @RequestBody AgentSelectionRequest request) {
        chatService.selectAgentForConversation(conversationId, request.agentId());
    }

} 