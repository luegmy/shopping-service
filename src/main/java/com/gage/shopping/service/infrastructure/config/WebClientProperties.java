package com.gage.shopping.service.infrastructure.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@Getter
@Setter
@ConfigurationProperties(prefix = "webclient.products")
public class WebClientProperties {

    private String baseUrl;
    private int connectionTimeout;
    private Duration responseTimeout;
    private int readTimeout;
    private int writeTimeout;
}
