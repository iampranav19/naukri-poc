package org.pranav.naukri.common.config;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.instrumentation.logback.appender.v1_0.OpenTelemetryAppender;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Connects the OTEL appender in logback-spring.xml to the OpenTelemetry SDK that Spring Boot builds,
 * so log events are exported over OTLP with the trace and span ids of the request that wrote them.
 * Events logged before this runs are buffered by the appender and sent once it is installed.
 */
@Configuration(proxyBeanMethods = false)
public class OpenTelemetryLogbackConfig {

    @Bean
    InitializingBean openTelemetryAppenderInstaller(OpenTelemetry openTelemetry) {
        return () -> OpenTelemetryAppender.install(openTelemetry);
    }
}
