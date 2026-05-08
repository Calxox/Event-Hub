package au.edu.rmit.sept.webapp.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/h2-console/**") // remove this when it hits main
                )
                .headers(headers -> headers
                        .frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin) // allow frames for H2
                )
                .formLogin(httpForm -> httpForm
                        .loginPage("/login")
                        .loginProcessingUrl("/login") // process login
                        .defaultSuccessUrl("/dashboard") // will be redirected to dashboard but default / for now
                        .failureUrl("/login?error")
                        .permitAll() // allow access to entire site

                ).logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .authorizeHttpRequests(registry -> registry
                        .requestMatchers(
                                "/signup", "/css/**", "/js/**", "/", "/about", "/h2-console/**", "/home").permitAll()
                        .requestMatchers(
                                        "/dashboard/manageUsers/**").hasAnyRole("admin","hadmin")
                        .requestMatchers("/dashboard/transfer-Head-Admin").hasRole("hadmin")
                        .requestMatchers("events/manage").hasAnyRole("organizer","admin","hadmin")
                        .requestMatchers("/events/new").hasRole("organizer")
                        .anyRequest().authenticated()
                )
                .build();
    }


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
