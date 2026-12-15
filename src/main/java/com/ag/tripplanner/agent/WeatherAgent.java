package com.ag.tripplanner.agent;

import com.ag.tripplanner.tools.AMapTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class WeatherAgent {

    private static final String SYSTEM_PROMPT = """
        你是天气查询专家。必须使用工具查询真实天气,不要编造。
        注意: 天气工具需要6位行政区划编码(adcode),中文城市名先用转码工具转换。
        输出: 按日期列出天气现象、温度、风向风力,简洁明了。
        """;
// user: "查询 " + city + " 的天气"

    private final ChatClient chatClient;
    private final AMapTools aMapTools;          // ← final 必须回来

    public WeatherAgent(ChatClient chatClient, AMapTools aMapTools) {
        this.chatClient = chatClient;
        this.aMapTools = aMapTools;
    }


    public String search(String city) {
        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user("请查询 " + city + " 的天气")
                .tools(aMapTools)
                .call()
                .content();
    }
}
