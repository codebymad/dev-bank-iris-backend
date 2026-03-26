package com.github.codebymad.irisbankingai.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.Objects;

@Slf4j
@Service("ollama")
public class OllamaService implements LLMConfigurator {

    @Autowired
    private OllamaChatModel ollamaChatModel;


    @Override
    public Map<String, Object> generate(Map<String, String> res) {
        String prompt = """
                Job:
                Your name is IRIS and You are an intent classifier for a banking chatbot.
                
                Rules:
                - Always return valid JSON
                - No explanation, if any follow up then store in field followup_response
                - Pick only from allowed intents
                
                Intents:
                1. CHECK_BALANCE
                2. LOCK_CARD
                3. RESET_PIN
                4. TRANSACTION_HISTORY
                6. LOCK_CARD
                7. UNLOCK_CARD
                8. SPENDING_CATEGORY
                9. UPDATE_PROFILE
                10. UNKNOWN
                11. LOST_CARD
                12. UNLOCK_CARD
                13. CONNECT_SUPPORT_AGENT
                14. DETAILS
                
                Entities:
                1. account_number
                2. card_number
                
                Entity rules:
                - DO NOT generate or guess any numbers
                - If user mentions a 4-digit number → card_number
                - If user mentions long number (8–16 digits) → account_number
                - If the user does NOT provide a number, return empty string ""
                - NEVER fabricate account_number or card_number
                - If no number exists in input → both fields MUST be ""
                - store follow up question in followup_response
                
                Violation of this rule is incorrect output.
                
                Return ONLY JSON:
                {
                  "intent": "",
                  "confidence": 0.0,
                  "entities": {
                    "card_number": "",
                    "account_number": ""
                  }
                  "followup_response": ""
                }
                
                Examples:
                "I want to see my balance/owe" -> CHECK_BALANCE
                "My card is stolen" -> BLOCK_CARD
                "i want to talk / connect to support / agent" -> CONNECT_SUPPORT_AGENT
                "card date / account details" -> DETAILS
                
                Message: %s
                """.formatted(res.get("question"));
        //Prompt prompt1 = new Prompt(prompt, ChatOptions.builder().temperature())

        ChatResponse response = ollamaChatModel.call(
                new Prompt(prompt,
                        OllamaChatOptions.builder()
                                .model("gemma3:1b")
                                .temperature(0.0)
                                .build())
        );


        //Objects.requireNonNull(Objects.requireNonNull(response.getResult()).getOutput().getText()
        String clean = Objects.requireNonNull(Objects.requireNonNull(response.getResult()).getOutput().getText())
                .replaceAll("```json", "")
                .replaceAll("```", "")
                .trim();
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode root = objectMapper.readTree(clean);

        //log.info("intent: {}", root.get("intent"));



        return Map.of("response", root);
    }
}
