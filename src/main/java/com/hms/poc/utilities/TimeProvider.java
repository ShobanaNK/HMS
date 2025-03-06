package com.hms.poc.utilities;

import jakarta.annotation.PostConstruct;
import java.time.OffsetDateTime;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.RequestScope;

@RequestScope
@Service
public class TimeProvider {

    private OffsetDateTime now;

    @PostConstruct
    private void init() {
        now = OffsetDateTime.now();
    }

    public OffsetDateTime getNow() {
        return now;
    }
}

