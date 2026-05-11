<?php
include_once __DIR__ . '/service/PositionService.php';

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $lat = $_POST['latitude'];
    $lon = $_POST['longitude'];
    $date = $_POST['date'];
    $imei = $_POST['imei'];

    $ps = new PositionService();
    $ps->create(new Position(null, $lat, $lon, $date, $imei));
    echo json_encode(["status" => "success"]);
}