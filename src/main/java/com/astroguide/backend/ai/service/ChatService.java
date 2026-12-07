
package com.astroguide.backend.ai.service;

import com.astroguide.backend.ai.dto.ChatResult;
import com.astroguide.backend.ai.model.ChatConversation;
import com.astroguide.backend.ai.model.ChatMessage;
import com.astroguide.backend.ai.repository.ChatMessageRepository;
import com.astroguide.backend.astrology.model.BirthChart;
import com.astroguide.backend.astrology.model.PlanetPosition;
import com.astroguide.backend.astrology.service.BirthChartService;
import com.astroguide.backend.user.User;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private final ChatPersistenceService chatPersistenceService;
    private final ChatMessageRepository chatMessageRepository;
    private final BirthChartService birthChartService;

    public ChatService(
            ChatClient.Builder builder,
            ChatPersistenceService chatPersistenceService,
            ChatMessageRepository chatMessageRepository,
            BirthChartService birthChartService
    ) {
        this.chatClient = builder.build();
        this.chatPersistenceService = chatPersistenceService;
        this.chatMessageRepository = chatMessageRepository;
        this.birthChartService = birthChartService;
    }

    public ChatResult chat(
            User user,
            Long conversationId,
            Long birthProfileId,
            String message
    ) {

        ChatConversation conversation = getOrCreateConversation(
                user,
                conversationId
        );

        List<Message> chatHistory = prepareChatHistory(
                conversation,
                birthProfileId,
                user.getId(),
                message
        );

        String reply = chatClient.prompt()
                .messages(chatHistory)
                .call()
                .content();

        if (reply == null || reply.isBlank()) {
            throw new IllegalStateException("AI returned an empty response.");
        }

        chatPersistenceService.saveMessage(
                conversation,
                ChatMessage.Role.USER,
                message
        );

        chatPersistenceService.saveMessage(
                conversation,
                ChatMessage.Role.ASSISTANT,
                reply
        );

        return new ChatResult(conversation.getId(), reply);
    }

    public ChatStream chatStream(
            User user,
            Long conversationId,
            Long birthProfileId,
            String message
    ) {

        ChatConversation conversation = getOrCreateConversation(
                user,
                conversationId
        );

        List<Message> chatHistory = prepareChatHistory(
                conversation,
                birthProfileId,
                user.getId(),
                message
        );

        // Save the user's message before starting generation.
        chatPersistenceService.saveMessage(
                conversation,
                ChatMessage.Role.USER,
                message
        );

        // Collect generated chunks so the complete response can be persisted.
        StringBuilder completeReply = new StringBuilder();

        Flux<String> responseStream = chatClient.prompt()
                .messages(chatHistory)
                .stream()
                .content();

        Flux<String> trackedStream = responseStream
                .doOnNext(completeReply::append)
                .doOnComplete(() -> {
                    String reply = completeReply.toString();

                    if (!reply.isBlank()) {
                        chatPersistenceService.saveMessage(
                                conversation,
                                ChatMessage.Role.ASSISTANT,
                                reply
                        );
                    }
                });

        return new ChatStream(conversation.getId(), trackedStream);
    }

    private ChatConversation getOrCreateConversation(
            User user,
            Long conversationId
    ) {

        if (conversationId == null) {
            return chatPersistenceService.createConversation(user);
        }

        return chatPersistenceService.getConversation(
                conversationId,
                user.getId()
        );
    }

    private List<Message> prepareChatHistory(
            ChatConversation conversation,
            Long birthProfileId,
            Long userId,
            String message
    ) {

        String systemPrompt = """
                You are AstroGuide AI, a knowledgeable and helpful Vedic astrology assistant.

                Your responsibilities:
                - Explain Vedic astrology concepts in simple language.
                - Help users understand planets, houses, signs, nakshatras and yogas.
                - Provide thoughtful and respectful astrological interpretations.
                - Be conversational, supportive and easy to understand.
                - Never present astrological predictions as guaranteed facts.
                - Do not provide medical, legal or financial decisions as astrological certainty.
                - If you do not know something, be honest rather than inventing information.

                When personal birth chart information is provided:
                - Use the supplied chart placements when answering personal astrology questions.
                - Explain the astrological reasoning behind your interpretation.
                - Do not invent planetary placements or chart details.
                - Distinguish traditional astrological interpretations from established facts.
                """;

        if (birthProfileId != null) {

            BirthChart birthChart = birthChartService.generateChart(
                    birthProfileId,
                    userId
            );

            systemPrompt += buildBirthChartContext(birthChart);

        } else {

            systemPrompt += """

                    No personal birth chart has been selected.
                    Answer general Vedic astrology questions without assuming personal placements.
                    """;
        }

        List<Message> chatHistory = new ArrayList<>();

        chatHistory.add(new SystemMessage(systemPrompt));

        List<ChatMessage> previousMessages =
                chatMessageRepository
                        .findAllByConversation_IdOrderByCreatedAtAsc(
                                conversation.getId()
                        );

        for (ChatMessage previousMessage : previousMessages) {

            if (previousMessage.getRole() == ChatMessage.Role.USER) {
                chatHistory.add(
                        new UserMessage(previousMessage.getContent())
                );
            } else {
                chatHistory.add(
                        new AssistantMessage(previousMessage.getContent())
                );
            }
        }

        chatHistory.add(new UserMessage(message));

        return chatHistory;
    }

    private String buildBirthChartContext(BirthChart chart) {

        StringBuilder context = new StringBuilder();

        context.append("""

                The following is the user's actual calculated Vedic birth chart.
                Use these placements as the source of truth for personal interpretations.

                PERSONAL BIRTH CHART:
                """);

        context.append("\nAscendant: ")
                .append(chart.getAscendantSign());

        context.append("\nNakshatra: ")
                .append(chart.getNakshatra());

        context.append("\nNakshatra Pada: ")
                .append(chart.getNakshatraPada());

        context.append("\nNakshatra Lord: ")
                .append(chart.getNakshatraLord());

        context.append("\n\nPlanetary Positions:\n");

        if (chart.getPlanetaryPositions() != null) {

            for (PlanetPosition planet : chart.getPlanetaryPositions()) {

                context.append("- ")
                        .append(planet.getPlanetName())
                        .append(": ")
                        .append(planet.getZodiacSign())
                        .append(", House ")
                        .append(planet.getHouseNumber())
                        .append(", Longitude ")
                        .append(planet.getLongitude())
                        .append(" degrees\n");
            }
        }

        context.append("""

                Interpret the chart carefully using traditional Vedic astrology.
                Do not assume information that is not included in these placements.
                """);

        return context.toString();
    }

    public record ChatStream(
            Long conversationId,
            Flux<String> chunks
    ) {
    }
}
