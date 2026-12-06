CREATE USER IF NOT EXISTS 'enroll_app'@'localhost' IDENTIFIED BY 'Llabres_Aaron123';
GRANT ALL PRIVILEGES ON enrollment_db.* TO 'enroll_app'@'localhost';
FLUSH PRIVILEGES;
