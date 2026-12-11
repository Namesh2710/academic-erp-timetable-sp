package edu.iiitb.erp.exception;
import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import org.springframework.web.server.ResponseStatusException;import org.springframework.security.access.AccessDeniedException;import org.springframework.security.core.AuthenticationException;
@RestControllerAdvice public class ApiExceptionHandler {
 @ExceptionHandler(ResponseStatusException.class) public ResponseEntity<?> handle(ResponseStatusException ex,HttpServletRequest req){int status=ex.getStatusCode().value();String code=switch(status){case 400->"BAD_REQUEST";case 401->"UNAUTHENTICATED";case 403->"FORBIDDEN";case 404->"NOT_FOUND";case 503->"DB_UNAVAILABLE";default->"REQUEST_FAILED";};return ResponseEntity.status(status).body(Map.of("error",Map.of("code",code,"message",Objects.toString(ex.getReason(),"Request failed."))));}
 @ExceptionHandler(org.springframework.dao.DataAccessException.class) public ResponseEntity<?> database(Exception ex){return ResponseEntity.status(503).body(Map.of("error",Map.of("code","DB_UNAVAILABLE","message","The database is not reachable right now. Please try again in a moment.")));}
 @ExceptionHandler(Exception.class) public ResponseEntity<?> other(Exception ex,HttpServletRequest req){ex.printStackTrace();return ResponseEntity.status(500).body(Map.of("error",Map.of("code","INTERNAL_ERROR","message","Something went wrong on our side. Please try again.")));}
}
