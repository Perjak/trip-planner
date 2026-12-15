package com.ag.tripplanner.tools;

import com.ag.tripplanner.model.amap.response.geo.GeoRes;
import com.ag.tripplanner.model.amap.response.poi.PoiResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;



@Service
@Slf4j
public class AMapTools {
    private String apiKey;
    private final RestClient restClient;  // ← 改成 final
    public final ObjectMapper objectMapper;

    public AMapTools(@Value("${amap.api-key}") String apiKey) {   // ← 别忘了 amap 不是 amp
        this.apiKey = apiKey;
        this.restClient = RestClient.builder()
                .baseUrl("https://restapi.amap.com")
                .build();
        this.objectMapper = new ObjectMapper();
    }
    @Tool(description = "查询中国城市的实时天气，返回温度、天气现象、风向风力，")
    public String getWeather(
            @ToolParam(description = "6位行政区划编码(adcode)，例如：110000") String city
    ) {
        return restClient.get().uri(uriBuilder -> uriBuilder
                .path("/v3/weather/weatherInfo")
                .queryParam("city", city)
                .queryParam("key", apiKey)
                .queryParam("extensions", "base").build()).retrieve()
                .body(String.class);
    }

    @Tool(description = "将中文城市名转换为行政区划编码(adcode)。若用户输入已经是6位数字编码，则无需调用本工具")
    public String getAdcode(@ToolParam(description = "中文城市名，例如：北京") String cityName) {
        log.info("调用获取地理接口");
        GeoRes json = restClient.get().uri(uriBuilder -> uriBuilder
                        .path("/v3/geocode/geo")
                        .queryParam("address", cityName)
                        .queryParam("key", apiKey)
                        .build()).retrieve()
                .body(GeoRes.class);
        if (json != null && json.info().equalsIgnoreCase("ok")) {
            log.info(json.info());
            return json.geocodes().isEmpty() ? "" : json.geocodes().get(0).adcode();
        }
        return "";
    }

    @Tool(description = "按关键词搜索指定城市内的兴趣点(POI)，如景点、酒店、餐厅。返回名称、类型、地址、经纬度和POI ID")
    public String getPoiSearch(@ToolParam(description = "搜索关键词，例如：博物馆、历史文化景点、经济型酒店") String keywords,
                               @ToolParam(description = "中文城市名，例如：北京") String city) {
        log.info("调用poi 查询接口");
        return restClient.get().uri(uriBuilder -> uriBuilder
                        .path("/v3/place/text")
                        .queryParam("keywords", keywords)
                        .queryParam("city", city)
                        .queryParam("key", apiKey)
                        .queryParam("citylimit", true)
                        .build()).retrieve()
                .body(String.class);
    }
}
