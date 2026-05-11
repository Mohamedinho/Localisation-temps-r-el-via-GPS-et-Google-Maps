<?php
// htdocs/localisation/showPositions.php
header('Content-Type: application/json; charset=utf-8');
include_once __DIR__ . '/service/PositionService.php';

try {
    $ps = new PositionService();
    $data = $ps->getAll();
    
    // Si pas de données, on renvoie une liste vide au lieu de rien
    if (!$data) $data = [];
    
    echo json_encode(["positions" => $data]);
} catch (Exception $e) {
    http_response_code(500);
    echo json_encode(["positions" => [], "error" => $e->getMessage()]);
}
