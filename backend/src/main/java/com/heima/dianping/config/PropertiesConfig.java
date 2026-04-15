package com.heima.dianping.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(HeimaJwtProperties.class)
public class PropertiesConfig {}
