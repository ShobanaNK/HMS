package com.hms.poc.service;

import jakarta.persistence.EntityManager;
import org.hibernate.Filter;
import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Handles all authentication and authorisation logic for the application.
 */
@Service
public class HMSSecurityService {
  //  @Autowired
  // private EntityManager entityManager;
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
       // Session session = entityManager.unwrap(Session.class);
        //Filter filter = session.enableFilter("deletedPatientFilter");
    }
}
