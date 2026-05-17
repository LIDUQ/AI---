package com.example.fund.funddata.infrastructure.adapter;

import com.example.fund.funddata.domain.model.Fund;
import com.example.fund.funddata.domain.model.MarketQuote;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * 天天基金 API 适配器实现，作为 fund.datasource.provider=tiantian 时的默认远程数据源。
 *
 * 只实现本项目当前需要的几个能力：实时估值与排行，其余接口先返回空结果，后续再逐步扩展。
 */
@Component
@ConditionalOnProperty(name = "fund.datasource.provider", havingValue = "tiantian")
public class TiantianFundClient implements FundDataClient {

    private static final Logger log = LoggerFactory.getLogger(TiantianFundClient.class);

    private final WebClient webClient;

    public TiantianFundClient(WebClient.Builder builder,
                              @Value("${fund.datasource.tt.base-url}") String baseUrl) {
        // 连接池 + 超时 + GZIP 压缩配置
        ConnectionProvider provider = ConnectionProvider.builder("ttfund")
            .maxConnections(100)
            .pendingAcquireMaxCount(1000)
            .build();

        HttpClient httpClient = HttpClient.create(provider)
            .compress(true)
            .responseTimeout(Duration.ofSeconds(2));

        this.webClient = builder
            .baseUrl(trimTrailingSlash(baseUrl))
            .clientConnector(new org.springframework.http.client.reactive.ReactorClientHttpConnector(httpClient))
            .build();
    }

    private String trimTrailingSlash(String baseUrl) {
        if (baseUrl == null) {
            return "";
        }
        if (baseUrl.endsWith("/")) {
            return baseUrl.substring(0, baseUrl.length() - 1);
        }
        return baseUrl;
    }

    // -------------------- FundDataClient 接口 --------------------

    /**
     * 热门基金直接复用排行接口，取第一页。
     */
    @Override
    public List<Fund> fetchHotFunds() {
        return fetchRankings("all", "daily", 1, 10);
    }

    @Override
    public MarketQuote fetchRealtimeQuote(String fundCode) {
        TiantianRealtimeResponse resp = executeWithRetry(
            () -> webClient.get()
                .uri(uriBuilder -> uriBuilder
                    .path("/fundVarietieValuationDetail")
                    .queryParam("FCODE", fundCode)
                    .build())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(TiantianRealtimeResponse.class)
                .block(Duration.ofSeconds(2)),
            "fetchRealtimeQuote", "code=" + fundCode
        );

        if (resp == null || resp.getExpansion() == null) {
            return null;
        }

        Expansion ex = resp.getExpansion();
        MarketQuote quote = new MarketQuote();
        quote.setFundCode(fundCode);
        quote.setEstimatedPrice(parseBigDecimal(ex.getGz()));
        quote.setEstimatedGrowthRate(parseBigDecimal(ex.getGszzl()));
        quote.setLatestPrice(parseBigDecimal(ex.getDwjz()));

        LocalDate date = parseDate(ex.getGztime());
        if (date == null) {
            date = parseDate(ex.getJzrq());
        }
        if (date == null) {
            date = LocalDate.now();
        }
        quote.setPriceDate(date);
        return quote;
    }

    @Override
    public Optional<Fund> fetchFundDetail(String fundCode) {
        // TODO: 后续可对接 /fundDetail 或相关接口，这里先返回空，避免影响当前功能编译与运行。
        return Optional.empty();
    }

    @Override
    public List<MarketQuote> fetchHistoryPrices(String fundCode, String period) {
        // TODO: 后续对接 /fundHistoryNetWorth 接口，这里先返回空列表，占位。
        return Collections.emptyList();
    }

    @Override
    public List<Fund> fetchRankings(String type, String sortBy, int page, int size) {
        String fundType = mapFundType(type);
        String sortColumn = mapSortColumn(sortBy);

        JsonNode root = executeWithRetry(
            () -> webClient.get()
                .uri(uriBuilder -> uriBuilder
                    .path("/fundMNRank")
                    .queryParam("FundType", fundType)
                    .queryParam("SortColumn", sortColumn)
                    .queryParam("Sort", "desc")
                    .queryParam("pageIndex", page)
                    .queryParam("pageSize", size)
                    .build())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block(Duration.ofSeconds(2)),
            "fetchRankings",
            String.format("type=%s, sortBy=%s, page=%d, size=%d", type, sortBy, page, size)
        );

        if (root == null) {
            return Collections.emptyList();
        }

        JsonNode datas = root.path("Datas");
        if (!datas.isArray()) {
            datas = root.path("data");
        }
        if (!datas.isArray()) {
            // 有的实现可能直接返回数组
            if (root.isArray()) {
                datas = root;
            } else {
                return Collections.emptyList();
            }
        }

        List<Fund> result = new ArrayList<>();
        for (JsonNode node : datas) {
            String code = textOrNull(node, "FCODE");
            String name = textOrNull(node, "SHORTNAME");
            if (code == null || name == null) {
                continue;
            }
            Fund fund = new Fund();
            fund.setCode(code);
            fund.setName(name);
            fund.setType(textOrNull(node, "FTYPE"));
            fund.setCompany(textOrNull(node, "JJGS"));
            result.add(fund);
        }
        return result;
    }

    // -------------------- 工具方法 --------------------

    /**
     * 简单的重试封装：最多 1 次快速重试，失败时记录 warn 日志并返回 null。
     */
    private <T> T executeWithRetry(Supplier<T> supplier, String action, String context) {
        Exception last = null;
        for (int i = 0; i < 2; i++) {
            try {
                return supplier.get();
            } catch (Exception ex) {
                last = ex;
                if (i == 0) {
                    log.debug("[Tiantian] {} failed on first attempt, will retry once. context={}", action, context, ex);
                }
            }
        }
        log.warn("[Tiantian] {} failed after retry. context={}", action, context, last);
        return null;
    }

    private BigDecimal parseBigDecimal(String value) {
        if (value == null || value.isBlank() || "--".equals(value)) {
            return null;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String text = value.trim();
        if (text.length() >= 10) {
            text = text.substring(0, 10);
        }
        try {
            return LocalDate.parse(text);
        } catch (Exception ex) {
            return null;
        }
    }

    private String mapFundType(String type) {
        if (type == null || type.isBlank() || "all".equalsIgnoreCase(type)) {
            return "0"; // 全部
        }
        String t = type.toLowerCase();
        return switch (t) {
            case "stock" -> "25";
            case "mixed" -> "27";
            case "bond" -> "31";
            case "money" -> "35";
            case "index" -> "26";
            default -> "0";
        };
    }

    private String mapSortColumn(String sortBy) {
        if (sortBy == null || sortBy.isBlank()) {
            return "RZDF"; // 日涨幅
        }
        String s = sortBy.toLowerCase();
        return switch (s) {
            case "daily" -> "RZDF";      // 日涨幅
            case "week" -> "SYL_Z";      // 近一周
            case "month" -> "SYL_Y";     // 近一月
            case "3month", "quarter" -> "SYL_3Y"; // 近三月
            case "year" -> "SYL_1N";     // 近一年
            default -> "RZDF";
        };
    }

    private String textOrNull(JsonNode node, String field) {
        JsonNode v = node.get(field);
        if (v == null || v.isNull()) {
            return null;
        }
        String text = v.asText();
        return (text == null || text.isBlank()) ? null : text;
    }

    // -------------------- Tiantian 响应 DTO --------------------

    static class TiantianRealtimeResponse {

        @JsonProperty("Expansion")
        private Expansion expansion;

        public Expansion getExpansion() {
            return expansion;
        }

        public void setExpansion(Expansion expansion) {
            this.expansion = expansion;
        }
    }

    static class Expansion {

        @JsonProperty("FCODE")
        private String fcode;

        @JsonProperty("SHORTNAME")
        private String shortname;

        @JsonProperty("GZTIME")
        private String gztime;

        @JsonProperty("GZ")
        private String gz;

        @JsonProperty("GSZZL")
        private String gszzl;

        @JsonProperty("DWJZ")
        private String dwjz;

        @JsonProperty("JZRQ")
        private String jzrq;

        public String getFcode() {
            return fcode;
        }

        public void setFcode(String fcode) {
            this.fcode = fcode;
        }

        public String getShortname() {
            return shortname;
        }

        public void setShortname(String shortname) {
            this.shortname = shortname;
        }

        public String getGztime() {
            return gztime;
        }

        public void setGztime(String gztime) {
            this.gztime = gztime;
        }

        public String getGz() {
            return gz;
        }

        public void setGz(String gz) {
            this.gz = gz;
        }

        public String getGszzl() {
            return gszzl;
        }

        public void setGszzl(String gszzl) {
            this.gszzl = gszzl;
        }

        public String getDwjz() {
            return dwjz;
        }

        public void setDwjz(String dwjz) {
            this.dwjz = dwjz;
        }

        public String getJzrq() {
            return jzrq;
        }

        public void setJzrq(String jzrq) {
            this.jzrq = jzrq;
        }
    }
}
