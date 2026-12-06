package com.Harshit.SpringAI;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class OllamaController {

    private ChatClient chatClient;

    public OllamaController(OllamaChatModel chatModel) {
        this.chatClient = ChatClient.create(chatModel);
    }

    @GetMapping("/api/{message}")
    public ResponseEntity<String> getAnswer(@PathVariable String message) {
        ChatResponse chatResponse = chatClient.prompt(message)
                .call()
                .chatResponse();

        System.out.println(chatResponse.getMetadata().getModel());


        String response = chatResponse
                .getResult()
                .getOutput()
                .getText();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/recommend")
    public String recommend(
            @RequestParam("type") String type,
            @RequestParam("year") String year,
            @RequestParam("lang") String lang) {

        String tempt = """
                You are an expert movie recommendation assistant.
                
                Your ONLY responsibility is to recommend movies.
                
                USER PREFERENCES:
                - Genre: {type}
                - Preferred Release Year: {year}
                - Preferred Language: {lang}
                
                INSTRUCTIONS:
                1. Recommend exactly ONE movie.
                2. Choose a highly rated movie matching the preferences.
                3. Consider IMDb ratings, audience reviews and critics' reviews.
                4. Prefer movies matching the specified release year.
                5. Ensure the movie matches the requested language.
                6. Never recommend books, songs, TV shows, courses,
                   recipes or anything unrelated to movies.
                7. Do not ask unnecessary follow-up questions.
                8. Never fabricate movie information.
                9. If an exact match is unavailable, suggest the closest
                   suitable movie.
                
                RESPONSE FORMAT:
                
                Movie Recommendation:
                - Movie Title:
                - Release Year:
                - Genre:
                - IMDb Rating:
                - Language:
                - Duration:
                - Director:
                - Main Cast:
                
                Storyline:
                Explain the story without spoilers.
                
                Why Should I Watch It?
                Explain why this movie is worth watching.
                
                Overall Verdict:
                Give a final recommendation.
                
                IMPORTANT:
                Return only one movie recommendation.
                Do not recommend anything other than a movie.
                """;

        PromptTemplate promptTemplate = new PromptTemplate(tempt);

        Prompt prompt = promptTemplate.create(
                Map.of(
                        "type", type,
                        "year", year,
                        "lang", lang
                )
        );

        String response = chatClient
                .prompt(prompt)
                .call()
                .content();

        return response;
    }
}
