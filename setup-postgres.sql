-- PostgreSQL Setup Script for Clothing Store Microservices
-- Run as postgres superuser: psql -U postgres

-- Create user
CREATE USER localhost WITH PASSWORD 'admin';

-- Create databases
CREATE DATABASE auth_db OWNER localhost;
CREATE DATABASE newsletter_db OWNER localhost;

-- Grant privileges
GRANT ALL PRIVILEGES ON DATABASE auth_db TO localhost;
GRANT ALL PRIVILEGES ON DATABASE newsletter_db TO localhost;

-- List databases
\l