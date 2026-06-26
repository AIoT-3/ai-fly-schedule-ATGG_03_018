package com.nhnacademy.flightmvc.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Thymeleaf 뷰 라우팅 컨트롤러.
 *
 * <table border="1">
 *   <tr><th>URL</th><th>템플릿</th><th>설명</th></tr>
 *   <tr><td>{@code /}</td><td>schedule.html</td><td>항공편 직접 검색 화면</td></tr>
 *   <tr><td>{@code /mcp-test}</td><td>mcp-test.html</td><td>MCP REST API 테스트 화면</td></tr>
 *   <tr><td>{@code /nl-search}, {@code /nlp-search}</td><td>nlp-search.html</td><td>자연어 검색 화면</td></tr>
 * </table>
 */
@Controller
public class HomeController {

    /** 홈 화면 — 항공편 직접 검색 */
    @GetMapping("/")
    public String index() {
        return "schedule";
    }

    /** MCP REST API 수동 테스트 화면 */
    @GetMapping("/mcp-test")
    public String mcpTest() {
        return "mcp-test";
    }

    /** 자연어 항공편 검색 화면 ({@code /nl-search}와 {@code /nlp-search} 모두 허용) */
    @GetMapping({"/nl-search", "/nlp-search"})
    public String nlSearch() {
        return "nlp-search";
    }
}