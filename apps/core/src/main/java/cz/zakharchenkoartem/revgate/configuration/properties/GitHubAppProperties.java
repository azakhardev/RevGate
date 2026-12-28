package cz.zakharchenkoartem.revgate.configuration.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("app.github")
public record GitHubAppProperties(
        String appId,
        String appSlug,
        String clientId,
        String clientSecret,
        String privateKeyPath,
        @DefaultValue("https://api.github.com") String apiUrl,
        @DefaultValue("https://github.com") String webUrl) {

    @Override
    public String toString() {
        return "GitHubAppProperties[appSlug=" + appSlug + "]";
    }
}
