package com.collaboportal.spnohin.config;

import com.collaboportal.common.jwt.config.resolver.KikakuIDArgumentResolver;
import com.collaboportal.common.jwt.config.resolver.UserIdArgumentResolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final KikakuIDArgumentResolver kikakuIDArgumentResolver;
    private final UserIdArgumentResolver userIdArgumentResolver;

    @Autowired
    public WebMvcConfig(KikakuIDArgumentResolver kikakuIDArgumentResolver, UserIdArgumentResolver userIdArgumentResolver) {
        this.kikakuIDArgumentResolver = kikakuIDArgumentResolver;
        this.userIdArgumentResolver = userIdArgumentResolver;
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(kikakuIDArgumentResolver);
        resolvers.add(userIdArgumentResolver);
    }
}
