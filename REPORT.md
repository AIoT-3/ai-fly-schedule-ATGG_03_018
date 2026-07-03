# Spring AI MCP 항공편 검색 시스템 개발 보고서

---

## 1. 프로젝트 개요

### 목적
Spring AI와 MCP(Model Context Protocol)를 활용하여 사용자가 자연어로 국내 항공편을 검색할 수 있는 시스템을 구축한다. LLM이 직접 외부 API를 호출하는 AI 에이전트 패턴을 실습하고, 두 가지 검색 아키텍처(Coordinator / A2A)의 동작 방식과 차이점을 비교한다.

### 기술 스택

| 항목 | 기술 |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.1.0, Spring AI 1.1.4 |
| AI Model | Google Gemini 2.5 Flash, Ollama (llama3.1) |
| Protocol | MCP (Model Context Protocol) over SSE |
| Build | Maven (멀티모듈) |
| Frontend | Thymeleaf, Bootstrap 5 |
| Data Source | 공공데이터포털 국내항공운항정보 API |

---

## 2. 시스템 아키텍처

### 모듈 구성

```
MCP (루트 멀티모듈)
├── flight-mcp-server (포트 9100)  ← MCP Tool Server
└── flight-mvc         (포트 8080)  ← AI 검색 웹 앱 (MCP Client)
```

### 전체 데이터 흐름

```
[사용자 브라우저]
       │ 자연어 입력 + 모델 선택
       ▼
[flight-mvc :8080]
  Coordinator: LLM(파라미터 추출) → Java HTTP → MCP 서버
  A2A:         LLM(자율 툴 호출) ──────────────▶ MCP 서버
       │
       ▼
[flight-mcp-server :9100]
  @McpTool 3개 (공항목록 / 항공사목록 / 항공편스케줄)
       │
       ▼
[공공데이터포털 API]
  apis.data.go.kr/1613000
```

---

## 3. 모듈별 상세 설명

### 3-1. flight-mcp-server

MCP 프로토콜을 통해 항공편 데이터를 AI 툴로 노출하는 서버.

#### 핵심 컴포넌트

**`@McpTool` 어노테이션 기반 도구 3종**

| 클래스 | 툴 이름 | 설명 |
|---|---|---|
| `AirportListTool` | `get_airport_list` | 국내 공항 목록 조회 |
| `AirlineListTool` | `get_airline_list` | 항공사 목록 조회 |
| `FlightScheduleTool` | `search_flight_schedule` | 항공편 스케줄 검색 |

```java
@McpTool(description = "출발 공항 아이디, 도착 공항 아이디, 날짜로 국내 항공편 스케줄을 검색합니다.")
public List<FlyScheduleDto> searchFlightSchedule(
        @McpToolParam(description = "출발 공항 아이디") String depAirportId,
        @McpToolParam(description = "도착 공항 아이디") String arrAirportId,
        @McpToolParam(description = "출발 날짜 yyyyMMdd 형식") String depPlandTime) {
    return flyClient.getFlyScheduleList(depAirportId, arrAirportId, depPlandTime);
}
```

**자동 툴 등록 (어노테이션 스캐너)**

별도 설정 클래스 없이, `spring-ai-starter-mcp-server-webmvc`에 포함된 MCP 어노테이션 스캐너가 `@McpTool`이 붙은 메서드를 자동으로 찾아 SSE 엔드포인트(`/sse`)로 노출한다. `flight-mvc`의 MCP 클라이언트가 이 엔드포인트에 연결하여 툴 목록을 가져간다. (기존에는 `McpServerConfig`가 `MethodToolCallbackProvider`로 수동 등록했으나, 범용 `@Tool` 대신 MCP 전용 `@McpTool`로 전환하며 제거했다.)

**`FlyClient`**

공공데이터포털 API를 `RestClient`로 호출. 응답 JSON을 직접 파싱하여 DTO로 변환. 한 번 조회 시 최대 3건(`numOfRows=3`)으로 제한.

**`FlightDataController`**

MCP 툴 외에 REST API(`/api/airports`, `/api/airlines`, `/api/flights`)도 제공. `flight-mvc`의 Coordinator 방식에서 직접 HTTP로 호출한다.

---

### 3-2. flight-mvc

자연어 입력을 받아 항공편을 검색하고 결과를 화면에 표시하는 웹 애플리케이션.

#### 핵심 컴포넌트

**`ChatClientConfig`**

요청 시 선택한 모델(Gemini / Ollama)에 따라 다른 `ChatClient`를 사용할 수 있도록 4개의 Bean을 등록.

```java
@Bean @Primary
ChatClient chatClient(GoogleGenAiChatModel gemini)          // NLP 추출 - Gemini

@Bean("ollamaChatClient")
ChatClient ollamaChatClient(OllamaChatModel ollama)         // NLP 추출 - Ollama

@Bean("agentChatClient")
ChatClient agentChatClient(GoogleGenAiChatModel gemini, ...) // A2A - Gemini + MCP 툴

@Bean("agentOllamaChatClient")
ChatClient agentOllamaChatClient(OllamaChatModel ollama, ...) // A2A - Ollama + MCP 툴
```

**`AirportConstants`**

공항 이름 → 코드 매핑을 정적 상수로 관리. LLM에게 공항 목록을 전달할 때 API 호출 없이 이 상수를 사용한다.

```java
public static final Map<String, String> AIRPORT_MAP = Map.ofEntries(
    Map.entry("광주", "NAARKJJ"),
    Map.entry("제주", "NAARKPC"),
    // ...
);
public static final String AIRPORT_CODE_TEXT = // "광주=NAARKJJ, 제주=NAARKPC, ..."
```

**`TokenUsageLoggingAdvisor`**

`CallAdvisor`를 구현하여 `agentChatClient`에 등록. LLM 호출마다 아래 정보를 로그로 출력한다.
- 누적 메시지 수 (컨텍스트가 얼마나 쌓였는지)
- 어떤 MCP 툴을 호출하기로 결정했는지
- 입력/출력/합계 토큰 수

---

## 4. 검색 방식 비교

### 4-1. Coordinator 방식

LLM은 파라미터 추출만 담당하고, 실제 API 호출은 Java 코드가 처리한다.

```
① FlightNlpService.extractFlightQuery(message, provider)
   AirportConstants 공항 목록 + 오늘 날짜를 프롬프트에 포함
   → LLM 1회 호출 → FlightQueryDto { depAirportId, arrAirportId, depPlandTime }

② McpFlightService.searchFlightsByIds()
   McpServerClient → HTTP GET → flight-mcp-server → 공공데이터포털
   → List<FlyScheduleDto>

③ 항공사별 groupBy → JSON 반환
```

**LLM 호출: 1회 / 토큰 소비: 적음**

### 4-2. A2A 방식

LLM이 툴 호출까지 자율적으로 처리한다. Spring AI가 LLM ↔ MCP 툴 사이의 루프를 자동으로 관리한다.

```
① LLM 1차 호출
   입력: system prompt(날짜 + 공항 목록) + 사용자 메시지 + 툴 정의 3개
   출력: search_flight_schedule 호출 결정

② Spring AI 자동 MCP 툴 실행
   flight-mcp-server:9100/sse → search_flight_schedule
   → 공공데이터포털 API → 항공편 데이터

③ LLM 2차 호출
   입력: 1차 전체 + 툴 실행 결과 (누적)
   출력: JSON 배열 → .entity()로 List<FlyScheduleDto> 파싱

④ 항공사별 groupBy → JSON 반환
```

**LLM 호출: 2회 / 토큰 소비: 많음 (컨텍스트 누적)**

### 4-3. 비교 요약

| | Coordinator | A2A |
|---|---|---|
| LLM 역할 | 파라미터 추출 | 툴 호출 자율 결정 |
| LLM 호출 수 | 1회 | 2회 |
| MCP 서버 호출 주체 | Java 코드 (HTTP) | Spring AI 자동 처리 |
| 토큰 소비 | 적음 | 많음 |
| 유연성 | 낮음 (고정 로직) | 높음 (LLM이 판단) |

---

## 5. 주요 문제 해결 과정

### 5-1. A2A 토큰 폭발 문제

**문제**

A2A 방식에서 Gemini 토큰이 과도하게 소비되거나 한도 초과가 발생했다.

**원인 분석**

원래 A2A 흐름은 Gemini를 3회 호출했다.
1. 사용자 메시지 → `get_airport_list` 호출 결정
2. 공항 목록 결과 포함 → `search_flight_schedule` 호출 결정
3. 스케줄 결과 포함 → 자연어 응답 생성

Spring AI의 A2A 패턴은 **매 LLM 호출마다 이전 전체 대화를 재전송**한다. 3번째 호출의 입력에는 1, 2번째 내용이 모두 누적된다. 특히 `get_airport_list`가 반환한 전체 공항 목록이 2, 3번째 호출의 컨텍스트에 그대로 포함되어 토큰이 급증했다.

**해결책**

`AirportConstants`에 공항 코드 목록을 하드코딩하고, 이를 system prompt에 직접 포함시켜 `get_airport_list` 툴 호출 자체를 없앴다.

```java
.system("""
    공항 코드 목록: %s
    1. 위 공항 코드 목록에서 airportId를 찾는다. (get_airport_list 호출 금지)
    2. search_flight_schedule을 호출한다.
    """.formatted(today, AirportConstants.AIRPORT_CODE_TEXT))
```

**결과**: Gemini 호출 3회 → 2회로 감소.

---

### 5-2. Ollama 툴 콜링 호환성 문제

**문제**

`app.ai.provider=ollama`로 전환 시 A2A 결과가 `))((((name": searchFlightSchedule"` 같은 깨진 텍스트로 출력됐다.

**원인 분석**

`qwen2.5:7b` 모델이 Spring AI가 기대하는 OpenAI 호환 `tool_calls` 구조 대신, 모델 고유의 형식(`✿FUNCTION✿:` 등)으로 툴 호출을 출력했다. Ollama API 레이어가 이 변환에 실패하여 raw 텍스트가 그대로 전달됐다.

**해결책**

로컬에 설치된 모델 목록을 확인하여 툴 콜링을 제대로 지원하는 `llama3.1`로 교체했다.

```yaml
spring.ai.ollama.chat.options.model: llama3.1
```

---

### 5-3. 설계 문제: provider 전환 시 A2A 오동작

**문제**

`app.ai.provider` 설정값 하나로 두 `ChatClient`(NLP용, A2A용)가 모두 같은 모델로 바뀌는 구조였다. Ollama는 단순 NLP 추출에는 쓸 수 있지만 MCP 툴 콜링이 필요한 A2A에는 부적합하다.

**해결책**

`ChatClientConfig`를 4개 Bean으로 분리하고, provider 선택을 요청 단위로 처리했다.

- `chatClient` / `ollamaChatClient` : NLP 추출 전용
- `agentChatClient` / `agentOllamaChatClient` : A2A 전용 (MCP 툴 + 로깅 Advisor 포함)

프론트엔드에 Gemini / Ollama 라디오 버튼을 추가하고, 선택값을 `SearchRequest.model`로 전달하여 서비스 레이어에서 런타임에 클라이언트를 선택한다.

---

### 5-4. A2A 출력 형식 문제

**문제**

A2A 결과가 LLM이 생성한 자유 형식의 마크다운 텍스트로 반환되어, 프론트엔드에서 Coordinator 결과와 다른 방식으로 렌더링해야 했다. 표시되는 정보도 LLM이 임의로 선택하여 일관성이 없었다.

**해결책**

`.content()` 대신 `.entity(new ParameterizedTypeReference<List<FlyScheduleDto>>() {})`를 사용하여 LLM 응답을 구조화된 객체로 직접 파싱했다. system prompt에 "JSON 배열로만 반환"을 지시하여 LLM이 설명 텍스트 없이 데이터만 출력하게 했다.

이로 인해 Coordinator와 A2A 결과를 동일한 테이블 컴포넌트로 렌더링할 수 있게 됐다.

---

## 6. Spring AI 1.1.4 API 특이사항

### Advisor API 변경

Spring AI 1.1.4에서는 이전 버전의 `CallAroundAdvisor` / `AdvisedRequest` / `AdvisedResponse`가 아래와 같이 변경됐다.

| 이전 | 1.1.4 |
|---|---|
| `CallAroundAdvisor` | `CallAdvisor` |
| `AdvisedRequest` | `ChatClientRequest` |
| `AdvisedResponse` | `ChatClientResponse` |
| `aroundCall()` | `adviseCall()` |
| `chain.nextAroundCall()` | `chain.nextCall()` |

`Usage` 클래스도 패키지가 변경됐다.
- 이전: `org.springframework.ai.model.Usage`
- 1.1.4: `org.springframework.ai.chat.metadata.Usage`
- 메서드: `getPromptTokens()`, `getCompletionTokens()`, `getTotalTokens()`

---

## 7. 프로젝트 구조 (최종)

```
flight-mvc/src/main/java/com/nhnacademy/flightmvc/
├── config/
│   ├── ChatClientConfig.java          # Gemini/Ollama × NLP/Agent 4개 ChatClient Bean
│   └── TokenUsageLoggingAdvisor.java  # 호출당 토큰 수·툴 호출 로깅
├── common/
│   └── AirportConstants.java          # 공항 이름→코드 정적 매핑
├── controller/
│   ├── HomeController.java            # 화면 라우팅
│   ├── NlSearchController.java        # Coordinator / A2A REST API
│   └── McpRestController.java         # MCP 서버 REST API 프록시
├── service/
│   ├── FlightNlpService.java          # 자연어 → 파라미터 추출 (Coordinator 1단계)
│   ├── FlightAgentService.java        # MCP 툴 자율 호출 (A2A)
│   └── McpFlightService.java          # 항공편 검색 비즈니스 로직
├── client/
│   ├── McpServerClient.java           # flight-mcp-server HTTP 클라이언트
│   └── dto/                           # AirPortDto, AirLineDto, FlyScheduleDto 등
└── resources/templates/
    ├── schedule.html                  # 홈 (API 목록)
    ├── nlp-search.html                # 자연어 검색 화면
    └── mcp-test.html                  # MCP API 테스트 화면

flight-mcp-server/src/main/java/com/nhnacademy/flightmcp/
├── config/
│   └── RestClientConfig.java          # 공공API 호출용 RestClient
├── tool/
│   ├── AirportListTool.java           # get_airport_list 툴
│   ├── AirlineListTool.java           # get_airline_list 툴
│   └── FlightScheduleTool.java        # search_flight_schedule 툴
├── client/
│   ├── FlyClient.java                 # 공공데이터포털 API 호출
│   └── dto/                           # AirPortDto, AirLineDto, FlyScheduleDto
└── controller/
    └── FlightDataController.java      # REST API (Coordinator에서 직접 호출)
```

---

## 8. 배운 점

### MCP 프로토콜
- `@Tool`(`org.springframework.ai.tool.annotation`)은 ChatClient에도 쓸 수 있는 범용 툴 어노테이션이고, `@McpTool`(`org.springaicommunity.mcp.annotation`)은 MCP 서버 전용이다. `spring-ai-starter-mcp-server-webmvc`를 쓰면 `@McpTool`이 transitive 의존성으로 함께 들어온다.
- `@McpTool` 붙은 메서드는 Spring AI의 MCP 어노테이션 스캐너가 자동으로 감지해 등록하므로, `@Tool` 방식처럼 `ToolCallbackProvider` 빈을 수동으로 조립하는 설정 클래스가 필요 없다.
- MCP 서버는 SSE(`/sse`) 엔드포인트를 통해 툴 목록을 제공하고, 클라이언트가 연결하여 툴을 실행한다.
- 소스 파일을 삭제한 뒤에는 `mvn clean`이 필요하다 — `target/classes`에 남은 옛 `.class`가 그대로 로드되어 존재하지 않는 빈을 찾다가 기동에 실패할 수 있다.

### Coordinator vs A2A 트레이드오프
- Coordinator는 흐름이 예측 가능하고 토큰을 아낄 수 있지만, 로직 변경 시 코드 수정이 필요하다.
- A2A는 LLM이 알아서 판단하므로 유연하지만, 컨텍스트 누적으로 토큰이 증가하고 결과가 비결정적이다.
- 두 방식 모두 공항 목록을 system prompt에 하드코딩하여 불필요한 툴 호출을 제거했다.

### Spring AI Advisor
- `CallAdvisor`를 구현하면 모든 LLM 호출을 인터셉트할 수 있다.
- A2A의 멀티턴 툴 호출 루프에서 각 LLM 호출마다 advisor가 실행되므로, 토큰 사용량과 툴 호출 흐름을 실시간으로 모니터링할 수 있다.

### 로컬 LLM 툴 콜링
- Ollama 위에서 동작하는 모든 모델이 툴 콜링을 지원하지는 않는다.
- 모델의 내부 출력 형식이 Ollama API의 변환을 통과하지 못하면 raw 텍스트가 그대로 전달된다.
- `llama3.1` 계열은 OpenAI 호환 툴 콜링 형식을 안정적으로 지원한다.
