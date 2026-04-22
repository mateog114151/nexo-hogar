package com.inmobiliaria.nexohogar.config;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.inmobiliaria.nexohogar.filter.JwtValidationFilter;
@Configuration
public class FilterConfig {
    @Bean
    FilterRegistrationBean<JwtValidationFilter> jwtFilter(JwtValidationFilter jwtValidationFilter) {
        FilterRegistrationBean<JwtValidationFilter> rb = new FilterRegistrationBean<>();
        rb.setFilter(jwtValidationFilter);
        rb.addUrlPatterns("/*");
        rb.setOrder(1);
        return rb;
    }
}
