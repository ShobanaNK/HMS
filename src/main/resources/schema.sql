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

DROP TABLE IF EXISTS patients.patient;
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
    last_updated_on TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    last_updated_by VARCHAR(20) NOT NULL,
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
    patient_id BIGINT NOT NULL REFERENCES patients.patient(id),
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
);

DROP TABLE IF EXISTS patients.document_types;
CREATE TABLE patients.document_types
(
    id serial PRIMARY KEY,
    name VARCHAR(20) NOT NULL,
    description VARCHAR(100),
    --template_id VARCHAR(50), for later
    created_on TIMESTAMPTZ,
    created_by VARCHAR(20),
    deleted_by VARCHAR(20),
    deleted_on TIMESTAMPTZ
);

DROP TABLE IF EXISTS patients.patient_document;
CREATE TABLE patients.patient_document
(
    id serial PRIMARY KEY,
    patient_id BIGINT NOT NULL REFERENCES patients.patient(id),
    document_category INT REFERENCES patients.document_types(id),
    document_location VARCHAR(50),
    document_metadata JSONB,
    created_on TIMESTAMPTZ,
    created_by VARCHAR(20),
    deleted_by VARCHAR(20),
    deleted_on TIMESTAMPTZ
);

DROP SCHEMA IF EXISTS ehr CASCADE;
CREATE SCHEMA ehr;

DROP TABLE IF EXISTS ehr.template_store;
create table ehr.template_store
(
    id            serial PRIMARY KEY,
    template_id   VARCHAR(60) not null,
    content       text,
    created_on TIMESTAMPTZ not null,
    created_by VARCHAR(20) NOT NULL,
    deleted_on TIMESTAMPTZ,
    deleted_by VARCHAR(20)
);

DROP TABLE IF EXISTS ehr.patient_ehr;
create table ehr.patient_ehr
(
    id            serial PRIMARY KEY,
    patient_id   BIGINT NOT NULL REFERENCES patients.patient(id) UNIQUE
);

DROP TABLE IF EXISTS ehr.COMPOSITION;
CREATE TABLE ehr.COMPOSITION (
    id            serial PRIMARY KEY,
    ehr_id BIGINT NOT NULL REFERENCES ehr.patient_ehr(id),
    --template_id BIGINT REFERENCES ehr.template_store(id),
    template_id TEXT NOT NULL,
    --node_id TEXT NOT NULL,         -- manage in template
    context_start_time TIMESTAMPTZ NOT NULL,
    composer_name varchar(60) NOT NULL,
    territory_terminology varchar(20) NOT NULL,
    territory_code varchar(20) NOT NULL,
    created_on TIMESTAMP DEFAULT now()
);

/*
DROP TABLE IF EXISTS ehr.composition_context;
CREATE TABLE ehr.composition_context (
    id            serial PRIMARY KEY,
    composition_id BIGINT NOT NULL REFERENCES ehr.composition(id) ON DELETE CASCADE,
    start_time TIMESTAMPTZ NOT NULL
);


DROP TABLE IF EXISTS ehr.composition_composer;
CREATE TABLE ehr.composition_composer (
    id            serial PRIMARY KEY,
    composition_id BIGINT NOT NULL REFERENCES ehr.composition(id) ON DELETE CASCADE,
    name varchar(60) NOT NULL
);

DROP TABLE IF EXISTS ehr.composition_territory;
CREATE TABLE ehr.composition_territory (
    id            serial PRIMARY KEY,
    composition_id BIGINT NOT NULL REFERENCES ehr.composition(id) ON DELETE CASCADE,
    terminology varchar(20) NOT NULL,
    code varchar(20) NOT NULL
);*/

/*
DROP TABLE IF EXISTS ehr.composition_types;
CREATE TABLE ehr.composition_types (
    id serial PRIMARY KEY,
    type varchar(20) not null
);

insert into ehr.composition_types(type) values("OBSERVATION", "EVALUATION", "INSTRUCTION", "ACTION", "EVENT", "CLUSTER");
*/


-- this could be removed it we map templates and archetypes in separate tables as these will be maitained in template structure.
DROP TABLE IF EXISTS ehr.composition_contents;
CREATE TABLE ehr.composition_contents (
    id            serial PRIMARY KEY,
    composition_id BIGINT NOT NULL REFERENCES ehr.composition(id) ON DELETE CASCADE,
    composition_type varchar(20), -- BIGINT NOT NULL REFERENCES ehr.composition_types(id), -- OBSERVATION/INSTRUCTION/EVALUATION/ACTION/CLUSTER
    archetype_id TEXT NOT NULL, -- to do -- -- move to separate archetype table
    node_id TEXT NOT NULL,         -- manage in template
    member_index INT, -- for event , cluster,  activitis
    parent_id BIGINT, --present for clusters. Refers to rows from the same table.
    time TIMESTAMPTZ                  -- Observation event time
);


DROP TABLE IF EXISTS ehr.composition_observation;
CREATE TABLE ehr.composition_observation (
    id serial PRIMARY KEY,
    content_id BIGINT NOT NULL REFERENCES ehr.composition_contents(id) ON DELETE CASCADE,
    archetype_id TEXT NOT NULL,      -- -- to do -- make this to references if possible e.g., "openEHR-EHR-OBSERVATION.blood_pressure.v1"
    magnitude DOUBLE PRECISION,      -- Numeric value (e.g., BP, HR, Temp)
    unit TEXT,                       -- Unit (e.g., mmHg, bpm, °C, kg)
    numerator DOUBLE PRECISION,
    denominator DOUBLE PRECISION,
    code TEXT,                -- For coded elements (e.g., SNOMED CT codes)
    terminology TEXT,          -- Source terminology (e.g., SNOMED, LOINC)
    string_value TEXT,               -- For non-numeric data (e.g., "Mild", "Severe", "Negative")
    boolean_value BOOLEAN,           -- For binary values (e.g., "Present" vs "Absent")
    date_value DATE,
    time_value TIME WITH TIME ZONE,
 --   event_time TIMESTAMPTZ,                  -- Observation time
    hms_notes TEXT, -- move to separate archetype table
    created_on TIMESTAMPTZ DEFAULT now()
);

DROP TABLE IF EXISTS ehr.template_elements;
CREATE TABLE ehr.template_elements (
    id serial PRIMARY KEY,
    template_id BIGINT NOT NULL REFERENCES ehr.template_store(id) ON DELETE CASCADE,
    path TEXT NOT NULL,
    in_context BOOLEAN DEFAULT FALSE,
    rmtype varchar(50) NOT NULL,
    name varchar(50) NOT NULL,
    mincount INT,
    maxcount INT
);

DROP TABLE IF EXISTS ehr.template_element_inputs;
CREATE TABLE ehr.template_element_inputs (
    id serial PRIMARY KEY,
    template_element_id BIGINT NOT NULL REFERENCES ehr.template_elements(id) ON DELETE CASCADE,
    suffix varchar(50) NOT NULL,
    type varchar(50) NOT NULL,
    default_value TEXT,
    validation JSONB,
    list JSONB
);

/*
-- dummy table - mapping handled in code. hms_notes should come here.
DROP TABLE IF EXISTS ehr.composition_element_types;
CREATE TABLE ehr.composition_element_types (
    id serial PRIMARY KEY,
    type varchar(20) not null,
    table_name varchar(30) not null
);

DROP TABLE IF EXISTS ehr.measured_value_elements;
CREATE TABLE ehr.measured_value_elements ( -- this contains recursive data
    id serial PRIMARY KEY,
    content_id BIGINT NOT NULL REFERENCES ehr.composition_contents(id) ON DELETE CASCADE,
    archetype_id TEXT NOT NULL,      -- e.g., "openEHR-EHR-OBSERVATION.blood_pressure.v1" -- move to separate archetype table
    node_id TEXT NOT NULL,         -- e.g., "/blood_pressure/any_event:0/systolic" -- remove it not required. or manage in template
    node_name TEXT NOT NULL, -- e.d systolic -- move to separate archetype table
    terminology varchar(20), -- move to separate archetype table - SNOMED CT/LOINC
    hms_notes TEXT, -- move to separate archetype table
    code varchar(20), -- move to separate archetype table - 271649006 / 8480-6
    magnitude DOUBLE PRECISION,      -- Numeric value (e.g., BP, HR, Temp)
    unit TEXT,                       -- Unit (e.g., mmHg, bpm, °C, kg)
    time TIMESTAMP,                  -- Observation time
    created_on TIMESTAMP DEFAULT now(),
    last_updated_on TIMESTAMP DEFAULT now()
);

DROP TABLE IF EXISTS ehr.string_value_elements;
CREATE TABLE ehr.string_value_elements ( -- this contains recursive data
    id serial PRIMARY KEY,
    content_id BIGINT NOT NULL REFERENCES ehr.composition_contents(id) ON DELETE CASCADE,
    archetype_id TEXT NOT NULL,      -- e.g., "openEHR-EHR-OBSERVATION.blood_pressure.v1" -- move to separate archetype table
    node_id TEXT NOT NULL,         -- e.g., "/blood_pressure/any_event:0/systolic" -- remove it not required. or manage in template
    node_name TEXT NOT NULL, -- e.d systolic -- move to separate archetype table
    terminology varchar(20), -- move to separate archetype table
    code varchar(20), -- move to separate archetype table
    hms_notes TEXT, -- move to separate archetype table
    string_value TEXT,               -- For non-numeric data (e.g., "Mild", "Severe", "Negative")
    time TIMESTAMP,                  -- Observation time
    created_on TIMESTAMP DEFAULT now(),
    last_updated_on TIMESTAMP DEFAULT now()
);

DROP TABLE IF EXISTS ehr.coded_value_elements;
CREATE TABLE ehr.coded_value_elements ( -- this contains recursive data
    id serial PRIMARY KEY,
    content_id BIGINT NOT NULL REFERENCES ehr.composition_contents(id) ON DELETE CASCADE,
    archetype_id TEXT NOT NULL,      -- e.g., "openEHR-EHR-OBSERVATION.blood_pressure.v1" -- move to separate archetype table
    node_id TEXT NOT NULL,         -- e.g., "/blood_pressure/any_event:0/systolic" -- remove it not required. or manage in template
    node_name TEXT NOT NULL, -- e.d systolic -- move to separate archetype table
    terminology varchar(20), -- move to separate archetype table
    code varchar(20), -- move to separate archetype table
    coded_value TEXT,                -- For coded elements (e.g., SNOMED CT codes)
    coded_terminology TEXT,          -- Source terminology (e.g., SNOMED, LOINC)
    hms_notes TEXT, -- move to separate archetype table
    time TIMESTAMP,                  -- Observation time
    created_on TIMESTAMP DEFAULT now(),
    last_updated_on TIMESTAMP DEFAULT now()
);

DROP TABLE IF EXISTS ehr.boolean_value_elements;
CREATE TABLE ehr.boolean_value_elements ( -- this contains recursive data
    id serial PRIMARY KEY,
    content_id BIGINT NOT NULL REFERENCES ehr.composition_contents(id) ON DELETE CASCADE,
    archetype_id TEXT NOT NULL,      -- e.g., "openEHR-EHR-OBSERVATION.blood_pressure.v1" -- move to separate archetype table
    node_id TEXT NOT NULL,         -- e.g., "/blood_pressure/any_event:0/systolic" -- remove it not required. or manage in template
    node_name TEXT NOT NULL, -- e.d systolic -- move to separate archetype table
    terminology varchar(20), -- move to separate archetype table
    code varchar(20), -- move to separate archetype table
    boolean_value BOOLEAN,           -- For binary values (e.g., "Present" vs "Absent")
    hms_notes TEXT, -- move to separate archetype table
    time TIMESTAMP,                  -- Observation time
    created_on TIMESTAMP DEFAULT now(),
    last_updated_on TIMESTAMP DEFAULT now()
);

DROP TABLE IF EXISTS ehr.time_value_elements;
CREATE TABLE ehr.time_value_elements ( -- this contains recursive data
    id serial PRIMARY KEY,
    content_id BIGINT NOT NULL REFERENCES ehr.composition_contents(id) ON DELETE CASCADE,
    archetype_id TEXT NOT NULL,      -- e.g., "openEHR-EHR-OBSERVATION.blood_pressure.v1" -- move to separate archetype table
    node_id TEXT NOT NULL,         -- e.g., "/blood_pressure/any_event:0/systolic" -- remove it not required. or manage in template
    node_name TEXT NOT NULL, -- e.d systolic -- move to separate archetype table
    terminology varchar(20), -- move to separate archetype table
    code varchar(20), -- move to separate archetype table
    date_value DATE,
    time_value TIME WITH TIME ZONE,
    hms_notes TEXT, -- move to separate archetype table
    time TIMESTAMP,                  -- Observation time
    created_on TIMESTAMP DEFAULT now(),
    last_updated_on TIMESTAMP DEFAULT now()
);

*/



INSERT INTO patients.insurance_company(name, last_updated_by, last_updated_on) VALUES('Sample Company 1', 'AutoInsert', null);


INSERT INTO patients.patient(
	name, dob, gender, aadhar_id, address, location, phone_number, abha_id, email_id,
	emergency_contact_name, emergency_contact_number, emergency_email_id, emergency_relation,
	 created_by, created_on, last_updated_by, last_updated_on, deleted_by, deleted_on)
	VALUES('Sample Patient 1', '1990-01-01', 'Male', '123456789823', 'address 1', 'Chennai', '1245678904', null, 'test@gmail.com',
	'EmerCOntact', '4567890432', null, 'Mother',
	'AutoInsert', null,'AutoInsert', null, null, null);

INSERT INTO ehr.patient_ehr(patient_id) VALUES(1);

INSERT INTO patients.patient(
	name, dob, gender, aadhar_id, address, location, phone_number, abha_id, email_id,
	emergency_contact_name, emergency_contact_number, emergency_email_id, emergency_relation,
	 created_by, created_on, last_updated_by, last_updated_on, deleted_by, deleted_on)
	VALUES ('Sample Patient 2', '1990-01-01', 'Male', '123456789823', 'address 1', 'Chennai', '1245678904', null, 'test@gmail.com',
	'EmerCOntact', '4567890432', null, 'Mother',
	'AutoInsert', null, 'AutoInsert', null, null, null);

INSERT INTO patients.patient(
	name, dob, gender, aadhar_id, address, location, phone_number, abha_id, email_id,
	emergency_contact_name, emergency_contact_number, emergency_email_id, emergency_relation,
	 created_by, created_on, last_updated_by, last_updated_on, deleted_by, deleted_on)
	VALUES ('Sample Patient 3', '1990-01-01', 'Male', '123456789823', 'address 1', 'Chennai', '1245678904', null, 'test@gmail.com',
	'EmerCOntact', '4567890432', null, 'Mother',
	'AutoInsert', null, 'AutoInsert', null, null, null);

INSERT INTO patients.patient(
	name, dob, gender, aadhar_id, address, location, phone_number, abha_id, email_id,
	emergency_contact_name, emergency_contact_number, emergency_email_id, emergency_relation,
	 created_by, created_on, last_updated_by, last_updated_on, deleted_by, deleted_on)
	VALUES ('Sample Patient 4', '1990-01-01', 'Male', '123456789823', 'address 1', 'Chennai', '1245678904', null, 'test@gmail.com',
	'EmerCOntact', '4567890432', null, 'Mother',
	'AutoInsert', null, 'AutoInsert', null, null, null);

INSERT INTO patients.patient(
	name, dob, gender, aadhar_id, address, location, phone_number, abha_id, email_id,
	emergency_contact_name, emergency_contact_number, emergency_email_id, emergency_relation,
	 created_by, created_on, last_updated_by, last_updated_on, deleted_by, deleted_on)
	VALUES ('Sample Patient 5', '1990-01-01', 'Male', '123456789823', 'address 1', 'Chennai', '1245678904', null, 'test@gmail.com',
	'EmerCOntact', '4567890432', null, 'Mother',
	'AutoInsert', null, 'AutoInsert', null, null, null);

INSERT INTO patients.patient(
	name, dob, gender, aadhar_id, address, location, phone_number, abha_id, email_id,
	emergency_contact_name, emergency_contact_number, emergency_email_id, emergency_relation,
	 created_by, created_on, last_updated_by, last_updated_on, deleted_by, deleted_on)
	VALUES ('Sample Patient 6', '1990-01-01', 'Male', '123456789823', 'address 1', 'Chennai', '1245678904', null, 'test@gmail.com',
	'EmerCOntact', '4567890432', null, 'Mother',
	'AutoInsert', null, 'AutoInsert', null, null, null);

INSERT INTO patients.patient(
	name, dob, gender, aadhar_id, address, location, phone_number, abha_id, email_id,
	emergency_contact_name, emergency_contact_number, emergency_email_id, emergency_relation,
	 created_by, created_on, last_updated_by, last_updated_on, deleted_by, deleted_on)
	VALUES ('Sample Patient 7', '1990-01-01', 'Male', '123456789823', 'address 1', 'Chennai', '1245678904', null, 'test@gmail.com',
	'EmerCOntact', '4567890432', null, 'Mother',
	'AutoInsert', null, 'AutoInsert', null, null, null);

INSERT INTO patients.patient(
	name, dob, gender, aadhar_id, address, location, phone_number, abha_id, email_id,
	emergency_contact_name, emergency_contact_number, emergency_email_id, emergency_relation,
	 created_by, created_on, last_updated_by, last_updated_on, deleted_by, deleted_on)
	VALUES ('Sample Patient 8', '1990-01-01', 'Male', '123456789823', 'address 1', 'Chennai', '1245678904', null, 'test@gmail.com',
	'EmerCOntact', '4567890432', null, 'Mother',
	'AutoInsert', null, 'AutoInsert', null, null, null);

INSERT INTO patients.patient(
	name, dob, gender, aadhar_id, address, location, phone_number, abha_id, email_id,
	emergency_contact_name, emergency_contact_number, emergency_email_id, emergency_relation,
	 created_by, created_on, last_updated_by, last_updated_on, deleted_by, deleted_on)
	VALUES ('Sample Patient 9', '1990-01-01', 'Male', '123456789823', 'address 1', 'Chennai', '1245678904', null, 'test@gmail.com',
	'EmerCOntact', '4567890432', null, 'Mother',
	'AutoInsert', null, 'AutoInsert', null, null, null);

INSERT INTO patients.patient(
	name, dob, gender, aadhar_id, address, location, phone_number, abha_id, email_id,
	emergency_contact_name, emergency_contact_number, emergency_email_id, emergency_relation,
	 created_by, created_on, last_updated_by, last_updated_on, deleted_by, deleted_on)
	VALUES ('Sample Patient 10', '1990-01-01', 'Male', '123456789823', 'address 1', 'Chennai', '1245678904', null, 'test@gmail.com',
	'EmerCOntact', '4567890432', null, 'Mother',
	'AutoInsert', null, 'AutoInsert', null, null, null);

INSERT INTO patients.patient(
	name, dob, gender, aadhar_id, address, location, phone_number, abha_id, email_id,
	emergency_contact_name, emergency_contact_number, emergency_email_id, emergency_relation,
	 created_by, created_on, last_updated_by, last_updated_on, deleted_by, deleted_on)
	VALUES ('Sample Patient 11', '1990-01-01', 'Male', '123456789823', 'address 1', 'Chennai', '1245678904', null, 'test@gmail.com',
	'EmerCOntact', '4567890432', null, 'Mother',
	'AutoInsert', null, 'AutoInsert', null, null, null);

INSERT INTO patients.patient(name, dob, gender, aadhar_id, address, location, phone_number, abha_id, email_id,
	emergency_contact_name, emergency_contact_number, emergency_email_id, emergency_relation,
	 created_by, created_on, last_updated_by, last_updated_on, deleted_by, deleted_on)
	VALUES ('Sample Patient 12', '1990-01-01', 'Male', '123456789823', 'address 1', 'Chennai', '1245678904', null, 'test@gmail.com',
	'EmerCOntact', '4567890432', null, 'Mother',
	'AutoInsert', null, 'AutoInsert', null, null, null);

--CREATE USER hmsapp WITH ENCRYPTED PASSWORD 'hmsapp';
--  GRANT CONNECT ON DATABASE hmspoc TO hmsapp;
 -- GRANT USAGE ON SCHEMA patients TO hmsapp;
--  GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA patients TO hmsapp;
--  ALTER DEFAULT PRIVILEGES IN SCHEMA patients
--  GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO hmsapp;