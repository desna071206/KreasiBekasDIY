<?php
// Konfigurasi MySQL (default XAMPP / Laragon)
const DB_HOST = 'localhost';
const DB_NAME = 'kreasibekas';
const DB_USER = 'root';
const DB_PASS = '';

function getPDO(): PDO {
    return new PDO(
        'mysql:host=' . DB_HOST . ';dbname=' . DB_NAME . ';charset=utf8mb4',
        DB_USER, DB_PASS,
        [PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION]
    );
}
