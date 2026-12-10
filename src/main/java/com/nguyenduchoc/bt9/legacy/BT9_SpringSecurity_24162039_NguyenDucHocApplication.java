package com.nguyenduchoc.bt9.legacy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;
import com.nguyenduchoc.bt9.Bt9Modes;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.DisposableBean;
import com.nguyenduchoc.bt9.legacy.repository.JpaConfig;

@SpringBootConfiguration
@EnableAutoConfiguration
@Import(Bt9Modes.class)
public class BT9_SpringSecurity_24162039_NguyenDucHocApplication extends SpringBootServletInitializer {
    public static void main(String[] args) {
        // The legacy JpaConfig factory is not compatible with DevTools' restart classloader.
        if (System.getProperty("spring.devtools.restart.enabled") == null)
            System.setProperty("spring.devtools.restart.enabled", "false");
        SpringApplication.run(BT9_SpringSecurity_24162039_NguyenDucHocApplication.class, args);
    }
    @Override protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) { return builder.sources(BT9_SpringSecurity_24162039_NguyenDucHocApplication.class); }
    @Bean
    @Profile("bt9")
    DisposableBean closeJpaFactory() { return JpaConfig::shutdown; }
}
