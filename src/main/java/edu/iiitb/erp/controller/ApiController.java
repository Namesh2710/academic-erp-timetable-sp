package edu.iiitb.erp.controller;

import edu.iiitb.erp.security.*;
import edu.iiitb.erp.service.TimetableService;
import java.util.*;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class ApiController {
 private final JdbcTemplate db; private final TimetableService timetable;
 public ApiController(JdbcTemplate db, TimetableService timetable){this.db=db;this.timetable=timetable;}
 @GetMapping("/health") public Map<String,Object> health(){return Map.of("status","ok");}
 @GetMapping("/me") public Map<String,Object> me(Authentication a){OAuth2User u=user(a); Map<String,Object> m=new LinkedHashMap<>(); m.put("role",u.getAttribute("erpRole"));m.put("name",u.getAttribute("erpName"));m.put("email",u.getAttribute("email"));m.put("detail",u.getAttribute("erpDetail"));m.put("studentId",u.getAttribute("erpStudentId"));return m;}
 @GetMapping("/students/me/timetable") public Map<String,Object> myTimetable(Authentication a,@RequestParam(required=false) String year,@RequestParam(required=false) String term){OAuth2User u=user(a); if(!"STUDENT".equals(u.getAttribute("erpRole")))throw forbidden("Only students have a timetable of their own."); return timetable.get(number(u.getAttribute("erpStudentId")),year,term);}
 @GetMapping("/students/{studentId}/timetable") public Map<String,Object> studentTimetable(Authentication a,@PathVariable String studentId,@RequestParam(required=false) String year,@RequestParam(required=false) String term){int id=parseId(studentId,"studentId"); OAuth2User u=user(a); if("STUDENT".equals(u.getAttribute("erpRole"))&&number(u.getAttribute("erpStudentId"))!=id)throw forbidden("You can only view your own timetable."); if(!List.of("STUDENT","ADMIN").contains(u.getAttribute("erpRole")))throw forbidden("Your account does not have access to this."); return timetable.get(id,year,term);}
 @GetMapping("/domains") public Map<String,Object> domains(Authentication a){requireAdmin(a); var items=db.query("SELECT domain_id,program,batch FROM domains ORDER BY program,batch",(r,n)->Map.of("domainId",r.getInt(1),"label",r.getString(2)+" ("+r.getInt(3)+")"));return Map.of("items",items);}
 @GetMapping("/students") public Map<String,Object> search(Authentication a,@RequestParam(defaultValue="") String search,@RequestParam(required=false) String domainId,@RequestParam(defaultValue="1") String page,@RequestParam(defaultValue="10") String pageSize){requireAdmin(a); search=search.trim(); if(search.length()>60)throw bad("search can be at most 60 characters.");int p=parseRange(page,1,1,100000,"page"), size=parseRange(pageSize,10,1,50,"pageSize");Integer d=domainId==null||domainId.isBlank()?null:parseId(domainId,"domainId");String pattern="%"+search.replace("\\","\\\\").replace("%","\\%").replace("_","\\_")+"%";String cond=" WHERE (?='' OR (s.roll_number ILIKE ? ESCAPE '\\' OR s.first_name ILIKE ? ESCAPE '\\' OR s.last_name ILIKE ? ESCAPE '\\' OR (s.first_name||' '||s.last_name) ILIKE ? ESCAPE '\\' OR s.email ILIKE ? ESCAPE '\\')) AND (CAST(? AS INTEGER) IS NULL OR s.domain_id=?)";Integer total=db.queryForObject("SELECT count(*) FROM students s"+cond,Integer.class,search,pattern,pattern,pattern,pattern,pattern,d,d);var rows=db.query("SELECT s.student_id,s.roll_number,s.first_name,s.last_name,s.email,d.domain_id,d.program,d.batch,(SELECT count(*) FROM student_courses sc WHERE sc.student_id=s.student_id) course_count FROM students s JOIN domains d ON d.domain_id=s.domain_id"+cond+" ORDER BY s.roll_number LIMIT ? OFFSET ?",(r,n)->Map.of("studentId",r.getInt("student_id"),"rollNumber",r.getString("roll_number"),"name",r.getString("first_name")+" "+r.getString("last_name"),"email",r.getString("email"),"domain",r.getString("program")+" ("+r.getInt("batch")+")","domainId",r.getInt("domain_id"),"courseCount",r.getInt("course_count")),search,pattern,pattern,pattern,pattern,pattern,d,d,size,(p-1)*size);
 Map<String,Object> out=new LinkedHashMap<>();out.put("page",p);out.put("pageSize",size);out.put("total",total);out.put("totalPages",Math.max(1,(int)Math.ceil(total/(double)size)));out.put("items",rows);return out; }
 private OAuth2User user(Authentication a){if(a==null||!(a.getPrincipal() instanceof OAuth2User u))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Authentication required");return u;}
 private void requireAdmin(Authentication a){if(!"ADMIN".equals(user(a).getAttribute("erpRole")))throw forbidden("Your account does not have access to this.");}
 private static int number(Object x){return Integer.parseInt(String.valueOf(x));}
 private int parseId(String s,String label){try{if(!s.matches("[0-9]{1,9}")||Integer.parseInt(s)<1)throw new Exception();return Integer.parseInt(s);}catch(Exception e){throw bad(label+" must be a positive whole number.");}}
 private int parseRange(String s,int def,int min,int max,String label){if(s==null||s.isBlank())return def;try{if(!s.matches("[0-9]{1,6}"))throw new Exception();int v=Integer.parseInt(s);if(v<min||v>max)throw new Exception();return v;}catch(Exception e){throw bad(label+" must be between "+min+" and "+max+".");}}
 private ResponseStatusException bad(String s){return new ResponseStatusException(HttpStatus.BAD_REQUEST,s);} private ResponseStatusException forbidden(String s){return new ResponseStatusException(HttpStatus.FORBIDDEN,s);}
}
