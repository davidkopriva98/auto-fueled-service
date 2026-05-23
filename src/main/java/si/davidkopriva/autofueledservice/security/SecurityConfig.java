package si.davidkopriva.autofueledservice.security;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.preauth.AbstractPreAuthenticatedProcessingFilter;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.security.web.authentication.preauth.RequestHeaderAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/** Configures our application with Spring Security to restrict access to our API endpoints. */
@EnableWebSecurity
@Configuration
public class SecurityConfig {

  @Value("${security.skip-preauth:false}")
  private boolean skipPreAuth;

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
        .csrf(AbstractHttpConfigurer::disable) // Safe because Authelia handles session security
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

    if (skipPreAuth) {
      http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll()).cors(cors -> cors.configurationSource(corsConfigurationSource()));
    } else {
      http.authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
          .addFilterBefore(preAuthFilter(), AbstractPreAuthenticatedProcessingFilter.class);
    }

    return http.build();
  }

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(List.of("*")); // Allow all origins
    configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
    configuration.setAllowedHeaders(List.of("*"));
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }

  @Bean
  public RequestHeaderAuthenticationFilter preAuthFilter() {
    RequestHeaderAuthenticationFilter filter = new RequestHeaderAuthenticationFilter();
    // This MUST match the header defined in gateway.conf ($http_remote_user)
    filter.setPrincipalRequestHeader("Remote-User");
    filter.setAuthenticationManager(authentication -> {
      String name = (String) authentication.getPrincipal();
      return new PreAuthenticatedAuthenticationToken(name, "N/A", AuthorityUtils.NO_AUTHORITIES);
    });
    filter.setExceptionIfHeaderMissing(true);
    return filter;
  }
}
