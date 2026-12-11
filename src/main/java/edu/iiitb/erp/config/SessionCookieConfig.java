package edu.iiitb.erp.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.session.web.http.CookieSerializer;
import org.springframework.session.web.http.DefaultCookieSerializer;
@Configuration public class SessionCookieConfig {
 @Bean CookieSerializer cookieSerializer(){DefaultCookieSerializer c=new DefaultCookieSerializer();c.setCookieName("erp.sid");c.setUseHttpOnlyCookie(true);c.setSameSite("Lax");return c;}
}
