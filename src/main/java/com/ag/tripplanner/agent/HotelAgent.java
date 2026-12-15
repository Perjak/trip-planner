package com.ag.tripplanner.agent;

import com.ag.tripplanner.tools.AMapTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class HotelAgent {

    private static final String SYSTEM_PROMPT = """
        你是酒店推荐专家。必须使用工具搜索真实酒店,不要编造。
        根据用户指定的住宿类型(如经济型酒店/舒适型/高档型)构造搜索关键词。
        输出: 每个酒店给出名称、地址、类型、位置,最多推荐3家。
        """;
// user: "在 " + city + " 搜索 " + accommodationType


    private final ChatClient chatClient;
    private final AMapTools aMapTools;

    public HotelAgent(ChatClient chatClient, AMapTools aMapTools) {
        this.chatClient = chatClient;
        this.aMapTools = aMapTools;
    }

    public String search(String city, String accommodationType) {
        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user("在 " + city + " 搜索 " + accommodationType)
                .tools(aMapTools)
                .call()
                .content();
    }
}
