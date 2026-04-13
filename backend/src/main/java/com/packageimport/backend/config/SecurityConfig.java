package com.packageimport.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.ldap.userdetails.InetOrgPersonContextMapper;

@Configuration
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    private final ApplicationProperties properties;

    public SecurityConfig(ApplicationProperties properties) {
        this.properties = properties;
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        if (!properties.getLdap().isEnabled()) {
            http
                    .csrf().disable()
                    .authorizeRequests()
                    .anyRequest().permitAll();
            return;
        }

        http
                .csrf().disable()
                .authorizeRequests()
                .antMatchers("/api/health").permitAll()
                .anyRequest().authenticated()
                .and()
                .httpBasic();
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        if (!properties.getLdap().isEnabled()) {
            return;
        }

        auth
                .ldapAuthentication()
                .userDnPatterns(properties.getLdap().getUserDnPatterns())
                .groupSearchBase(blankToNull(properties.getLdap().getGroupSearchBase()))
                .contextSource()
                .url(properties.getLdap().getUrl() + "/" + properties.getLdap().getBaseDn())
                .managerDn(blankToNull(properties.getLdap().getManagerDn()))
                .managerPassword(blankToNull(properties.getLdap().getManagerPassword()))
                .and()
                .userDetailsContextMapper(new InetOrgPersonContextMapper());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
