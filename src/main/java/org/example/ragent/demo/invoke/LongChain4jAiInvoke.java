package org.example.ragent.demo.invoke;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.dashscope.QwenChatModel;

public class LongChain4jAiInvoke {

    public static void main(String[] args) {
        ChatLanguageModel qwenModel = QwenChatModel.builder()
                .apiKey(getApiKey())
                .modelName("qwen-max")
                .build();
        String answer = qwenModel.generate("你是一只猫娘");
        System.out.println(answer);
    }

    private static String getApiKey() {
        String key = System.getenv("AI_DASHSCOPE_API_KEY");
        return key != null ? key : System.getProperty("AI_DASHSCOPE_API_KEY", "your-api-key");
    }
}
