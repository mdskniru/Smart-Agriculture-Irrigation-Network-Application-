CREATE DATABASE IF NOT EXISTS smart_irrigation_network CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE smart_irrigation_network;

CREATE TABLE IF NOT EXISTS projects (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  project_name VARCHAR(120) NOT NULL,
  description TEXT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS project_settings (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  project_id BIGINT UNSIGNED NOT NULL UNIQUE,
  default_start_node VARCHAR(32) NULL,
  currency VARCHAR(10) NOT NULL DEFAULT 'BDT',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_settings_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS locations (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  project_id BIGINT UNSIGNED NOT NULL,
  location_id VARCHAR(32) NOT NULL,
  location_name VARCHAR(120) NOT NULL,
  location_type VARCHAR(60) NOT NULL DEFAULT 'Other',
  description VARCHAR(1000) NOT NULL DEFAULT '',
  x_position DECIMAL(10,2) NULL,
  y_position DECIMAL(10,2) NULL,
  is_main_source TINYINT(1) NOT NULL DEFAULT 0,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_location_project_id (project_id, location_id),
  KEY idx_location_project_type (project_id, location_type),
  CONSTRAINT fk_location_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS connections (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  project_id BIGINT UNSIGNED NOT NULL,
  from_location_id VARCHAR(32) NOT NULL,
  to_location_id VARCHAR(32) NOT NULL,
  pipeline_length DECIMAL(12,2) NOT NULL,
  material_type VARCHAR(40) NOT NULL DEFAULT 'PVC',
  cost_per_meter DECIMAL(12,2) NOT NULL,
  total_cost DECIMAL(24,2) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_connection_pair (project_id, from_location_id, to_location_id),
  KEY idx_connection_project (project_id),
  CONSTRAINT fk_connection_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
  CONSTRAINT fk_connection_from FOREIGN KEY (project_id, from_location_id) REFERENCES locations(project_id, location_id) ON DELETE CASCADE,
  CONSTRAINT fk_connection_to FOREIGN KEY (project_id, to_location_id) REFERENCES locations(project_id, location_id) ON DELETE CASCADE,
  CONSTRAINT chk_connection_distinct CHECK (from_location_id <> to_location_id),
  CONSTRAINT chk_connection_length CHECK (pipeline_length > 0),
  CONSTRAINT chk_connection_rate CHECK (cost_per_meter > 0)
) ENGINE=InnoDB;

INSERT INTO projects (id, project_name, description) VALUES (1, 'My Irrigation Network', 'Default irrigation network project')
ON DUPLICATE KEY UPDATE project_name=project_name;
INSERT INTO project_settings (project_id, currency) VALUES (1, 'BDT') ON DUPLICATE KEY UPDATE currency=currency;
