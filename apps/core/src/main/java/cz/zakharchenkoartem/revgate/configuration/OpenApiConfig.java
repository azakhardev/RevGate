package cz.zakharchenkoartem.revgate.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    private static final String DESCRIPTION = """
            Protected endpoints use the login cookie of this browser. \
            [Log in with GitHub](/oauth2/authorization/github), then return to this page.

            This only works in the Swagger UI served by core, not in the copy on GitHub Pages.""";

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI().info(new Info()
                .title("RevGate Core API")
                .version("v0")
                .description(DESCRIPTION));
    }
}
