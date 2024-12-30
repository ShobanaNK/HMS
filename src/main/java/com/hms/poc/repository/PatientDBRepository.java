package com.hms.poc.repository;

import com.hms.poc.model.entity.Patient;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PatientDBRepository extends ListCrudRepository<Patient, Long>, CustomPatientRepo {
    @Modifying
    @Query("""
        UPDATE patients.patient SET deleted_by = 'TEST', deleted_on = CURRENT_TIMESTAMP WHERE id = :id
    """)
    int softDelete(@Param("id") Long id);

  /*  @Query("""
        SELECT * from patients.patient WHERE deleted_on is null
    """)
    List<Patient> findAllActivePatients();*/
}