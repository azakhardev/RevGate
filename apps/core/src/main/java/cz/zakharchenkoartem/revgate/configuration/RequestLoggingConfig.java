package cz.zakharchenkoartem.revgate.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.CommonsRequestLoggingFilter;

@Configuration
public class RequestLoggingConfig {

    @Bean
    public CommonsRequestLoggingFilter logFilter() {
        CommonsRequestLoggingFilter filter = new CommonsRequestLoggingFilter();
        filter.setIncludeQueryString(true);
        filter.setIncludeClientInfo(true);
        filter.setIncludeHeaders(true);
        // Hides header secrets (JWT tokens, cookies) from logs
        filter.setHeaderPredicate(header -> !header.equalsIgnoreCase("authorization")
                && !header.equalsIgnoreCase("cookie")
                && !header.equalsIgnoreCase("x-xsrf-token"));
        filter.setIncludePayload(true);
        filter.setMaxPayloadLength(1000);
        return filter;
    }
}