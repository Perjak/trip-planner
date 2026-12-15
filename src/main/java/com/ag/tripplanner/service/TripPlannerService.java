package com.ag.tripplanner.service;

import com.ag.tripplanner.agent.AttractionAgent;
import com.ag.tripplanner.agent.HotelAgent;
import com.ag.tripplanner.agent.WeatherAgent;
import com.ag.tripplanner.model.TripPlan;
import com.ag.tripplanner.model.TripRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.concurrent.*;

@Service
@Slf4j
public class TripPlannerService {
    private final AttractionAgent attractionAgent;
    private final WeatherAgent weatherAgent;
    private final HotelAgent hotelAgent;
    private final ChatClient chatClient;
    private final FallbackPlanService fallbackPlanService;
    private final Executor executor;
    private static final  String PLANNER_AGENT_PROMPT = """
                你是行程规划专家。你的任务是根据景点信息和天气信息,生成详细的旅行计划。
                **重要提示:**
                1. 每一天的天气信息
                2. 温度必须是纯数字(不要带°C等单位)
                3. 每天安排2-3个景点
                4. 考虑景点之间的距离和游览时间
                5. 每天必须包含早中晚三餐
                6. 提供实用的旅行建议
                7. **必须包含预算信息**:
                   - 景点门票价格
                   - 餐饮预估费用
                   - 酒店预估费用
                   - 预算汇总包含各项总费用
                """;


    public TripPlannerService(
            AttractionAgent attractionAgent,
            WeatherAgent weatherAgent,
                              HotelAgent hotelAgent,
                              ChatClient chatClient,
                              FallbackPlanService fallbackPlanService,
                              @Qualifier("agentExecutor") Executor executor
                              ) {
        this.attractionAgent = attractionAgent;
        this.weatherAgent = weatherAgent;
        this.hotelAgent = hotelAgent;
        this.chatClient = chatClient;
        this.fallbackPlanService = fallbackPlanService;
        this.executor = executor;

    }

    public TripPlan plan(TripRequest request) {
        try {
            CompletableFuture<String> attractionFuture = safeSupply(
                    () -> attractionAgent.search(request.city(), prefs(request)));
            CompletableFuture<String> weatherFuture = safeSupply(
                    () -> weatherAgent.search(request.city()));
            CompletableFuture<String> hotelsFuture = safeSupply(
                    () ->  hotelAgent.search(request.city(), request.accommodation()));
            CompletableFuture<String> plannerPromptFuture = CompletableFuture.allOf(attractionFuture, weatherFuture, hotelsFuture)
                    .thenApply(v -> {
                        String attraction = attractionFuture.join();
                        String weather = weatherFuture.join();
                        String hotels = hotelsFuture.join();
                       return buildPlannerPrompt(request, attraction, weather, hotels);
                    } )
                    .orTimeout(100, TimeUnit.SECONDS);;
            String plannerPrompt = plannerPromptFuture.join();

            return chatClient.prompt()
                    .system(PLANNER_AGENT_PROMPT)
                    .user(plannerPrompt)
                    .call()
                    .entity(TripPlan.class);
        }catch (Exception e){
            log.error("旅行计划生成失败,启用兜底计划: {}", e.getMessage(), e);
            return fallbackPlanService.createFallback(request);
        }


    }

    private String buildPlannerPrompt(TripRequest r, String attractions, String weather, String hotels) {
        String extra = r.freeTextInput() == null || r.freeTextInput().isBlank()
                ? "" : "\n**额外要求:**\n" + r.freeTextInput();

        return """
            请根据以下信息生成 %s 的 %d 天旅行计划：

            **基本信息:**
            - 城市: %s
            - 日期: %s 至 %s
            - 交通方式: %s
            - 住宿类型: %s
            - 偏好: %s
            %s

            **景点搜索材料:**
            %s

            **天气搜索材料:**
            %s

            **酒店搜索材料:**
            %s

            **硬性规则:**
            1. 严格使用给定日期排行程,禁止自造日期
            2. day_index 从 0 开始
            3. 景点和酒店只能从上面材料中选择,禁止编造
            4. 每天安排 2~3 个景点、早中晚三餐各一,并给出预估费用
            5. weather_info 必须覆盖每一天
            """.formatted(
                r.city(), r.travelDays(),
                r.city(), r.startDate(), r.endDate(),
                r.transportation(), r.accommodation(),
                prefs(r), extra,
                attractions, weather, hotels);
    }


    private String prefs(TripRequest r) {
        return r.preferences().isEmpty() ? "无特别偏好" : String.join("、", r.preferences());
    }

    // 通用包装：超时/异常 → 返回占位材料，而不是抛出
    private CompletableFuture<String> safeSupply(java.util.function.Supplier<String> task) {
        return CompletableFuture.supplyAsync(task, executor)
                .orTimeout(90, TimeUnit.SECONDS)
                .exceptionally(ex -> {
                    log.warn("Agent 调用失败,降级为占位材料: {}", ex.getMessage());
                    return "该部分信息暂时不可用,请在缺少此信息的情况下继续规划,不要编造。";
                });
    }

}
