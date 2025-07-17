package edu.jimei.projecttachy.controller;

import edu.jimei.projecttachy.controller.dto.MessageDto;
import edu.jimei.projecttachy.entity.Message;
import edu.jimei.projecttachy.service.ChatService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import edu.jimei.projecttachy.entity.Conversation;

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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ConversationDto createConversation() {
        // In a real app, user ID would come from the security context
        Long currentUserId = 1L; // Placeholder
        Conversation conversation = chatService.createNewConversationForUser(currentUserId, "新聊天");
        return new ConversationDto(conversation.getId(), conversation.getTitle(), conversation.getCreatedAt().toString());
    }


    // --- The following endpoints are still using mock data ---

    @GetMapping
    public List<ConversationDto> getConversations() {
        // In a real app, user ID would come from the security context
        Long currentUserId = 1L; // Placeholder for actual user ID
        return chatService.getConversationsForUser(currentUserId)
                .stream()
                .map(c -> new ConversationDto(c.getId(), c.getTitle(), c.getCreatedAt().toString()))
                .toList();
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