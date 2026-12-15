package com.ag.tripplanner.agent;

import com.ag.tripplanner.tools.AMapTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AttractionAgent {

    private final ChatClient chatClient;
    private final AMapTools aMapTools;          // ← final 必须回来

    // Spring 对"唯一的构造器"自动完成注入，不需要 @Autowired
    public AttractionAgent(ChatClient chatClient, AMapTools aMapTools) {
        this.chatClient = chatClient;
        this.aMapTools = aMapTools;             // ← 构造器里必须赋值
    }


    private static final String SYSTEM_PROMPT = """
            你是景点搜索专家。你的任务是根据城市和用户偏好搜索合适的景点。
            
            **重要提示:**
            你必须使用工具来搜索景点!不要自己编造景点信息!
            必须使用工具,不要直接凭记忆回答。
            只列出最相关的 5 个景点,每个景点一行简洁描述,不要展开长段介绍。
            **输出要求:**
            把工具返回的真实景点整理成清单,每个景点包含:
            1. 名称
            2. 地址
            3. 类型
            4. 一句话推荐理由
            """;


    public String search(String city, String preference) {
        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user("请在 " + city + " 搜索适合游览的景点，用户偏好：" + preference)
                .tools(aMapTools)
                .call()
                .content();
    }


}
