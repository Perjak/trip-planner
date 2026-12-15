package com.ag.tripplanner.controller;

import com.ag.tripplanner.model.TripPlan;
import com.ag.tripplanner.tools.AMapTools;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class AiSmokeController {

    private final ChatClient chatClient;
    private final AMapTools aMapTools;          // ← final 必须回来

    // Spring 对"唯一的构造器"自动完成注入，不需要 @Autowired
    public AiSmokeController(ChatClient chatClient, AMapTools aMapTools) {
        this.chatClient = chatClient;
        this.aMapTools = aMapTools;             // ← 构造器里必须赋值
    }


    @GetMapping("/api/ai/hello")
    public Map<String, String> hello(@RequestParam String name) {
        String reply = chatClient.prompt()
                .user("用一句话向 " + name + " 打招呼，并提醒 TA 出行计划要趁早做")
                .call()
                .content();
        return Map.of("reply", reply);
    }


    @GetMapping("/api/map/weather-smoke")
    public Map<String, String> weatherSmoke(String city) {
        String reply =chatClient.prompt()
                .user(city  + "现在天气怎么样")
                .tools(aMapTools)
                .call().content();
        return Map.of("reply", reply);
    }

    // B. 工具链测试：经过 LLM，验证"LLM 点名 → 框架反射调用 → 结果回流"
    @GetMapping("/api/ai/weather-test")
    public Map<String, String> weatherTest(@RequestParam String city) {
        String reply = chatClient.prompt()
                .user(city + "现在天气怎么样？")
                .tools(aMapTools)                 // ← 把工具递给 LLM
                .call()
                .content();
        return Map.of("reply", reply);
    }

    @GetMapping("/api/map/adcode-smoke")
    public String adcodeSmoke(@RequestParam String city) {
        return aMapTools.getAdcode(city);
    }

    /**
     * 搜索工具冒烟测试
     * @param city
     * @param keyword
     * @return
     */

    @GetMapping("/api/map/poi-smoke")
    public String poiSmoke(@RequestParam String city, @RequestParam String keyword) {
        return aMapTools.getPoiSearch(keyword, city);
    }


    @GetMapping("/api/ai/poi-test")
    public Map<String, String> poiTest(@RequestParam @NotBlank String city, @RequestParam @NotBlank String pref) {
        String prompt = String.format("我想在 %s 找 %s 相关的景点，帮我找几个真实的", city, pref );
        String reply = chatClient.prompt()
                .user(prompt)
        .tools(aMapTools)
        .call().content();
        return Map.of("reply", reply);
    }

    @GetMapping("/api/ai/struct-test")
    public TripPlan structTest(@RequestParam String city) {
        return chatClient.prompt()
                .user("为 " + city + " 生成一个 2 天的旅行计划：每天安排 2 个景点、早中晚三餐、给出预算")
                .call()
                .entity(TripPlan.class);     // ← 新主角
        // 注意：不需要在提示词里写"请输出JSON格式"——entity() 自动附加格式指令
    }


}
