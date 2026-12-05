<?php
declare(strict_types=1);
define('DB_HOST', getenv('IRRIGATION_DB_HOST') ?: '127.0.0.1');
define('DB_PORT', (int)(getenv('IRRIGATION_DB_PORT') ?: '3307'));
define('DB_NAME', getenv('IRRIGATION_DB_NAME') ?: 'smart_irrigation_network');
define('DB_USER', getenv('IRRIGATION_DB_USER') ?: 'root');
define('DB_PASS', getenv('IRRIGATION_DB_PASS') !== false ? getenv('IRRIGATION_DB_PASS') : '');
const JAVA_SERVICE_URL = 'http://127.0.0.1:8081/api/prim';
