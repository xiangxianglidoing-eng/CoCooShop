package cn.xiangxiang.cocooshop.base.config;

import cn.hutool.core.lang.UUID;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class TraceInterceptor implements HandlerInterceptor {

    @Value("${spring.application.name}")
    private String serviceName;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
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
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, @Nullable ModelAndView modelAndView) throws Exception {

    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, @Nullable Exception ex) throws Exception {
        // 清除
        MDC.clear();
    }
}
