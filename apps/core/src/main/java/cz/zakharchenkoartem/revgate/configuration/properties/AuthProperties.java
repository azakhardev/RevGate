package cz.zakharchenkoartem.revgate.configuration.properties;

import java.time.Duration;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("app.auth")
public record AuthProperties(
        String jwtSecret,
        @DefaultValue("8h") Duration sessionTtl,
        @DefaultValue("http://localhost:5173") String webUrl,
        @DefaultValue List<String> initialSuperAdmins) {

    @Override
    public String toString() {
        return "AuthProperties[webUrl=" + webUrl + "]";
    }
}
