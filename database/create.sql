-------------------------------------------
-- Create the tables and schemas --
-------------------------------------------

----------------------
-- Creating schemas --
----------------------

DROP SCHEMA IF EXISTS schema1 CASCADE;
CREATE SCHEMA schema1;

---------------------
-- Creating tables --
---------------------

-- schema1 schema

DROP TABLE IF EXISTS schema1.table1;
CREATE TABLE schema1.table1
(
  field1 INTEGER NOT NULL,
  field2 INTEGER NOT NULL,
  field3 TIMESTAMP NOT NULL,
  field4 VARCHAR(60),
  field5 SMALLINT
);
