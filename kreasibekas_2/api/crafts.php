<?php
header('Content-Type: application/json; charset=utf-8');
header('Access-Control-Allow-Origin: *');
require_once __DIR__ . '/../config.php';

// Contoh:
//   crafts.php                     -> semua ide
//   crafts.php?category=Kardus     -> filter kategori
//   crafts.php?q=pot               -> pencarian
//   crafts.php?id=1                -> detail berdasarkan ID
try {
    $pdo = getPDO();
    $sql = "SELECT id,title,category,difficulty,duration,emoji,tools,materials,steps,image FROM crafts WHERE 1=1";
    $p = [];
    if (!empty($_GET['id']))       { $sql .= " AND id = :id";           $p[':id'] = $_GET['id']; }
    if (!empty($_GET['category'])) { $sql .= " AND category = :cat";    $p[':cat'] = $_GET['category']; }
    if (!empty($_GET['q']))        { $sql .= " AND title LIKE :q";      $p[':q'] = '%' . $_GET['q'] . '%'; }
    $sql .= " ORDER BY id ASC";

    $st = $pdo->prepare($sql);
    $st->execute($p);
    $rows = $st->fetchAll(PDO::FETCH_ASSOC);

    foreach ($rows as &$r) {
        $r['id'] = (string)$r['id'];
        $r['duration'] = (int)$r['duration'];
        foreach (['tools', 'materials', 'steps'] as $k) {
            $r[$k] = json_decode($r[$k], true) ?: [];
        }
    }
    echo json_encode(['status' => 'success', 'count' => count($rows), 'data' => $rows], JSON_UNESCAPED_UNICODE);
} catch (Throwable $e) {
    http_response_code(500);
    echo json_encode(['status' => 'error', 'message' => $e->getMessage()]);
}
