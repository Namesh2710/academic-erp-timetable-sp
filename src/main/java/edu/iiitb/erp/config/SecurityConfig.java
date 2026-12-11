
package edu.iiitb.erp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import edu.iiitb.erp.security.ErpOAuth2UserService;

@Configuration
public class SecurityConfig {

  @Value("${app.google-configured:}")
  private String clientId;

  @Value("${app.google-secret-configured:}")
  private String clientSecret;

  @Bean
  SecurityFilterChain securityFilterChain(
          HttpSecurity http,
          ErpOAuth2UserService users) throws Exception {

    http.csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth
                    .requestMatchers(
                            "/", "/login", "/assets/**", "/media/**",
                            "/error", "/auth/google", "/auth/logout",
                            "/oauth2/**", "/auth/google/callback"
                    ).permitAll()
                    .anyRequest().permitAll()
            )

            .oauth2Login(o -> o
                    .loginPage("/auth/google")
                    .redirectionEndpoint(r ->
                            r.baseUri("/auth/google/callback")
                    )
                    .userInfoEndpoint(u -> u.userService(users))
                    .successHandler(successHandler())
                    .failureHandler((req, res, ex) -> {
                      ex.printStackTrace();
                      res.sendRedirect(
                              "/login?error=" + failureCode(ex.getMessage())
                      );
                    })
            )

            .logout(l -> l
                    .logoutUrl("/auth/logout")
                    .logoutSuccessHandler((req, res, auth) -> {
                      res.setStatus(200);
                      res.setContentType("application/json");
                      res.getWriter().write("{\"ok\":true}");
                    })
                    .invalidateHttpSession(true)
                    .deleteCookies("erp.sid", "JSESSIONID")
            );

    return http.build();
  }

  private AuthenticationSuccessHandler successHandler() {
    return (req, res, auth) -> {
      OAuth2User u = (OAuth2User) auth.getPrincipal();

      res.sendRedirect(
              "ADMIN".equals(u.getAttribute("erpRole"))
                      ? "/admin"
                      : "/student"
      );
    };
  }

  private String failureCode(String m) {
    if (m == null) return "google_failed";

    for (String c : new String[]{
            "not_registered",
            "not_authorised",
            "unverified_email",
            "no_email"
    }) {
      if (m.contains(c)) return c;
    }

    if (m.contains("access_denied")) return "cancelled";

    return "google_failed";
  }
}
