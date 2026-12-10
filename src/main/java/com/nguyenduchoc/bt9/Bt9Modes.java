package com.nguyenduchoc.bt9;

import com.nguyenduchoc.bt9.legacy.BT9_SpringSecurity_24162039_NguyenDucHocApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration(proxyBeanMethods = false)
@Import({Bt9Modes.ExampleOne.class, Bt9Modes.ExamplesTwoAndThree.class, Bt9Modes.LegacyBt9.class})
public class Bt9Modes {
    @Configuration(proxyBeanMethods = false)
    @Profile("vi-du-1 & !vi-du-2 & !vi-du-3 & !bt9")
    @Import(ShopCatalog.class)
    @ComponentScan("com.nguyenduchoc.bt9.example1")
    @EntityScan("com.nguyenduchoc.bt9.example1")
    @EnableJpaRepositories("com.nguyenduchoc.bt9.example1")
    static class ExampleOne {
    }

    @Configuration(proxyBeanMethods = false)
    @Profile("(vi-du-2 | vi-du-3) & !vi-du-1 & !bt9")
    @Import(ShopCatalog.class)
    @ComponentScan("com.nguyenduchoc.bt9.examples")
    @EntityScan("com.nguyenduchoc.bt9.examples")
    @EnableJpaRepositories("com.nguyenduchoc.bt9.examples")
    static class ExamplesTwoAndThree {
    }

    @Configuration(proxyBeanMethods = false)
    @Profile("bt9 & !vi-du-1 & !vi-du-2 & !vi-du-3")
    @ComponentScan(basePackages = "com.nguyenduchoc.bt9.legacy", excludeFilters = @ComponentScan.Filter(
            type = FilterType.ASSIGNABLE_TYPE, classes = BT9_SpringSecurity_24162039_NguyenDucHocApplication.class))
    @EntityScan("com.nguyenduchoc.bt9.legacy.entity")
    @EnableJpaRepositories("com.nguyenduchoc.bt9.legacy.repository")
    static class LegacyBt9 {
    }
}
