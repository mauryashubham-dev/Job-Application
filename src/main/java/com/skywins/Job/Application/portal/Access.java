package com.skywins.Job.Application.portal;
import com.skywins.Job.Application.user.*;
import com.skywins.Job.Application.company.*;
import com.skywins.Job.Application.job.*;
import com.skywins.Job.Application.review.*;
import java.util.*;
import lombok.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;


@RestControllerAdvice
public class Access {
 static void allow(boolean allowed){if(!allowed) throw new ResponseStatusException(HttpStatus.FORBIDDEN);}
 static void check(boolean valid){if(!valid) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);}
 static boolean admin(User u){return "ADMIN".equals(u.getRole());}
 static boolean owns(User u,Company c){return "COMPANY".equals(u.getRole()) && c!=null && u.getId().equals(c.getOwnerId());}
 static boolean text(String s){return s!=null&&!s.isBlank()&&s.length()<=255;}
 static <T> T require(Optional<T> value){return value.orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
 @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
 @ResponseStatus(HttpStatus.CONFLICT)
 Map<String,String> conflict(){return Map.of("error","Duplicate entry or record still in use");}
}
