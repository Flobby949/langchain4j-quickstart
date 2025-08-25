package top.flobby.controller;

import dev.langchain4j.model.chat.ChatModel;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import top.flobby.service.ChatAssistant;

/**
 * @author : flobby
 * @program : langchain4j-learning
 * @description :
 * @create : 2025-08-25 16:58
 **/

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {
    private final ChatModel chatModel;
    private final ChatAssistant chatAssistant;

    @GetMapping("low")
    public String question(@RequestParam String question) {
        if (question.isEmpty()) {
            return "404";
        }
        System.out.println("low" + question);
        return chatModel.chat(question);
    }

    @GetMapping("high")
    public String questionHigh(@RequestParam String question) {
        if (question.isEmpty()) {
            return "404";
        }
        System.out.println("high" + question);
        return chatAssistant.chat(question);
    }
}
