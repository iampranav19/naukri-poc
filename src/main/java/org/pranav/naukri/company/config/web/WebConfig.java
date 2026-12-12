package org.pranav.naukri.company.config.web;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.method.HandlerTypePredicate;
import org.springframework.web.servlet.config.annotation.ApiVersionConfigurer;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void configureApiVersioning(ApiVersionConfigurer configurer) {
        configurer.useMediaTypeParameter(MediaType.parseMediaType("application/vnd.saharawat+json"),"v")
                .addSupportedVersions("1.0","2.0","3.0").setDefaultVersion("1.0");

    }
    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.addPathPrefix("/naukri/api", HandlerTypePredicate.forBasePackage("org.pranav.naukri"));
    }

    // CORS is configured in JobPortalSecurityConfig.corsConfigurationSource.
}
