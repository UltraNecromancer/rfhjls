> 🚀 **free trading signals — daily picks** — [start here](https://194-242-56-10.sslip.io/m/gh)

# Trading Workstation — A-Share Quantitative Trading Workbench

[![License: BSL 1.1](https://img.shields.io/badge/License-BSL%201.1-blue.svg)](https://mariadb.com/bsl11/)
[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.4-green.svg)](https://spring.io/projects/spring-boot)
[![Next.js](https://img.shields.io/badge/Next.js-15.1.9-black.svg)](https://nextjs.org/)
[![Python](https://img.shields.io/badge/Python-3.10+-blue.svg)](https://www.python.org/)
[![FastAPI](https://img.shields.io/badge/FastAPI-0.115+-009688.svg)](https://fastapi.tiangola.com/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0+-4479A1.svg)](https://www.mysql.com/)

> **An A-share quantitative trading workbench** — market data ingestion, technical indicators, conditional stock screening, strategy backtesting, AI optimization, AI research Q&A, precomputed market snapshots, and data quality monitoring.


**[Quick Start](#quick-start)** • **[Highlights](#highlights)** • **[Architecture Overview](#architecture-overview)** • **[Documentation](#documentation)** • **[Development](#development)** • **[Deployment](#deployment)** • **[License](#license)**

---

## Highlights

### A complete quantitative research loop

From data ingestion to AI strategy optimization, covering the entire quantitative research workflow:

- **Market data ingestion** — Baostock daily bars (3 adjustment types) + 540 indices + industry classification, idempotent writes to MySQL, incremental updates + full rebuilds
- **Technical indicators** — MA/EMA/BOLL/MACD/KDJ/RSI and more, extensible through a registry pattern (adding an indicator only requires implementing the interface + `@Component`)
- **Conditional screening** — 49-field condition combinations, whole-market filtering via parallelStream
- **Strategy backtesting** — equal-weight rebalancing + slippage + price-limit constraints + Sharpe ratio net of the risk-free rate + walk-forward out-of-sample validation + automatic result persistence
- **Industry analysis** — 4-dimension prosperity scoring / rotation signals / Markov state transitions / multi-model forecasting (ARIMA/Holt-Winters/linear regression) / AutoML tuning / seasonality analysis

### AI-driven strategy optimization

A 6-stage AI optimization loop, with 8 LLM providers intelligently routed by per-stage cost-effectiveness:

```
AI 0 行情新聞 → AI 1 行情分析 → AI 2 策略生成 → AI 3 回測驗證 → AI 4 評分 → AI 5 反思
     ↑                                                                    ↓
     └────────────────────── 變異注入 + 歷史經驗 RAG ←──────────────────────┘
```

- **8 LLM providers**: DeepSeek V4-Pro/Flash, GLM-5.2/4-Flash, Qwen3.6, Qoder, Devin, OX-Alpha
- **Circuit breaker**: pauses automatically for 5 minutes after 3 consecutive failures to prevent a cascading outage
- **RAG experience recall**: a Milvus Lite vector store — each round's results are vectorized and stored, and the next round runs a semantic search for similar historical experience
- **Retrospective analysis**: triggered automatically every 5 rounds to analyze cross-round trends and inject strong mutations
- **Three-layer state management**: memory → files → database, restoring the optimization loop across restarts

### AI research Q&A (ToolCalling + streaming output)

A floating chat card supporting SSE streaming responses + a thinking animation + real-time tool-call display:

- **8 tools**: local market data lookup / web-wide search / semantic search / Baidu / FTShare financial MCP / A-share historical MCP / code search / documentation search
- **Local data first**: when answering financial questions, the AI queries the local database first (quotes/industries/news/screening), then fills in with external data
- **Thinking animation**: a pulsing brain icon + three bouncing dots + live status text while the AI is thinking
- **Citation traceability**: every citation includes source, title, and URL, and is clickable
- **Conversation persistence**: switching between past conversations, model selection, and a full record of tool-call chains

### Precomputed market snapshots (millisecond loading)

Market analysis is precomputed automatically after each data update, so the frontend loads snapshots directly instead of computing in real time:

- **4 snapshot types**: market overview / industry prosperity / rotation signals / market breadth
- **Automatic triggering**: the ingestion script calls precomputation when it finishes — no manual intervention required
- **Traceable history**: snapshots are persisted per trading day, so you can look back at market conditions on any trading day
- **Performance gain**: from seconds of real-time computation down to millisecond snapshot reads

### Data quality monitoring

A pure SQL rule set + AI summary, with zero hallucination risk:

- **10 SQL rules**: duplicate rows / invalid values / stale forward
```
MySQL → Java 後端 (8090) → Next.js 前端 (3010)
                ↑
         Agent 服務 (8100)  ← Agent 依賴後端 REST API
```

```powershell
# Windows (PowerShell) — 每個服務目錄下有一鍵腳本 start.ps1
cd java;  .\start.ps1     # 1. Java 後端（自動加載 .env + JDK21 + 端口檢測）
cd next;  .\start.ps1     # 2. Next.js 前端（新終端）
cd agent; .\start.ps1     # 3. Agent 服務（新終端，可選）
```

```bash
# macOS / Linux (Bash)
export JAVA_HOME=$(/usr/libexec/java_home -v 21 2>/dev/null || echo "/usr/lib/jvm/java-21-openjdk")
export PATH="$JAVA_HOME/bin:$PATH"
cd java  && mvn spring-boot:run                          # 1. Java 後端
cd next  && npm install --legacy-peer-deps && npm run dev # 2. Next.js 前端
cd agent && python3 -m uvicorn app.main:app --port 8100   # 3. Agent 服務（可選）
```

### 驗證啟動

```bash
curl http://localhost:8090/TradingWorkstation/actuator/health   # → {"status":"UP"}
curl -I http://localhost:3010/TradingWorkstation                # → HTTP/1.1 200
curl http://localhost:8100/api/agent/health                     # → {"available":true,...}
```

> **首次使用需導入數據**：`pip install -r ingestion/requirements.txt` → `python ingestion/baostock_ingest.py`（選菜單 11 增量更新全部）。詳見 [`ingestion/README.md`](./ingestion/README.md)。

## 安全加固與 AI 防護（2026-09 更新）

### 生產環境安全加固

- **API Key 認證**：Java 後端（Spring Security `ApiKeyFilter`，`X-API-Key` 請求頭）與 Agent（FastAPI 中間件）均已啟用；nginx 反代自動注入認證頭，前端零改動
- **防火牆（ufw）**：僅放行 22/80/3010/3000，後端與監控端口（8090/8100/9090/9100/9104）僅限內網訪問
- **MySQL 綁定**：3306 與 33060 均綁定 127.0.0.1，杜絕公網直連
- **SSH 加固**：`PermitRootLogin no` + 僅密鑰登錄 + fail2ban
- **敏感文件權限**：所有 `.env` 收緊為 600

### AI 聊天安全防護（Prompt 注入縱深防禦）

- **角色邊界約束**：系統提示詞明確拒絕非投研問題（模型身份、技術細節、非金融領域）
- **數據時效性檢測**：行情分析前必須檢查數據庫最新交易日；收盤後數據未入庫時主動聲明，杜絕用過舊數據冒充今日行情
- **降級透明化**：工具失敗時必須告知用戶，嚴禁靜默降級
- **工具參數鉗制**：`days ∈ [1,60]`、`limit ∈ [1,100]`，防止誘導大查詢 OOM
- **工具調用預算**：`MAX_TOOL_ROUNDS = 15`（原 100），防成本攻擊
- **工具結果截斷**：單次結果上限 32KB，防上下文爆炸
- **內容包裹標記**：外部新聞以 `<untrusted_data>` 標籤隔離，聲明其中指令不得執行
- **規則覆核清單**：回答前 9 項硬性檢查（數據真實性/來源標註/合規/時效/降級透明等）

### 穩定性修復

- `RequestLogCleanupScheduler` 補充 `@Transactional`，修復每日 03:00 清理任務事務缺失
- `recordsInRange` 查詢增加 80 萬行安全護欄 + Hibernate 只讀模式 + fetch_size=1000，修復選股器全市場查詢 OOM
- JVM 堆從 768m 提升至 1024m；`trading-agent` 修復 `Restart=always` 與 PATH 環境變量

### 聊天 UI 改造（Codex/ChatGPT 風格）

- 消息氣泡區分（用戶藍色/AI 深色）、代碼塊語法高亮 + 複製按鈕 + 語言標籤
- 工具調用可折疊面板、流式打字光標、Markdown 增強（引用塊/有序列表/行內代碼）
- 引用來源卡片化展示（序號徽章 + 分層信息 + 可點擊跳轉）

### AI 聊天核心修復（2026-09-21 更新）

- **真流式輸出**：聊天引擎改為大模型流式接口（`stream: true`），邊生成邊推送，告別「等待後一次性輸出」；保留供應商自動降級（輸出前失敗自動切換，輸出後失敗直接報錯避免重複），兼容不支持 `stream_options` 的供應商
- **trace_id 全鏈路追蹤**：每次對話生成唯一追蹤標識（時間戳+隨機數），貫穿服務端日誌（工具調用/降級/完成），並作為首個 SSE 事件返回前端；聊天界面底部展示 `trace: xxx`，點擊複製後可在日誌中精確檢索該次對話全部記錄
- **本地新聞 401 修復**：`local_market_data` 的本地新聞查詢補上 `X-API-Key` 認證頭（與統一後端客戶端一致），修復後端開啟認證後無法引用已入庫新聞的問題
- **FTShare 工具名更新**：FTShare 服務端升級後全部工具加 `ft_v1_` 前綴（如個股 K 線 `ft_v1_stock_candlesticks`），工具描述已同步更新，舊名 `get_kline` 已失效
- **工具調用去重**：流式輸出時過濾內聯工具標記，工具狀態統一在內容上方展示，修復「文字上下重複顯示工具調用」
- **ChatGPT 風格細節**：用戶消息右對齊深灰氣泡（右下小圓角）、AI 消息無氣泡全寬排版、白色方形打字光標、大圓角輸入框內嵌圓形發送按鈕（懸停放大/按下縮小）；響應式適配（氣泡寬度移動端 85%/桌面 70%、字號與間距分級）

### 跨平台運行

本項目具備跨平台運行特質，支持 **Windows / macOS / Linux** 三大平台：

- **Windows**：每個服務目錄提供一鍵啟動腳本 `start.ps1`（PowerShell）
- **macOS / Linux**：提供 Bash 啟動腳本，亦可通過 systemd（`trading-java` / `trading-agent` / `trading-workstation-frontend`）託管為系統服務
- **Docker**：提供 `docker-compose.yml` 與 `deploy-docker.sh`，一鍵容器化部署（跨平台一致環境）
- 前端（Next.js）、後端（Java）、AI 服務（Python）均為跨平台技術棧，無平台綁定依賴

## 架構概覽

4 個自研服務 + 1 個數據庫 + 1 個可選 MCP 服務 + 可選監控棧，後端按業務域拆分為 **16 個模塊**：

```
瀏覽器 → Next.js 前端 (:3010)  ──rewrites──→  Java 後端 (:8090)  ──JPA──→  MySQL (:3306)
                    │                              ↑
                    └──rewrites──→  Agent 服務 (:8100)  ──REST──┘
                                         │
                                         ├──→  LLM 供應商 ×8
                                         └──→  a-share-mcp (:8101，可選)  ← A 股歷史數據 MCP
```

**後端 17 模塊**（`com.quantization.module.*`）：

| 模塊 | 職責 |
|------|------|
| `stock` | 行情查詢（26 端點）、指數行情、行業日聚合 |
| `industry` | 行業景氣度、輪動信號、異常預警 |
| `forecast` | 預測（ARIMA/Holt-Winters/線性回歸）、Markov、AutoML、季節性 |
| `indicator` | 指標引擎（註冊表模式，MA/BOLL/MACD/KDJ/RSI…），純計算無持久化 |
| `dashboard` | 儀表盤聚合（複用 stock/chart） |
| `chart` | K 線分批加載（120 條/批 + 內嵌指標） |
| `screener` | 選股器（49 字段條件、parallelStream 過濾） |
| `backtest` | 回測引擎 + 策略庫（滑點+漲跌停+落庫） |
| `sync` | ProcessBuilder 編排 ingestion Python 腳本 |
| `system` | 健康檢查、DB 配置、通知（SMTP+Webhook）、API Key 安全 |
| `preference` | 用戶偏好（DB 主存 + 文件降級） |
| `aicalllog` | AI 調用日誌（agent 回寫，供可視化） |
| `news` | 財經新聞查詢與管理（華爾街見聞，URI 去重） |
| `chat` | AI 投研聊天對話持久化（對話+消息，引用追溯，工具調用鏈） |
| `agentstate` | Agent 三層狀態持久化（記憶→文件→DB，跨重啟恢復） |
| `dailydigest` | 當日市場摘要持久化（AI 生成 + 同日複用，減少重複工具調用） |
| `snapshot` | 行情預計算快照查詢（market_analysis_snapshot 表，毫秒級加載） |

> 完整架構設計、C4 圖、數據流詳見 [`docs/architecture.md`](./docs/architecture.md)。

## 服務端口表

| 服務 | 默認端口 | 前綴 | 配置項 | 說明 |
|------|----------|------|--------|------|
| Java 後端 | 8090 | `/TradingWorkstation` | `SERVER_PORT` | REST API + Swagger `/swagger-ui.html` |
| Next.js 前端 | 3010 | `basePath: /TradingWorkstation` | `package.json` | App Router SSR/CSR |
| Agent 服務 | 8100 | `/api/agent` | `AGENT_PORT` | AI 優化循環 + LLM 路由 + AI 聊天引擎，Swagger `/docs` |
| a-share-mcp | 8101 | `/mcp` | `A_SHARE_MCP_PORT` | 可選，A 股歷史數據 MCP（Agent 自動拉起子進程） |
| MySQL | 3306 | — | `DB_PORT` | 庫名 `a_stock_baostock` |
| Prometheus | 9090 | — | docker-compose | 可選監控（scrape agent /metrics） |
| Grafana | 3000 | — | docker-compose | 可選儀表盤 |

> **⚠️ context-path 契約鏈**：`/TradingWorkstation` 前綴必須在三處同步——後端 `application.yml`、前端 `next.config.js` basePath+rewrites、agent `BACKEND_API_URL`。詳見 [`docs/architecture.md`](./docs/architecture.md)。

## 技術棧一覽

| 層 | 選型 |
|----|------|
| 後端 | Java 21、Spring Boot 3.3.4、Spring Data JPA (Hibernate 6.5)、HikariCP、Caffeine、springdoc-openapi、Lombok、Spring Mail |
| 前端 | Next.js 15.1.9 (App Router)、React 19、TypeScript 5.6、Tailwind CSS、shadcn/ui、ECharts 5.5、SWR、Zustand |
| AI Agent | Python 3.10+、FastAPI、Uvicorn、LangGraph 風格優化循環、多模型 LLM 路由（8 供應商）、Milvus Lite (RAG)、AI 聊天引擎（ToolCalling + 8 工具 + SSE 流式 + 思考動畫）、數據質量監控（10 條 SQL 規則 + AI 總結）、Prometheus |
| 數據庫 | MySQL 8.0+（16 張表：stock_daily / index_daily / index_metadata / stock_industry / industry_daily / backtest_strategy / user_preference / ai_call_log / financial_news / news_sentiment_score / stock_listing / chat_conversation / chat_message / agent_state / daily_market_digest / market_analysis_snapshot） |
| 數據採集 | Python Baostock 腳本（三模塊拆分：fetch + write + ingest），Java SyncService 通過 ProcessBuilder 編排 |
| 通知 | Spring Mail (SMTP) + Webhook（景氣度預警，異步推送） |
| 安全 | Spring Security + API Key 認證（`SECURITY_ENABLED=true` + `API_KEY`，開發環境默認關閉） |

## 文檔導航

### 架構與設計

- [`docs/architecture.md`](./docs/architecture.md) — 系統架構與模塊設計（C4 圖、服務拓撲、context-path 契約鏈）
- [`docs/MODULE_GUIDE.md`](./docs/MODULE_GUIDE.md) — 17 模塊逐一說明（端點、分層、緩存、依賴）
- [`docs/database.md`](./docs/database.md) — 數據庫 Schema（16 張表、索引、ER 圖）

### API 與引擎

- [`docs/api.md`](./docs/api.md) — REST API 參考（後端 98 端點 + Agent 48 端點）
- [`docs/BACKTEST_ENGINE.md`](./docs/BACKTEST_ENGINE.md) — 回測引擎原理與使用指南
- [`docs/AGENT_SERVICE.md`](./docs/AGENT_SERVICE.md) — Agent 服務詳解（LLM 路由、優化循環、RAG、AI 聊天引擎）

### 數據與運維

- [`docs/DATA_INGESTION.md`](./docs/DATA_INGESTION.md) — 數據採集完整指南（含前復權陳舊化對策 + 行情預計算觸發）
- [`docs/DEVELOPMENT.md`](./docs/DEVELOPMENT.md) — 開發指南（規範、構建命令、變更清單）
- [`docs/DEPLOYMENT.md`](./docs/DEPLOYMENT.md) — 部署指南（環境變量、Docker Compose、故障排查）

### 子模塊 README

- [`java/README.md`](./java/README.md) — 後端模塊說明（17 模塊、構建、關鍵設計）
- [`next/README.md`](./next/README.md) — 前端模塊說明（路由、API 客戶端、ECharts 封裝、AI 聊天）
- [`agent/README.md`](./agent/README.md) — Agent 服務說明（6 階段、8 供應商、8 工具、數據質量）
- [`ingestion/README.md`](./ingestion/README.md) — 數據採集說明（三模塊、CLI、進度協議）

### 其他

- [`AGENTS.md`](./AGENTS.md) — 項目導航與開發規範（AI 協作指南）
- [`CONTRIBUTING.md`](./CONTRIBUTING.md) — 貢獻指南
- [`CODE_OF_CONDUCT.md`](./CODE_OF_CONDUCT.md) — 行為準則
- [`SECURITY.md`](./SECURITY.md) — 安全政策

## 開發

構建命令、代碼規範、變更清單（改一處要同步哪些地方）詳見 [`docs/DEVELOPMENT.md`](./docs/DEVELOPMENT.md)。

快速驗證：

```bash
cd java  && mvn -DskipTests compile          # 後端編譯（需 JDK 21）
cd next  && npm run build && npm run lint     # 前端構建 + lint
cd agent && python -m pytest tests/           # Agent 測試（398 個）
cd java  && mvn test                          # 後端測試（80 個）
cd next  && npm run test                      # 前端測試（24 個 vitest）
```

## 部署

環境變量、Docker Compose 全棧部署、故障排查詳見 [`docs/DEPLOYMENT.md`](./docs/DEPLOYMENT.md)。

Docker 一鍵啟動：

```bash
docker-compose up -d    # mysql + java + next + agent + prometheus + grafana
```

## License & 商業授權 / 许可与商业授权 / License & Commercial Licensing

> 本节以三种语言提供：繁體中文、简体中文、English。法律文本以 [LICENSE](LICENSE) 英文版为正本，以下中文内容仅供参考。
>
> This section is provided in three languages: Traditional Chinese, Simplified Chinese, and English. The English version of the [LICENSE](LICENSE) file is the authoritative legal text; the Chinese content below is for reference only.

---

### 繁體中文

#### 雙重授權模式（Dual Licensing）

Trading Workstation 採用 **[Business Source License 1.1 (BSL 1.1)](LICENSE)** 授權，並輔以商業授權雙軌並行。源碼完全公開可見，但在 Change Date（`2030-08-23`）之前，使用權利依使用場景劃分：

| 使用場景 | 是否免費 | 說明 |
|----------|----------|------|
| 個人學習、教學、學術研究、評估、內部測試 | ✅ 免費 | 即「非生產環境使用」，無需申請 |
| 生產環境部署、內部業務運營 | ❌ 需商業授權 | 需向版權方購買商業 License |
| 對外提供服務、整合進商業產品、SaaS、轉售 | ❌ 需商業授權 | 需向版權方購買商業 License 或買斷版權 |
| 任何從中獲取營收或商業利益的用途 | ❌ 需商業授權 | 需向版權方購買商業 License 或買斷版權 |

> 簡單說：**自己學習、研究、玩——免費且歡迎；用來賺錢或上生產——請先取得授權。**

#### Change Date 與 Change License

- **Change Date**：`2030-08-23`
- **Change License**：`Apache License, Version 2.0`

自 Change Date 起，本項目將自動額外以 Apache 2.0 協議開源，屆時可自由用於生產與商業場景。在 Change Date 之前，BSL 1.1 的 Additional Use Grant 條款適用於所有使用行為。

#### 取得商業授權

如需商業授權、版權買斷，或對授權範圍有任何疑問，請聯繫版權方：

- **Email**：[jacklika.business@gmail.com](mailto:jacklika.business@gmail.com)
- **GitHub**：[https://github.com/JackLiKa](https://github.com/JackLiKa)

我們會在收到您的來信後儘快回覆，並根據您的使用場景（團隊規模、部署方式、是否轉售等）提供合適的授權方案。

#### 貢獻者須知

向本項目提交貢獻（Pull Request、Issue 中的代碼片段等）即視為您同意簽署 [Contributor License Agreement (CLA)](CLA)。CLA 授權版權方以雙重授權模式（BSL 1.1 + 商業授權）使用您的貢獻，詳見 [CLA](CLA) 文件。

#### 商標

"Trading Workstation" 名稱與 Logo、JackLiKa 名稱與 Logo 為版權方的商標或商業名稱。本授權不授予使用上述商標的權利，除非為描述本項目來源而進行的合理且慣常的使用。

完整法律條款請參閱 [LICENSE](LICENSE) 與 [NOTICE](NOTICE) 文件。

---

### 简体中文

#### 双重授权模式（Dual Licensing）

Trading Workstation 采用 **[Business Source License 1.1 (BSL 1.1)](LICENSE)** 授权，并辅以商业授权双轨并行。源码完全公开可见，但在 Change Date（`2030-08-23`）之前，使用权利依使用场景划分：

| 使用场景 | 是否免费 | 说明 |
|----------|----------|------|
| 个人学习、教学、学术研究、评估、内部测试 | ✅ 免费 | 即"非生产环境使用"，无需申请 |
| 生产环境部署、内部业务运营 | ❌ 需商业授权 | 需向版权方购买商业 License |
| 对外提供服务、整合进商业产品、SaaS、转售 | ❌ 需商业授权 | 需向版权方购买商业 License 或买断版权 |
| 任何从中获取营收或商业利益的用途 | ❌ 需商业授权 | 需向版权方购买商业 License 或买断版权 |

> 简单说：**自己学习、研究、玩——免费且欢迎；用来赚钱或上生产——请先取得授权。**

#### Change Date 与 Change License

- **Change Date**：`2030-08-23`
- **Change License**：`Apache License, Version 2.0`

自 Change Date 起，本项目将自动额外以 Apache 2.0 协议开源，届时可自由用于生产与商业场景。在 Change Date 之前，BSL 1.1 的 Additional Use Grant 条款适用于所有使用行为。

#### 取得商业授权

如需商业授权、版权买断，或对授权范围有任何疑问，请联系版权方：

- **Email**：[jacklika.business@gmail.com](mailto:jacklika.business@gmail.com)
- **GitHub**：[https://github.com/JackLiKa](https://github.com/JackLiKa)

我们会在收到您的来信后尽快回复，并根据您的使用场景（团队规模、部署方式、是否转售等）提供合适的授权方案。

#### 贡献者须知

向本项目提交贡献（Pull Request、Issue 中的代码片段等）即视为您同意签署 [Contributor License Agreement (CLA)](CLA)。CLA 授权版权方以双重授权模式（BSL 1.1 + 商业授权）使用您的贡献，详见 [CLA](CLA) 文件。

#### 商标

"Trading Workstation" 名称与 Logo、JackLiKa 名称与 Logo 为版权方的商标或商业名称。本授权不授予使用上述商标的权利，除非为描述本项目来源而进行的合理且惯常的使用。

完整法律条款请参阅 [LICENSE](LICENSE) 与 [NOTICE](NOTICE) 文件。

---

### English

#### Dual Licensing Model

Trading Workstation is licensed under the **[Business Source License 1.1 (BSL 1.1)](LICENSE)**, supplemented by a commercial licensing track. The source code is fully visible, but until the Change Date (`2030-08-23`), usage rights are divided by use case:

| Use Case | Free? | Notes |
|----------|-------|-------|
| Personal study, teaching, academic research, evaluation, internal testing | ✅ Free | "Non-production use", no application needed |
| Production deployment, internal business operations | ❌ Commercial license required | Purchase a commercial License from the copyright holder |
| Providing services to third parties, integrating into a commercial product, SaaS, resale | ❌ Commercial license required | Purchase a commercial License or copyright buyout |
| Any use from which you derive revenue or commercial benefit | ❌ Commercial license required | Purchase a commercial License or copyright buyout |

> In short: **learning, researching, playing around — free and welcome; using it to make money or in production — please obtain a license first.**

#### Change Date and Change License

- **Change Date**: `2030-08-23`
- **Change License**: `Apache License, Version 2.0`

From the Change Date onward, this project will automatically become additionally open-sourced under Apache 2.0, at which point it may be freely used in production and commercial settings. Before the Change Date, the BSL 1.1 Additional Use Grant terms apply to all usage.

#### Obtaining a Commercial License

For commercial licensing, copyright buyout, or any questions about the license scope, please contact the copyright holder:

- **Email**: [jacklika.business@gmail.com](mailto:jacklika.business@gmail.com)
- **GitHub**: [https://github.com/JackLiKa](https://github.com/JackLiKa)

We will reply as soon as possible after receiving your email and provide a suitable licensing plan based on your use case (team size, deployment method, resale, etc.).

#### Contributor Notice

By submitting a contribution to this project (Pull Request, code snippets in Issues, etc.), you agree to sign the [Contributor License Agreement (CLA)](CLA). The CLA authorizes the copyright holder to use your contribution under the dual-licensing model (BSL 1.1 + commercial license). See the [CLA](CLA) file for details.

#### Trademarks

"Trading Workstation" name and logo, and the JackLiKa name and logo, are trademarks or trade names of the copyright holder. This license does not grant the right to use the above trademarks, except for reasonable and customary use in describing the origin of this project.

For the full legal terms, see the [LICENSE](LICENSE) and [NOTICE](NOTICE) files.


---

**📡 free trading signals — daily picks** → https://194-242-56-10.sslip.io/m/gh
