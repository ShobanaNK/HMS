-------------------------------------------
-- Create the tables and schemas --
-------------------------------------------

----------------------
-- Creating schemas --
----------------------

DROP SCHEMA IF EXISTS patients CASCADE;
CREATE SCHEMA patients;

---------------------
-- Creating tables --
---------------------

--schema1 schema

-- DROP TABLE IF EXISTS patients.patient;
CREATE TABLE patients.patient
(
    id serial PRIMARY KEY,
    name VARCHAR(60) NOT NULL,
    dob DATE NOT NULL,
    gender VARCHAR(60) NOT NULL,
    aadhar_id VARCHAR(60) NOT NULL,
    address VARCHAR(120),
    location VARCHAR(120) NOT NULL,
    phone_number VARCHAR(12) NOT NULL,
    abha_id VARCHAR(60),
    email_id VARCHAR(60),
    emergency_contact_name VARCHAR(60) NOT NULL,
    emergency_relation VARCHAR(60) NOT NULL,
    emergency_contact_number VARCHAR(12) NOT NULL,
    emergency_email_id VARCHAR(50),
    created_on TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(20) NOT NULL,
    deleted_by VARCHAR(20),
    deleted_on TIMESTAMPTZ
);

DROP TABLE IF EXISTS patients.insurance_company;
CREATE TABLE patients.insurance_company
(
    id serial PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    last_updated_on TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    last_updated_by VARCHAR(20) NOT NULL
);

DROP TABLE IF EXISTS patients.patient_insurance;
CREATE TABLE patients.patient_insurance
(
    id serial PRIMARY KEY,
    patient_id INT NOT NULL REFERENCES patients.patient(id),
    insurance_type VARCHAR(20) NOT NULL,
    insurance_company_id INT NOT NULL REFERENCES patients.insurance_company(id),
    policy_number VARCHAR(60) NOT NULL,
    group_number VARCHAR(60),
    subscriber_id VARCHAR(20),
    effective_date VARCHAR(20),
    expiration_date VARCHAR(20),
    last_updated_on TIMESTAMPTZ,
    last_updated_by VARCHAR(20),
    deleted_by VARCHAR(20),
    deleted_on TIMESTAMPTZ
)
