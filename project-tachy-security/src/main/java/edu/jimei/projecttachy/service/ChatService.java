package edu.jimei.projecttachy.service;

import edu.jimei.projecttachy.entity.Agent;
import edu.jimei.projecttachy.entity.Conversation;
import edu.jimei.projecttachy.entity.Message;
import edu.jimei.projecttachy.repository.AgentRepository;
import edu.jimei.projecttachy.repository.ConversationRepository;
import edu.jimei.projecttachy.repository.MessageRepository;
import edu.jimei.projecttachy.repository.DataSourceRepository;
import edu.jimei.projecttachy.repository.ReportTaskRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityNotFoundException;

import java.util.List;
import java.util.stream.Collectors;


@Service
public class ChatService {

    private final ChatClient chatClient;
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final AgentRepository agentRepository;
    private final DataSourceRepository dataSourceRepository;
    private final ReportTaskRepository reportTaskRepository;
    private final VectorStore vectorStore;


    public ChatService(ChatClient.Builder chatClientBuilder,
                       ConversationRepository conversationRepository,
                       MessageRepository messageRepository,
                       AgentRepository agentRepository,
                       DataSourceRepository dataSourceRepository,
                       ReportTaskRepository reportTaskRepository,
                       VectorStore vectorStore) {
        this.chatClient = chatClientBuilder.build();
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.agentRepository = agentRepository;
        this.dataSourceRepository = dataSourceRepository;
        this.reportTaskRepository = reportTaskRepository;
        this.vectorStore = vectorStore;
    }

    public List<Message> getMessagesForConversation(Long conversationId) {
        return messageRepository.findByConversationId(conversationId);
    }

    public List<Conversation> getConversationsForUser(Long userId) {
        return conversationRepository.findByUserId(userId);
    }

    @Transactional
    public Message generateResponse(Long conversationId, String userContent, Long dataSourceId, Long reportId) {
        // 1. Find or create the conversation
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseGet(() -> createNewConversation(userContent));

        // 2. Save the user's message
        Message userMessage = new Message();
        userMessage.setConversation(conversation);
        userMessage.setSenderType(Message.SenderType.user);
        userMessage.setContent(userContent);
        messageRepository.save(userMessage);

        // 3. RAG: Retrieve relevant documents from the vector store
        List<Document> similarDocuments = this.vectorStore.similaritySearch(
                SearchRequest.query(userContent).withTopK(3)
        );
        String contextFromDocuments = similarDocuments.stream()
                .map(Document::getContent)
                .collect(Collectors.joining("\n---\n"));

        // 4. Build the system prompt
        String systemPrompt = """
                You are a helpful AI assistant.
                Based on the context below, please answer the user's question.
                If the context does not provide enough information, say that you don't know.
                
                Context:
                {CONTEXT}
                """;
        
        String finalSystemPrompt = systemPrompt.replace("{CONTEXT}", contextFromDocuments);
        
        // 5. Build the prompt with context and call the AI model
        ChatResponse response = chatClient.prompt()
                .system(finalSystemPrompt)
                .user(userContent)
                .call();
        
        String agentContent = response.getResult().getOutput().getContent();

        // 6. Create and save the agent's message
        Message agentMessage = new Message();
        agentMessage.setConversation(conversation);
        agentMessage.setSenderType(Message.SenderType.agent);
        agentMessage.setContent(agentContent);
        return messageRepository.save(agentMessage);
    }

    @Transactional
    public void selectAgentForConversation(Long conversationId, Long agentId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new EntityNotFoundException("Conversation not found with id: " + conversationId));

        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new EntityNotFoundException("Agent not found with id: " + agentId));

        conversation.setAgent(agent);
        conversationRepository.save(conversation);
    }

    @Transactional
    public Conversation createNewConversationForUser(Long userId, String title) {
        Conversation newConversation = new Conversation();
        newConversation.setUserId(userId);
        newConversation.setTitle(title);
        return conversationRepository.save(newConversation);
    }

    private Conversation createNewConversation(String userContent) {
        Conversation newConversation = new Conversation();
        // In a real app, user ID would come from the security context
        newConversation.setUserId(1L); 
        
        String title = userContent.length() > 50 ? userContent.substring(0, 50) + "..." : userContent;
        newConversation.setTitle(title);
        
        return conversationRepository.save(newConversation);
    }
} 