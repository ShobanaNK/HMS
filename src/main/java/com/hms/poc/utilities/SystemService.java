package com.hms.poc.utilities;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SystemService {

    @Value("${server.nodename:local.ehrbase.org}")
    private String systemId;

    public String getSystemId() {

        return systemId;
    }
}
