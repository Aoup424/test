package com.xdy.houduan.config;

import com.xdy.houduan.mapper.SysUserMapper;
import com.xdy.houduan.model.SysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;
import java.util.stream.Collectors;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public FilterRegistrationBean<Utf8Filter> utf8Filter() {
        FilterRegistrationBean<Utf8Filter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new Utf8Filter());
        registration.addUrlPatterns("/*");
        registration.setOrder(0);
        return registration;
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return new UserDetailsService() {
            @Override
            public UserDetails loadUserByUsername(String account) throws UsernameNotFoundException {
                SysUser sysUser = sysUserMapper.findByAccount(account);
                if (sysUser == null) {
                    throw new UsernameNotFoundException("账号不存在: " + account);
                }
                List<String> roleNames = sysUserMapper.findRolesByUserId(sysUser.getId());
                List<SimpleGrantedAuthority> authorities = roleNames.stream()
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList());
                return new User(
                        sysUser.getAccount(),
                        sysUser.getPassword(),
                        sysUser.getActive() != null && sysUser.getActive() == 1,
                        true, true, true,
                        authorities
                );
            }
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeRequests()
                .antMatchers("/login", "/register", "/doRegister", "/css/**", "/js/**", "/img/**", "/uploads/**", "/debug/**").permitAll()
                .antMatchers("/category/**").hasRole("admin")
                .antMatchers("/user/**").hasRole("admin")
                .antMatchers("/admin/**").hasRole("admin")
                .antMatchers("/product/add", "/product/edit/**", "/product/delete/**", "/upload/**").hasRole("admin")
                .antMatchers("/order/**", "/shopping-cart").authenticated()
                .anyRequest().authenticated()
            .and()
            .formLogin()
                .loginPage("/login")
                .loginProcessingUrl("/doLogin")
                .defaultSuccessUrl("/", true)
            .and()
            .logout()
                .logoutSuccessUrl("/login?logout")
            .and()
            .csrf().disable()
            .sessionManagement()
                .sessionFixation().migrateSession()
            .and()
            .headers().frameOptions().sameOrigin();

        return http.build();
    }
}
