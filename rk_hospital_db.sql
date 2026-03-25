CREATE DATABASE rk_hospital_db;
USE rk_hospital_db;

CREATE TABLE Patients (
    patient_id INT PRIMARY KEY auto_increment,
    patient_name NVARCHAR(255),
    status NVARCHAR(50) -- nội trú / ngoại trú
);

CREATE TABLE Medicine_Inventory (
    medicine_id INT PRIMARY KEY auto_increment,
    medicine_name NVARCHAR(255),
    quantity INT NOT NULL CHECK (quantity >= 0)
);

CREATE TABLE Prescription_History (
    id INT PRIMARY KEY auto_increment,
    patient_id INT,
    medicine_id INT,
    date DATETIME DEFAULT current_timestamp(),
    FOREIGN KEY (patient_id) REFERENCES Patients(patient_id),
    FOREIGN KEY (medicine_id) REFERENCES Medicine_Inventory(medicine_id)
);


INSERT INTO Patients (patient_name, status) VALUES
('Nguyễn Văn A', 'Nội trú'),
('Trần Thị B', 'Nội trú'),
('Lê Văn C', 'Ngoại trú'),
('Phạm Thị D', 'Nội trú');


INSERT INTO Medicine_Inventory (medicine_name, quantity) VALUES
('Paracetamol 500mg', 10),
('Amoxicillin 250mg', 5),
('Vitamin C', 20),
('Insulin', 2),
('Morphine', 1);


INSERT INTO Prescription_History (patient_id, medicine_id, date) VALUES
(1, 1, NOW()),
(2, 2, NOW()),
(1, 3, NOW());



CREATE TABLE Patient_Wallet (
    patient_id INT PRIMARY KEY,
    balance DECIMAL(10,2) NOT NULL CHECK (balance >= 0)
);

CREATE TABLE Invoices (
    invoice_id INT PRIMARY KEY AUTO_INCREMENT,
    patient_id INT,
    amount DECIMAL(10,2),
    status VARCHAR(50), -- UNPAID / PAID
    FOREIGN KEY (patient_id) REFERENCES Patients(patient_id)
);

INSERT INTO Patient_Wallet (patient_id, balance) VALUES
(1, 500000),  
(2, 200000),  
(3, 50000),   
(4, 0);       

INSERT INTO Invoices (patient_id, amount, status) VALUES
(1, 300000, 'UNPAID'),
(2, 200000, 'UNPAID'),
(3, 100000, 'UNPAID'),
(4, 50000, 'UNPAID');
