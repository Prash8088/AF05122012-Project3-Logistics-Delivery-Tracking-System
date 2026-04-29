-- Logistics & Delivery Tracking schema + sample data
DROP DATABASE IF EXISTS logistics_db;
CREATE DATABASE logistics_db;
USE logistics_db;

CREATE TABLE users (
    user_id     INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    password    VARCHAR(128) NOT NULL,           -- SHA-256 hex
    role        ENUM('USER','ADMIN') NOT NULL DEFAULT 'USER',
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE agents (
    agent_id    INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    contact     VARCHAR(50)  NOT NULL,
    email       VARCHAR(150) UNIQUE,
    password    VARCHAR(128),                    -- optional, for agent login
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE shipments (
    shipment_id          INT AUTO_INCREMENT PRIMARY KEY,
    tracking_id          VARCHAR(20) NOT NULL UNIQUE,
    user_id              INT NOT NULL,
    sender_name          VARCHAR(100) NOT NULL,
    receiver_name        VARCHAR(100) NOT NULL,
    source               VARCHAR(100) NOT NULL,
    destination          VARCHAR(100) NOT NULL,
    status               ENUM('DISPATCHED','IN_TRANSIT','OUT_FOR_DELIVERY','DELIVERED','CANCELLED')
                            NOT NULL DEFAULT 'DISPATCHED',
    estimated_delivery   DATE,
    agent_id             INT,
    created_at           TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at           TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_ship_user  FOREIGN KEY (user_id)  REFERENCES users(user_id),
    CONSTRAINT fk_ship_agent FOREIGN KEY (agent_id) REFERENCES agents(agent_id)
);

CREATE TABLE tracking_history (
    history_id  INT AUTO_INCREMENT PRIMARY KEY,
    shipment_id INT NOT NULL,
    status      ENUM('DISPATCHED','IN_TRANSIT','OUT_FOR_DELIVERY','DELIVERED','CANCELLED') NOT NULL,
    location    VARCHAR(150),
    note        VARCHAR(255),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_hist_ship FOREIGN KEY (shipment_id) REFERENCES shipments(shipment_id)
        ON DELETE CASCADE
);

CREATE INDEX idx_ship_user   ON shipments(user_id);
CREATE INDEX idx_ship_status ON shipments(status);
CREATE INDEX idx_hist_ship   ON tracking_history(shipment_id);

-- ---------- Sample users ----------
-- SHA-256("admin123") = 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
-- SHA-256("user123")  = 8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92
-- SHA-256("agent123") = 0f5b09a76b6eb96d5b0f07e5b9c6c7c83c2bdcbd49f04e6f89f70a8e4d58c0d4
INSERT INTO users (name, email, password, role) VALUES
('Admin',     'admin@logistics.io', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN'),
('John Doe',  'john@example.com',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'USER');

-- ---------- Sample agents ----------
INSERT INTO agents (name, contact, email, password) VALUES
('Ravi Kumar',  '+91-9876543210', 'agent1@logistics.io', '0f5b09a76b6eb96d5b0f07e5b9c6c7c83c2bdcbd49f04e6f89f70a8e4d58c0d4'),
('Anita Singh', '+91-9123456780', 'agent2@logistics.io', '0f5b09a76b6eb96d5b0f07e5b9c6c7c83c2bdcbd49f04e6f89f70a8e4d58c0d4');

-- ---------- One demo shipment ----------
INSERT INTO shipments (tracking_id, user_id, sender_name, receiver_name, source, destination,
                       status, estimated_delivery, agent_id)
VALUES ('TRK-DEMO0001', 2, 'John Doe', 'Aman Verma', 'Mumbai', 'Bengaluru',
        'IN_TRANSIT', DATE_ADD(CURDATE(), INTERVAL 3 DAY), 1);

INSERT INTO tracking_history (shipment_id, status, location, note) VALUES
(1, 'DISPATCHED', 'Mumbai Hub', 'Picked up from sender'),
(1, 'IN_TRANSIT', 'Pune Hub',   'Arrived at sorting facility');
