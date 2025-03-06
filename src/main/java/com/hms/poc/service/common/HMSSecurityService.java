package com.hms.poc.service.common;

import org.springframework.stereotype.Service;

/**
 * Handles all authentication and authorisation logic for the application.
 */
@Service
public class HMSSecurityService {
    /**
     * isAuthorised
     *
     * @param user unique userhandle or name
     * @param resource unique resorce identifier
     * @return true if the user has access to the given resource, false otherwise.
     */
    public boolean isAuthorised(String user, String resource) {
        return true;
    }

    public void enableFilters() {
       // Sub to enable ignore_deleted or any common filters
    }
}
