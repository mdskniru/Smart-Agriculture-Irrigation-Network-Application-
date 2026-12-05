<?php
declare(strict_types=1);
require_once __DIR__ . '/../config/config.php';
header('Content-Type: application/json; charset=utf-8');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type');
if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') { http_response_code(204); exit; }
function db(): PDO {
    static $pdo = null;
    if ($pdo === null) $pdo = new PDO('mysql:host=' . DB_HOST . ';port=' . DB_PORT . ';dbname=' . DB_NAME . ';charset=utf8mb4', DB_USER, DB_PASS, [PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION, PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC, PDO::ATTR_EMULATE_PREPARES => false]);
    return $pdo;
}
function respond(mixed $data, int $status = 200): void { http_response_code($status); echo json_encode($data, JSON_UNESCAPED_UNICODE | JSON_INVALID_UTF8_SUBSTITUTE); exit; }
function body(): array { $data = json_decode(file_get_contents('php://input'), true); if (!is_array($data)) respond(['error' => 'Request body must be valid JSON.'], 400); return $data; }
function method(): string { return $_SERVER['REQUEST_METHOD'] ?? 'GET'; }
function projectId(): int { $id = filter_var($_GET['project_id'] ?? $_POST['project_id'] ?? 1, FILTER_VALIDATE_INT); return $id && $id > 0 ? $id : 1; }
function requireProject(int $id): void { $s=db()->prepare('SELECT id FROM projects WHERE id=?'); $s->execute([$id]); if (!$s->fetch()) respond(['error'=>'Project not found.'],404); }
function jsonError(Throwable $e): void {
    error_log($e->getMessage());
    $status = 500;
    $message = 'Server error. Check the PHP error log.';
    if ($e instanceof PDOException) {
        $state = (string)$e->getCode();
        $driverCode = (int)($e->errorInfo[1] ?? 0);
        if ($driverCode === 1049) {
            $status = 503;
            $message = 'Configured database not found. Check IRRIGATION_DB_NAME before attempting schema initialization.';
        } elseif (str_starts_with($state, '08') || in_array($driverCode, [1045, 2002, 2003], true)) {
            $status = 503;
            $message = 'Database unavailable. Check the MySQL service and IRRIGATION_DB_* connection settings.';
        } elseif ($state === '23000') {
            $status = 409;
            $message = 'Duplicate or related database record. Check the Location ID and pipeline references.';
        } else {
            $status = 500;
            $message = 'Database operation failed. Check the PHP error log.';
        }
    }
    respond(['error' => $message], $status);
}
function readJson(): array { return body(); }
function validText(mixed $value, string $label, int $max, bool $required=true): string { $text=trim((string)$value); if ($required && $text==='') respond(['error'=>"$label is required."],422); if (mb_strlen($text)>$max) respond(['error'=>"$label is too long."],422); return $text; }
