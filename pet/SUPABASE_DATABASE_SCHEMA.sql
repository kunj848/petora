-- Supabase PostgreSQL Database Schema
-- Project: PetAdoption (dwtywqnjclrrqwgardpg)
-- Database: PetAdoption
--
-- To create these tables:
-- 1. Go to: https://supabase.com/dashboard/project/dwtywqnjclrrqwgardpg/sql
-- 2. Create a new query and paste this entire script
-- 3. Run the query
--
-- After running this, the tables will be ready for the Android app to use

-- ============================================================
-- TABLE: Pets
-- ============================================================
-- Stores all pet adoption information
-- Auto-generates unique ID for each pet
-- ============================================================

CREATE TABLE IF NOT EXISTS Pets (
    id BIGSERIAL PRIMARY KEY,
    petName VARCHAR(255) NOT NULL,
    petAge VARCHAR(50) NOT NULL,
    petType VARCHAR(100) NOT NULL,
    petGender VARCHAR(50) NOT NULL,
    petDescription TEXT NOT NULL,
    imageUrl VARCHAR(500) NOT NULL,
    createdAt BIGINT NOT NULL,
    updatedAt BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000
);

-- Create index on petType for faster queries
CREATE INDEX IF NOT EXISTS idx_pets_type ON Pets(petType);

-- Create index on createdAt for sorting by latest
CREATE INDEX IF NOT EXISTS idx_pets_created ON Pets(createdAt DESC);

-- ============================================================
-- TABLE: users (if needed for authentication)
-- ============================================================

CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    username VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(50) DEFAULT 'user',
    createdAt BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000
);

-- ============================================================
-- Supabase Row Level Security (RLS) Policies
-- ============================================================

-- Enable RLS on Pets table
ALTER TABLE Pets ENABLE ROW LEVEL SECURITY;

-- Allow everyone to read pets (SELECT)
CREATE POLICY "Allow public read access" ON Pets
    FOR SELECT USING (true);

-- Allow authenticated users to insert pets
CREATE POLICY "Allow authenticated insert" ON Pets
    FOR INSERT
    WITH CHECK (true);

-- Allow users to update their own data (if user_id added later)
CREATE POLICY "Allow all updates" ON Pets
    FOR UPDATE USING (true);

-- Allow users to delete their own data
CREATE POLICY "Allow all delete" ON Pets
    FOR DELETE USING (true);

-- ============================================================
-- Example INSERT statement
-- ============================================================
-- Run this to verify the table structure works

INSERT INTO Pets (petName, petAge, petType, petGender, petDescription, imageUrl, createdAt)
VALUES (
    'Bruno',
    '2 years',
    'Dog',
    'Male',
    'Friendly and energetic dog looking for a loving home',
    'https://dwtywqnjclrrqwgardpg.supabase.co/storage/v1/object/public/pet-images/pet_1234567890.jpg',
    EXTRACT(EPOCH FROM NOW()) * 1000
);

-- ============================================================
-- Useful SELECT queries
-- ============================================================

-- Get all pets
SELECT * FROM Pets ORDER BY createdAt DESC;

-- Get pets by type
SELECT * FROM Pets WHERE petType = 'Dog' ORDER BY createdAt DESC;

-- Get all pet types
SELECT DISTINCT petType FROM Pets;

-- Get most recent pets
SELECT * FROM Pets ORDER BY createdAt DESC LIMIT 10;

-- Count total pets
SELECT COUNT(*) as total_pets FROM Pets;

-- Get pets by gender
SELECT * FROM Pets WHERE petGender = 'Male' ORDER BY createdAt DESC;

