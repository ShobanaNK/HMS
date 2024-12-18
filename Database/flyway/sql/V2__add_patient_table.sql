CREATE TABLE patients.patient
(
    id serial PRIMARY KEY,
    name VARCHAR(60) NOT NULL,
    dob VARCHAR(60) NOT NULL,
    gender VARCHAR(60) NOT NULL,
    aadhar_id VARCHAR(60) NOT NULL,
    deleted_by VARCHAR(60),
    deleted_on VARCHAR(60)
);