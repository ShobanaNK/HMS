package com.hms.poc.utilities;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.FORBIDDEN, reason="Do not have permission")
public class AccessException extends RuntimeException{
    private final String user;
    private final String target;
    public AccessException(String user, String target) {
        this.user = user;
        this.target = target;
        System.out.println(String.format("Improper access by %s", user));
    }

    public String getMessage(){
        return String.format("User %s do not have access to %s.", user, target);
    }
}
