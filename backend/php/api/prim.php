<?php
require_once __DIR__.'/common.php';

try {
    if (method() !== 'POST') respond(['error' => 'POST required.'], 405);

    $pid = projectId();
    requireProject($pid);
    $request = body();
    $pdo = db();

    $nodeQuery = $pdo->prepare(
        'SELECT location_id AS id, location_name AS name
         FROM locations WHERE project_id = ? ORDER BY id'
    );
    $nodeQuery->execute([$pid]);

    $connectionQuery = $pdo->prepare(
        'SELECT from_location_id AS `from`, to_location_id AS `to`,
                pipeline_length AS length, material_type AS material,
                cost_per_meter AS costPerMeter, total_cost AS totalCost
         FROM connections WHERE project_id = ? ORDER BY id'
    );
    $connectionQuery->execute([$pid]);

    $payload = [
        'startNodeId' => trim((string)($request['startNodeId'] ?? '')),
        'nodes' => $nodeQuery->fetchAll(),
        'connections' => $connectionQuery->fetchAll(),
    ];

    $curl = curl_init(JAVA_SERVICE_URL);
    curl_setopt_array($curl, [
        CURLOPT_POST => true,
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_HTTPHEADER => ['Content-Type: application/json', 'Accept: application/json'],
        CURLOPT_POSTFIELDS => json_encode($payload, JSON_THROW_ON_ERROR),
        CURLOPT_CONNECTTIMEOUT => 4,
        CURLOPT_TIMEOUT => 30,
    ]);
    $response = curl_exec($curl);
    $javaStatus = (int)curl_getinfo($curl, CURLINFO_HTTP_CODE);
    $javaContentType = (string)curl_getinfo($curl, CURLINFO_CONTENT_TYPE);
    $curlError = curl_error($curl);
    curl_close($curl);

    if ($response === false) {
        respond([
            'error' => 'Java algorithm service is unavailable. Start the Spring Boot service on port 8081.',
            'detail' => $curlError,
        ], 503);
    }

    $result = json_decode($response, true);
    if (!is_array($result)) {
        error_log('Prim service returned non-JSON data. HTTP '.$javaStatus.'; Content-Type: '.$javaContentType);
        respond([
            'error' => 'Java service returned an invalid JSON response.',
            'java_status' => $javaStatus,
            'java_content_type' => $javaContentType,
        ], 502);
    }

    if ($javaStatus < 200 || $javaStatus >= 300) {
        $message = $result['error'] ?? $result['detail'] ?? $result['title'] ?? 'Java algorithm request failed.';
        respond(['error' => (string)$message, 'java_status' => $javaStatus], $javaStatus >= 400 && $javaStatus <= 599 ? $javaStatus : 502);
    }

    foreach (['success', 'startingNode', 'selectedEdges', 'steps', 'totalMSTCost', 'totalMSTLength', 'status'] as $field) {
        if (!array_key_exists($field, $result)) {
            error_log('Prim service response is missing field: '.$field);
            respond(['error' => 'Java service returned an incomplete algorithm response.'], 502);
        }
    }
    if (!is_bool($result['success']) || !is_array($result['selectedEdges']) || !is_array($result['steps'])) {
        respond(['error' => 'Java service returned an invalid algorithm response structure.'], 502);
    }

    respond($result, $javaStatus);
} catch (Throwable $e) {
    jsonError($e);
}
