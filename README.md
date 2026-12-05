# Smart Agriculture Irrigation Network Designer

A local full stack irrigation network planner. The browser UI uses vanilla JavaScript and SVG, PHP provides JSON APIs and PDO persistence, MySQL stores projects, and the Spring Boot service runs Prim's minimum spanning tree algorithm in Java 17.

## Local setup (XAMPP on Windows)

1. Use XAMPP with PHP 8.2+, Apache, and MySQL/MariaDB; enable `pdo_mysql`, `curl`, and `mbstring`.
2. Add this Apache include to `C:\xampp\apache\conf\extra\httpd-vhosts.conf`, then restart Apache:

   ```apache
   Include "C:/Users/skniru/OneDrive/Documents/All project/Smart Agriculture Irrigation Network/backend/apache/smart-irrigation.conf"
   ```

   The included Alias serves this workspace at `/smart-irrigation` even though it is outside `htdocs`. Open the app at `http://127.0.0.1/smart-irrigation/`.
3. Start MySQL. Preserve your existing database and configure the current MySQL host, port, user, and password through `IRRIGATION_DB_HOST`, `IRRIGATION_DB_PORT`, `IRRIGATION_DB_NAME`, `IRRIGATION_DB_USER`, and `IRRIGATION_DB_PASS` environment variables (defaults are host `127.0.0.1`, XAMPP port `3307`, database `smart_irrigation_network`, user `root`, blank password).
4. Only if the database has not already been initialized, import `database/smart_irrigation_network.sql` through phpMyAdmin. The schema uses `IF NOT EXISTS` and does not drop existing data.
6. Install Java 17 and Maven. In another terminal, run:

   ```powershell
   cd backend/java
   mvn spring-boot:run
   ```

   The Java service listens on `http://127.0.0.1:8081` (8080 is used by the local Apache service). PHP calls its `/api/prim` endpoint. The health endpoint is `/api/health`.

The API URL is pinned to `http://127.0.0.1/smart-irrigation/backend/php/api`, so POST/PUT/DELETE requests never go to VS Code Live Server. MySQL and Java must be running for their features. If Java is stopped, PHP-backed screens remain available and Prim returns an actionable API error.

## Features

- Independent saved projects with project scoped locations and pipelines.
- Location CRUD, type filters, duplicate ID protection, and connection aware deletion.
- Undirected pipeline CRUD with duplicate pair protection and backend cost recalculation.
- Dynamic database sourced SVG graph with drag to position, saved coordinates, zoom controls, and wheel zoom.
- Cost overview distinguishing all available pipelines from selected MST connections.
- Java `PriorityQueue` based Prim implementation with exact `BigDecimal` edge weights (`length × cost per meter`), trace steps, and disconnected component reporting.
- Step controls and animation, MST results, printable report, and CSV export.

## API

The browser calls `backend/php/api/` endpoints: `nodes.php`, `connections.php`, `costs.php`, `graph.php`, `prim.php`, and `project.php`. Requests are scoped by `project_id`; project 1 is the seeded default. JSON API errors include an `error` field and an appropriate HTTP status.

## Notes

- CSV and browser print are implemented without paid services. PDF output can be created by choosing “Save as PDF” in the browser print dialog.
- Graph positions use SVG viewBox coordinates and are persisted in `locations.x_position` / `y_position`.
- The UI intentionally has no demo farm data; create locations in the database-backed project.
