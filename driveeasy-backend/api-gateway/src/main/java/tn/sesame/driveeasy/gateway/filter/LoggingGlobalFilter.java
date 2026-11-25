package tn.sesame.driveeasy.gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
public class LoggingGlobalFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(LoggingGlobalFilter.class);
    private static final String START_TIME = "startTime";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String traceId = UUID.randomUUID().toString().substring(0, 8);
        long startTime = System.currentTimeMillis();
        exchange.getAttributes().put(START_TIME, startTime);

        String path = exchange.getRequest().getURI().getPath();
        String method = exchange.getRequest().getMethod().name();

        log.info("[GATEWAY-REQ] [Trace:{}] {} {}", traceId, method, path);

        // Hook header addition before commit
        exchange.getResponse().beforeCommit(() -> {
            Long start = exchange.getAttribute(START_TIME);
            long duration = (start != null) ? (System.currentTimeMillis() - start) : 0;
            exchange.getResponse().getHeaders().add("X-Gateway-Trace-Id", traceId);
            exchange.getResponse().getHeaders().add("X-Response-Time-Millis", String.valueOf(duration));
            return Mono.empty();
        });

        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            Long start = exchange.getAttribute(START_TIME);
            long duration = (start != null) ? (System.currentTimeMillis() - start) : 0;
            int statusCode = exchange.getResponse().getStatusCode() != null
                    ? exchange.getResponse().getStatusCode().value()
                    : 200;

            log.info("[GATEWAY-RESP] [Trace:{}] {} {} -> Status: {} in {}ms",
                    traceId, method, path, statusCode, duration);
        }));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
