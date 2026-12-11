package edu.iiitb.erp.security;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.*;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.core.user.*;
import org.springframework.stereotype.Service;

@Service
public class ErpOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {
  private final DefaultOAuth2UserService delegate = new DefaultOAuth2UserService();
  private final JdbcTemplate jdbc;
  public ErpOAuth2UserService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

  @Override public OAuth2User loadUser(OAuth2UserRequest request) throws OAuth2AuthenticationException {
    OAuth2User google = delegate.loadUser(request);
    String email = Objects.toString(google.getAttribute("email"), "").trim().toLowerCase(Locale.ROOT);
    Boolean verified = google.getAttribute("email_verified");
    if (email.isBlank()) throw error("no_email");
    if (Boolean.FALSE.equals(verified)) throw error("unverified_email");

    var employees = jdbc.query("SELECT e.employee_id,e.first_name,e.last_name,e.title,d.name department FROM employees e JOIN departments d ON d.department_id=e.department_id WHERE lower(e.email)=?", (rs,n) -> Map.of("id",rs.getInt("employee_id"),"first",rs.getString("first_name"),"last",rs.getString("last_name"),"title",rs.getString("title"),"department",rs.getString("department")), email);
    Map<String,Object> attrs = new HashMap<>(google.getAttributes());
    if (!employees.isEmpty() && employees.get(0).get("department").toString().equalsIgnoreCase("admin")) {
      var e=employees.get(0); attrs.put("erpRole","ADMIN"); attrs.put("erpName",e.get("first")+" "+e.get("last")); attrs.put("erpDetail",e.get("title")+", "+e.get("department")+" department"); attrs.put("erpStudentId",null);
      return new DefaultOAuth2User(List.of(new SimpleGrantedAuthority("ROLE_ADMIN")), attrs, "sub");
    }
    if (!employees.isEmpty()) throw error("not_authorised");
    var students = jdbc.query("SELECT student_id,first_name,last_name,roll_number FROM students WHERE lower(email)=?", (rs,n)->Map.of("id",rs.getInt("student_id"),"first",rs.getString("first_name"),"last",rs.getString("last_name"),"roll",rs.getString("roll_number")), email);
    if (students.isEmpty()) throw error("not_registered");
    var s=students.get(0); attrs.put("erpRole","STUDENT"); attrs.put("erpName",s.get("first")+" "+s.get("last")); attrs.put("erpDetail",s.get("roll")); attrs.put("erpStudentId",s.get("id"));
    return new DefaultOAuth2User(List.of(new SimpleGrantedAuthority("ROLE_STUDENT")), attrs, "sub");
  }
  private OAuth2AuthenticationException error(String code) { return new OAuth2AuthenticationException(new OAuth2Error(code), code); }
}
