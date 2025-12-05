package com.collaboportal.common.spring.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;

import com.collaboportal.common.filter.MaintenanceModeFilter;

@AutoConfiguration
public class MaintenanceFilterConfig {
    Logger log = LoggerFactory.getLogger(getClass());

    public MaintenanceFilterConfig() {
        log.debug("ポート番号修正準備しています。");
    }

    @Bean
    @Order(3)
    @ConditionalOnClass(MaintenanceModeFilter.class)
    public FilterRegistrationBean<MaintenanceModeFilter> maintenanceModeFilter() {
        FilterRegistrationBean<MaintenanceModeFilter> bean = new FilterRegistrationBean<>();
        bean.setFilter(new MaintenanceModeFilter());
        bean.addUrlPatterns("/mr/*", "/mr", "/", "/auth/callback", "/index.html");
        return bean;
    }
}
