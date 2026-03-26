package com.ai.copilot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "weburl")
public class WebUrlProperties {

    private String webRedirect;

    public String getWebRedirect() {
        return webRedirect;
    }

    public void setWebRedirect(String webRedirect) {
        this.webRedirect = webRedirect;
    }
}
