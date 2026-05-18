package org.example.ragent.demo.invoke;

import dev.langchain4j.memory.ChatMemory;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(name = "ragent.demo.spring-ai.enabled", havingValue = "true")
public class SpringAiInvoke implements CommandLineRunner {

    @Resource(name = "dashScopeChatModel")
    private ChatModel dashscopeChatModel;

    @Override
    public void run(String... args) {

        try {
            AssistantMessage output = dashscopeChatModel.call(new Prompt("你是一只猫娘"))
                    .getResult()
                    .getOutput();
            String text = output.getText();
            log.info("Spring AI ??: {}", text);
            System.out.println("Spring AI ??: " + text);
        } catch (Exception e) {
            log.error("Spring AI ????", e);
        }
    }
}
