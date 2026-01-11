-- Initialize Mondial 2030 Database

-- Create tables first
CREATE TABLE IF NOT EXISTS stades (
    id BIGSERIAL PRIMARY KEY,
    nom VARCHAR(255) NOT NULL,
    ville VARCHAR(255),
    pays VARCHAR(255),
    capacite_totale INTEGER
);

CREATE TABLE IF NOT EXISTS matchs (
    id BIGSERIAL PRIMARY KEY,
    equipe_domicile VARCHAR(255) NOT NULL,
    equipe_exterieur VARCHAR(255) NOT NULL,
    date_heure TIMESTAMP,
    stade_id BIGINT REFERENCES stades(id),
    prix_base DECIMAL(10,2),
    statut VARCHAR(50),
    code_match VARCHAR(255) UNIQUE
);

-- Admin table (single admin user)
CREATE TABLE IF NOT EXISTS admins (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL
);

-- Users table (customers)
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone_number VARCHAR(50),
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tickets table (available tickets for matches)
CREATE TABLE IF NOT EXISTS tickets (
    id BIGSERIAL PRIMARY KEY,
    match_id BIGINT NOT NULL REFERENCES matchs(id) ON DELETE CASCADE,
    category VARCHAR(100) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    available_quantity INTEGER NOT NULL DEFAULT 0,
    total_quantity INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Purchases table (user ticket purchases)
CREATE TABLE IF NOT EXISTS purchases (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    ticket_id BIGINT NOT NULL REFERENCES tickets(id) ON DELETE CASCADE,
    quantity INTEGER NOT NULL DEFAULT 1,
    total_price DECIMAL(10,2) NOT NULL,
    purchase_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert sample stadiums (Morocco, Spain, Portugal - Host Countries)
INSERT INTO stades (nom, ville, pays, capacite_totale) VALUES
-- Morocco (2 stadiums)
('Grand Stade Hassan II', 'Casablanca', 'Morocco', 115000),
('Stade Mohammed V', 'Casablanca', 'Morocco', 67000),
-- Spain (2 stadiums)
('Santiago Bernabéu', 'Madrid', 'Spain', 83186),
('Camp Nou', 'Barcelona', 'Spain', 99354),
-- Portugal (2 stadiums)
('Estádio da Luz', 'Lisbon', 'Portugal', 64642),
('Estádio do Dragão', 'Porto', 'Portugal', 50033);

-- Insert sample matches (dates will be set from the application)

-- Insert default admin (username: admin, password: admin)
INSERT INTO admins (username, password) VALUES ('admin', 'admin');

-- Insert sample tickets for matches

