package cn.xiangxiang.cocooshop.base.config;

import cn.hutool.core.lang.UUID;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Objects;

@Component
@Slf4j
public class TraceInterceptor implements HandlerInterceptor {
    // 定义存储开始时间的请求属性key
    private static final String REQUEST_START_TIME = "REQUEST_START_TIME";

    @Value("${spring.application.name:unknown_service}")
    private String serviceName;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 请求开始时间
        long requestStartNanoTime = System.nanoTime();
        request.setAttribute(REQUEST_START_TIME, requestStartNanoTime);

        String globalTraceId = request.getHeader("X-Global-Trace-ID");// 全局链路追踪 Trace-ID
        if (StringUtils.isBlank(globalTraceId)) {
            globalTraceId = "G" + UUID.randomUUID().toString().replace("-", "");
        }
        // 存入日志和响应头
        MDC.put("X-Global-Trace-ID", globalTraceId);
        response.setHeader("X-Global-Trace-ID", globalTraceId);

        // 接收父SpanId（上游服务的SpanId）
        String parentSpanId = request.getHeader("X-Span-ID");
        if (StringUtils.isBlank(parentSpanId)) {
            parentSpanId = "NONE"; // 表示此服务没有上一层服务了
        }
        MDC.put("X-Parent-Span-ID", parentSpanId);

        // 生成当前服务的链路追踪ID
        String spanId = serviceName + "_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        MDC.put("X-Span-ID", spanId);
        response.setHeader("X-Span-ID", spanId);

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, @Nullable Exception ex) throws Exception {
        Long requestStartNanoTime = (Long) request.getAttribute(REQUEST_START_TIME);

        String requestCostTime = null;
        if (Objects.nonNull(requestStartNanoTime)) {
            long costNano = System.nanoTime() - requestStartNanoTime;
            double costMs = costNano / 1_000_000.0; // 纳秒 → 毫秒
            // 将耗时放入MDC（保留2位小数，格式友好）
            requestCostTime = String.format("%.2fms", costMs);
        } else {
            requestCostTime = "0.00ms";
        }

        // 2. 打印最终日志（可选，也可依赖logback格式自动输出）
        log.info("接口请求完成 - URI: {}, METHOD: {}, 耗时: {}, 响应码: {}",
                request.getRequestURI(),
                request.getMethod(),
                requestCostTime,
                response.getStatus());

        // 清除MDC
        MDC.clear();
    }
}
