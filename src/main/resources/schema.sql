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
