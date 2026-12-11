package edu.iiitb.erp.service;

import java.time.*;import java.util.*;import java.util.stream.*;
import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.stereotype.Service;import org.springframework.web.server.ResponseStatusException;import org.springframework.http.HttpStatus;

@Service public class TimetableService {
 private static final List<String> DAYS=List.of("Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"); private static final Map<String,Integer> TERM=Map.of("Spring",1,"Summer",2,"Monsoon",3);
 private final JdbcTemplate db; public TimetableService(JdbcTemplate db){this.db=db;}
 public Map<String,Object> get(int studentId,String yearText,String termText){
  if((yearText==null)!=(termText==null))throw bad("Give both year and term, or neither."); Integer year=null; if(yearText!=null){if(!yearText.matches("[0-9]{4}"))throw bad("year must be a four digit year, for example 2026.");if(!TERM.containsKey(termText))throw bad("term must be one of: Spring, Summer, Monsoon.");year=Integer.parseInt(yearText);}
  var students=db.query("SELECT s.student_id,s.roll_number,s.first_name,s.last_name,s.email,s.photograph_path,d.domain_id,d.program,d.batch FROM students s JOIN domains d ON d.domain_id=s.domain_id WHERE s.student_id=?",(r,n)->{Map<String,Object> m=new LinkedHashMap<>();m.put("studentId",r.getInt("student_id"));m.put("rollNumber",r.getString("roll_number"));m.put("name",r.getString("first_name")+" "+r.getString("last_name"));m.put("email",r.getString("email"));m.put("domain",r.getString("program")+" ("+r.getInt("batch")+")");m.put("domainId",r.getInt("domain_id"));String photo=r.getString("photograph_path");m.put("photoUrl",photo==null?null:"/media/"+Arrays.stream(photo.split("/")).map(x->java.net.URLEncoder.encode(x,java.nio.charset.StandardCharsets.UTF_8)).collect(Collectors.joining("/")));return m;},studentId);
  if(students.isEmpty())throw new ResponseStatusException(HttpStatus.NOT_FOUND,"No student found with id "+studentId+".");
  List<Map<String, Object>> terms = db.query(
          "SELECT DISTINCT c.academic_year,c.term FROM student_courses sc JOIN courses c ON c.course_id=sc.course_id WHERE sc.student_id=?",
          (r, n) -> {
           Map<String, Object> m = new LinkedHashMap<>();
           m.put("year", r.getInt(1));
           m.put("term", r.getString(2));
           return m;
          },
          studentId
  );  terms.sort((a,b)->rank(b)-rank(a)); Map<String,Object> selected=null;
  if(year!=null)selected=Map.of("year",year,"term",termText);else if(!terms.isEmpty())selected=terms.get(0);
  List<Map<String,Object>> cr=selected==null?List.of():db.query("SELECT c.course_id,c.course_code,c.name,c.description,c.academic_year,c.term,c.credits FROM student_courses sc JOIN courses c ON c.course_id=sc.course_id WHERE sc.student_id=? AND c.academic_year=? AND c.term=? ORDER BY c.course_code",(r,n)->{Map<String,Object> m=new LinkedHashMap<>();m.put("courseId",r.getInt("course_id"));m.put("code",r.getString("course_code"));m.put("name",r.getString("name"));m.put("description",r.getString("description"));m.put("credits",r.getInt("credits"));m.put("year",r.getInt("academic_year"));m.put("term",r.getString("term"));return m;},studentId,selected.get("year"),selected.get("term"));
  List<Map<String,Object>> courses=new ArrayList<>(), sessions=new ArrayList<>(); int credits=0;
  for(var c:cr){int id=(int)c.get("courseId");credits+=(int)c.get("credits");var ss=db.query("SELECT day,start_time,end_time,room,building FROM course_schedule WHERE course_id=? ORDER BY start_time,day",(r,n)->{Map<String,Object> m=new LinkedHashMap<>();m.put("day",r.getString("day"));m.put("start",r.getTime("start_time").toLocalTime().toString().substring(0,5));m.put("end",r.getTime("end_time").toLocalTime().toString().substring(0,5));m.put("room",r.getString("room"));m.put("building",r.getString("building"));return m;},id);
   var faculty=db.query("SELECT e.employee_id,e.first_name,e.last_name,e.title FROM faculty_courses fc JOIN employees e ON e.employee_id=fc.faculty_id WHERE fc.course_id=? ORDER BY e.last_name,e.first_name",(r,n)->Map.of("employeeId",r.getInt(1),"name",r.getString(2)+" "+r.getString(3),"title",r.getString(4)),id);
   var specs=db.query("SELECT sp.specialisation_id,sp.code,sp.name FROM specialisation_course scs JOIN specialisation sp ON sp.specialisation_id=scs.specialisation_id WHERE scs.course_id=? ORDER BY sp.name",(r,n)->Map.of("id",r.getInt(1),"code",r.getString(2),"name",r.getString(3)),id);
   c.put("faculty",faculty);c.put("specialisations",specs);c.put("sessions",ss);courses.add(c);
   for(var s:ss){Map<String,Object> flat=new LinkedHashMap<>();flat.put("courseId",id);flat.put("courseCode",c.get("code"));flat.put("courseName",c.get("name"));flat.putAll(s);sessions.add(flat);}
  }
  sessions.sort(Comparator.comparingInt((Map<String,Object> s)->DAYS.indexOf((String)s.get("day"))).thenComparingInt(s->minutes((String)s.get("start"))));
  List<Map<String,Object>> conflicts=new ArrayList<>(); for(int i=0;i<sessions.size();i++)for(int j=i+1;j<sessions.size();j++){var a=sessions.get(i);var b=sessions.get(j);if(!a.get("day").equals(b.get("day")))continue;if(minutes((String)b.get("start"))>=minutes((String)a.get("end")))break;if(a.get("courseId").equals(b.get("courseId")))continue;Map<String,Object> x=new LinkedHashMap<>();x.put("day",a.get("day"));x.put("start",minutes((String)a.get("start"))>=minutes((String)b.get("start"))?a.get("start"):b.get("start"));x.put("end",minutes((String)a.get("end"))<=minutes((String)b.get("end"))?a.get("end"):b.get("end"));x.put("courseIds",List.of(a.get("courseId"),b.get("courseId")));x.put("courseCodes",List.of(a.get("courseCode"),b.get("courseCode")));conflicts.add(x);}
  for(var s:sessions){boolean clash=conflicts.stream().anyMatch(c->c.get("day").equals(s.get("day"))&&((List<?>)c.get("courseIds")).contains(s.get("courseId"))&&minutes((String)s.get("start"))<minutes((String)c.get("end"))&&minutes((String)c.get("start"))<minutes((String)s.get("end")));s.put("clash",clash);}
  int mins=sessions.stream().mapToInt(s->minutes((String)s.get("end"))-minutes((String)s.get("start"))).sum();Map<String,Object> summary=Map.of("courseCount",courses.size(),"totalCredits",credits,"sessionsPerWeek",sessions.size(),"weeklyHours",Math.round(mins/60.0*10)/10.0);
  Map<String,Object> out=new LinkedHashMap<>();out.put("student",students.get(0));out.put("selectedTerm",selected);out.put("availableTerms",terms);out.put("summary",summary);out.put("courses",courses);out.put("sessions",sessions);out.put("conflicts",conflicts);out.put("unscheduledCourseIds",courses.stream().filter(c->((List<?>)c.get("sessions")).isEmpty()).map(c->c.get("courseId")).toList());return out;
 }
 private int rank(Map<String,Object> t){return (int)t.get("year")*10+TERM.getOrDefault(t.get("term"),0);} private int minutes(String s){String[] p=s.split(":");return Integer.parseInt(p[0])*60+Integer.parseInt(p[1]);} private ResponseStatusException bad(String s){return new ResponseStatusException(HttpStatus.BAD_REQUEST,s);}
}
