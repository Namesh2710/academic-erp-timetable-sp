package edu.iiitb.erp.controller;
import org.springframework.stereotype.Controller; import org.springframework.web.bind.annotation.*; import org.springframework.security.core.Authentication; import org.springframework.security.oauth2.core.user.OAuth2User; import org.springframework.beans.factory.annotation.Value; import org.springframework.web.servlet.view.RedirectView;
@Controller public class PageController {
 @Value("${app.google-configured:}") String googleId; @Value("${app.google-secret-configured:}") String googleSecret;
 @GetMapping("/") public String home(Authentication a){ if(!loggedIn(a))return "redirect:/login"; return isAdmin(a)?"redirect:/admin":"redirect:/student"; }
 @GetMapping("/login") public String login(Authentication a){ if(loggedIn(a))return isAdmin(a)?"redirect:/admin":"redirect:/student"; return "forward:/login.html"; }
 @GetMapping("/student") public String student(Authentication a){ if(!loggedIn(a))return "redirect:/login"; return isAdmin(a)?"redirect:/":"forward:/student.html"; }
 @GetMapping("/admin") public String admin(Authentication a){ if(!loggedIn(a))return "redirect:/login"; return isAdmin(a)?"forward:/admin.html":"redirect:/"; }
 @GetMapping("/auth/google") public String google(){ if(googleId.isBlank()||googleSecret.isBlank())return "redirect:/login?error=oauth_not_configured"; return "redirect:/oauth2/authorization/google"; }
 private boolean loggedIn(Authentication a){return a!=null&&a.isAuthenticated()&&a.getPrincipal() instanceof OAuth2User;}
 private boolean isAdmin(Authentication a){return "ADMIN".equals(((OAuth2User)a.getPrincipal()).getAttribute("erpRole"));}
}
