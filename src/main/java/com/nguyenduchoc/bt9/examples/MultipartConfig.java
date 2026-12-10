package com.nguyenduchoc.bt9.examples;


import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.multipart.support.MultipartFilter;

@Configuration
class MultipartConfig {
    @Bean
    FilterRegistrationBean<MultipartFilter> parseMultipartBeforeSecurity() {
        var registration = new FilterRegistrationBean<>(new MultipartFilter());
        registration.addUrlPatterns("/products/edit", "/avatar", "/admin/products/edit", "/admin/videos/edit");
        registration.setOrder(-101);
        return registration;
    }
}
