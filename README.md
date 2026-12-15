# trip-planner — HelloAgents 智能旅行规划助手

基于 **Spring Boot 4 + Spring AI 2** 的多智能体旅行规划系统（hello-agents 第 13 章 Java 移植版）。三个 LLM 智能体并行调用高德地图真实数据，由规划智能体汇总生成结构化旅行计划，前端地图可视化展示。

## ✨ 功能特性

- **多智能体流水线**：景点 / 天气 / 酒店 3 个工具型智能体 `CompletableFuture` 并行检索，行程规划智能体汇总生成 2~N 天结构化计划（景点、三餐、酒店、天气、预算）
- **原生 Function Calling**：`@Tool` 注解直连高德 Web 服务（POI 搜索 / 地理编码 / 实时天气），无需 MCP 或手搓调用协议
- **结构化输出**：`ChatClient.entity(TripPlan.class)` 让 LLM 直接产出强类型 Java 对象，替代手工 JSON 提取
- **分级降级**：单个智能体失败 → 材料占位继续规划；规划失败 → 全盘兜底计划，接口永远 HTTP 200
- **超时保护**：`orTimeout` 兜住每一段 LLM 调用，不会因上游卡死而无限等待
- **契约兼容**：响应字段名与原 Python 版严格一致（snake_case），原 Vue 前端零改动接入

## 🏗 架构

```
Vue3 前端 (:5173)
    │ POST /api/trip/plan
    ▼
Spring Boot (:8080)
    │
    ├─ TripPlannerService（编排）
    │   ① AttractionAgent ─┐
    │   ② WeatherAgent    ─┤ CompletableFuture 并行
    │   ③ HotelAgent      ─┘
    │        │  @Tool → 高德 Web API（POI搜索/地理编码/天气）
    │   ④ PlannerAgent（汇总材料 → entity(TripPlan.class)）
    │        │ 失败 → FallbackPlanService（占位计划）
    ▼
TripPlanResponse（JSON 契约与原 Python 版一致）
```

## 🔧 技术栈

| 分类 | 技术 |
|---|---|
| 后端 | JDK 17 · Spring Boot 4.2 · Spring AI 2.1（spring-ai-bom + spring-ai-alibaba-bom） |
| 模型 | 阿里云百炼（OpenAI 兼容模式），默认 `deepseek-v4.1-flash-1017` |
| 地图 | 高德 Web 服务 API（POI / 地理编码 / 天气） |
| 前端 | Vue 3 + TypeScript + Vite + 高德 JS API 2.0（不在本仓库，见下方「前端」一节） |

## 🚀 快速开始

### 后端

环境要求：JDK 17+、Maven 3.9+、[高德 Web 服务 Key](https://console.amap.com)、[阿里云百炼 API Key](https://bailian.console.aliyun.com)

```bash
# 配置环境变量（或在 IDEA Run Configuration 中设置）
export DASHSCOPE_API_KEY=你的百炼Key
export AMAP_API_KEY=你的高德Web服务Key

mvn spring-boot:run          # 或 IDEA 直接启动 TripPlannerApplication
```

模型 / Key 等配置见 `src/main/resources/application.yml`；模型名可在 `spring.ai.openai.chat.model` 处替换（百炼上任意已开通模型均可）。

### 前端

前端代码不在本仓库，请从 [hello-agents](https://github.com/datawhalechina/hello-agents) 主仓库获取（`code/chapter13/helloagents-trip-planner/frontend`）：

```bash
git clone https://github.com/datawhalechina/hello-agents.git
cd hello-agents/code/chapter13/helloagents-trip-planner/frontend
npm install
cp .env.example .env         # 填入 VITE_AMAP_WEB_JS_KEY（高德控制台申请 Web端(JS API) 类型 Key）
npm run dev                  # 浏览器打开 http://localhost:5173
```

> 启动前两处调整：`src/services/api.ts` 的请求地址改为 `http://localhost:8080`（原版指向 Python 后端的 8000 端口）；本仓库后端需先启动。

## 📡 API

### 生成旅行计划

```bash
curl -X POST http://localhost:8080/api/trip/plan \
  -H 'Content-Type: application/json' \
  -d '{
    "city": "北京",
    "start_date": "2026-12-20",
    "end_date": "2026-12-22",
    "travel_days": 3,
    "transportation": "公共交通",
    "accommodation": "经济型酒店",
    "preferences": ["历史文化"]
  }'
```

响应（节选）：

```json
{
  "success": true,
  "message": "旅行计划生成成功",
  "data": {
    "city": "北京",
    "days": [ { "date": "2026-12-20", "day_index": 0, "attractions": [...], "meals": [...], "hotel": {...} } ],
    "weather_info": [...],
    "budget": { "total": 1405 }
  }
}
```

其余接口：`GET /api/trip/health`（健康检查）；`/api/map/*`、`/api/ai/*` 为开发期冒烟 / 调试端点。

## 📁 项目结构

```
src/main/java/com/ag/tripplanner/
├── controller/    # TripController、冒烟调试端点
├── agent/         # AttractionAgent / WeatherAgent / HotelAgent（system prompt + tools）
├── service/       # TripPlannerService（编排）、FallbackPlanService（兜底）
├── tools/         # AMapTools（@Tool：getWeather / getAdcode / getPoiSearch）
├── converter/     # TemperatureConverter（LLM 输出 "25°C" → 25）
├── config/        # ChatClient、WebConfig(CORS)、线程池
└── model/         # TripRequest / TripPlan / DayPlan / Attraction ...
```

## 🧠 关键设计

- **生成-补全分离**：LLM 只生成有真实依据的语义字段；图片、POI ID 等可确定数据由代码补全，杜绝幻觉字段
- **工具描述即提示词**：`@Tool`/`@ToolParam` 的 description 是模型选工具、传参数的唯一依据，包括"何时不要调用"
- **响应模型不设校验注解**：请求模型严格 `@NotBlank + @Valid`；LLM 输出模型靠紧凑构造器给默认值兜底，保证解析健壮性
- **snake_case 契约**：类级 `@JsonNaming(SnakeCaseStrategy)` 保证与 Python 原版 API 逐字段兼容

## ⚠️ 已知限制

- 前端高德 JS API 2.0 未配置安全密钥（securityJsCode）：本地开发可用，部署到正式域名时需在控制台取配对的密钥并设置 `window._AMapSecurityConfig`
- 景点图片为前端占位图（Unsplash 接入暂缓）
- LLM 偶发编造 `poi_id` / 图片 URL，接入 POI 详情功能前需以真实搜索结果回填
