-- Smart Recruit schema upgrade (v8)
-- Focus: job lifecycle status + urgent flag + dynamic dictionary support

USE smart_recruit;

DROP PROCEDURE IF EXISTS add_column_if_missing;
DELIMITER //
CREATE PROCEDURE add_column_if_missing(
    IN p_table_name VARCHAR(64),
    IN p_column_name VARCHAR(64),
    IN p_column_definition TEXT
)
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = DATABASE()
          AND table_name = p_table_name
          AND column_name = p_column_name
    ) THEN
        SET @ddl = CONCAT('ALTER TABLE ', p_table_name, ' ADD COLUMN ', p_column_name, ' ', p_column_definition);
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END//
DELIMITER ;

DROP PROCEDURE IF EXISTS exec_if_column_exists;
DELIMITER //
CREATE PROCEDURE exec_if_column_exists(
    IN p_table_name VARCHAR(64),
    IN p_column_name VARCHAR(64),
    IN p_sql TEXT
)
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = DATABASE()
          AND table_name = p_table_name
          AND column_name = p_column_name
    ) THEN
        SET @ddl = p_sql;
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END//
DELIMITER ;

DROP PROCEDURE IF EXISTS drop_column_if_exists;
DELIMITER //
CREATE PROCEDURE drop_column_if_exists(
    IN p_table_name VARCHAR(64),
    IN p_column_name VARCHAR(64)
)
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = DATABASE()
          AND table_name = p_table_name
          AND column_name = p_column_name
    ) THEN
        SET @ddl = CONCAT('ALTER TABLE ', p_table_name, ' DROP COLUMN ', p_column_name);
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END//
DELIMITER ;

DROP PROCEDURE IF EXISTS drop_index_if_exists;
DELIMITER //
CREATE PROCEDURE drop_index_if_exists(
    IN p_table_name VARCHAR(64),
    IN p_index_name VARCHAR(64)
)
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.statistics
        WHERE table_schema = DATABASE()
          AND table_name = p_table_name
          AND index_name = p_index_name
    ) THEN
        SET @ddl = CONCAT('ALTER TABLE ', p_table_name, ' DROP INDEX ', p_index_name);
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END//
DELIMITER ;

CALL add_column_if_missing('job_post', 'status',
    'VARCHAR(16) NOT NULL DEFAULT ''OPEN'' COMMENT ''OPEN/PAUSED/OFFLINE''');
CALL add_column_if_missing('job_post', 'urgent_flag',
    'TINYINT NOT NULL DEFAULT 0 COMMENT ''0-normal,1-urgent''');
CALL add_column_if_missing('job_post', 'update_time',
    'DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT ''update time''');

UPDATE job_post SET status = 'OPEN' WHERE status IS NULL OR status = '';
UPDATE job_post SET urgent_flag = 0 WHERE urgent_flag IS NULL;

CREATE TABLE IF NOT EXISTS sys_dict (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    dict_type VARCHAR(64) NOT NULL COMMENT 'dictionary type',
    dict_code VARCHAR(64) NOT NULL COMMENT 'dictionary code',
    dict_label VARCHAR(128) NOT NULL COMMENT 'display label',
    sort_no INT NOT NULL DEFAULT 0 COMMENT 'sort number',
    enabled TINYINT NOT NULL DEFAULT 1 COMMENT '1-enabled,0-disabled',
    remark VARCHAR(255) NULL COMMENT 'remark',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_dict_type_code (dict_type, dict_code),
    KEY idx_dict_type_enabled_sort (dict_type, enabled, sort_no, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='system dictionary';

-- Compatibility bridge: support legacy sys_dict schema (dict_key/dict_value/sort_order).
CALL add_column_if_missing('sys_dict', 'dict_code',
    'VARCHAR(64) NULL COMMENT ''dictionary code''');
CALL add_column_if_missing('sys_dict', 'dict_label',
    'VARCHAR(128) NULL COMMENT ''display label''');
CALL add_column_if_missing('sys_dict', 'sort_no',
    'INT NULL DEFAULT 0 COMMENT ''sort number''');
CALL add_column_if_missing('sys_dict', 'enabled',
    'TINYINT NOT NULL DEFAULT 1 COMMENT ''1-enabled,0-disabled''');
CALL add_column_if_missing('sys_dict', 'remark',
    'VARCHAR(255) NULL COMMENT ''remark''');
CALL add_column_if_missing('sys_dict', 'create_time',
    'DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP');
CALL add_column_if_missing('sys_dict', 'update_time',
    'DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP');

CALL exec_if_column_exists(
    'sys_dict',
    'dict_key',
    'UPDATE sys_dict SET dict_code = CAST(dict_key AS CHAR) WHERE (dict_code IS NULL OR dict_code = '''') AND dict_key IS NOT NULL'
);
CALL exec_if_column_exists(
    'sys_dict',
    'dict_value',
    'UPDATE sys_dict SET dict_label = dict_value WHERE (dict_label IS NULL OR dict_label = '''') AND dict_value IS NOT NULL'
);
CALL exec_if_column_exists(
    'sys_dict',
    'sort_order',
    'UPDATE sys_dict SET sort_no = sort_order WHERE sort_no IS NULL AND sort_order IS NOT NULL'
);

UPDATE sys_dict SET sort_no = 0 WHERE sort_no IS NULL;
UPDATE sys_dict SET enabled = 1 WHERE enabled IS NULL;
UPDATE sys_dict SET dict_code = CONCAT('K', id) WHERE dict_code IS NULL OR dict_code = '';
UPDATE sys_dict SET dict_label = dict_code WHERE dict_label IS NULL OR dict_label = '';

CALL drop_column_if_exists('sys_dict', 'dict_key');
CALL drop_column_if_exists('sys_dict', 'dict_value');
CALL drop_column_if_exists('sys_dict', 'sort_order');

ALTER TABLE sys_dict
    MODIFY COLUMN dict_type VARCHAR(64) NOT NULL COMMENT 'dictionary type',
    MODIFY COLUMN dict_code VARCHAR(64) NOT NULL COMMENT 'dictionary code',
    MODIFY COLUMN dict_label VARCHAR(128) NOT NULL COMMENT 'display label',
    MODIFY COLUMN sort_no INT NOT NULL DEFAULT 0 COMMENT 'sort number',
    MODIFY COLUMN enabled TINYINT NOT NULL DEFAULT 1 COMMENT '1-enabled,0-disabled',
    MODIFY COLUMN remark VARCHAR(255) NULL COMMENT 'remark';

DROP PROCEDURE IF EXISTS add_index_if_missing;
DELIMITER //
CREATE PROCEDURE add_index_if_missing(
    IN p_table_name VARCHAR(64),
    IN p_index_name VARCHAR(64),
    IN p_index_definition TEXT
)
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.statistics
        WHERE table_schema = DATABASE()
          AND table_name = p_table_name
          AND index_name = p_index_name
    ) THEN
        SET @ddl = CONCAT('ALTER TABLE ', p_table_name, ' ADD ', p_index_definition);
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END//
DELIMITER ;

CALL add_index_if_missing('job_post', 'idx_job_status_urgent_create',
    'KEY idx_job_status_urgent_create (status, urgent_flag, create_time, id)');

CALL add_index_if_missing('cv_resume', 'idx_resume_update_id',
    'KEY idx_resume_update_id (update_time, id)');

CALL drop_index_if_exists('sys_dict', 'uk_type_key');
CALL add_index_if_missing('sys_dict', 'uk_dict_type_code',
    'UNIQUE KEY uk_dict_type_code (dict_type, dict_code)');
CALL add_index_if_missing('sys_dict', 'idx_dict_type_enabled_sort',
    'KEY idx_dict_type_enabled_sort (dict_type, enabled, sort_no, id)');

DROP PROCEDURE IF EXISTS add_column_if_missing;
DROP PROCEDURE IF EXISTS add_index_if_missing;
DROP PROCEDURE IF EXISTS exec_if_column_exists;
DROP PROCEDURE IF EXISTS drop_column_if_exists;
DROP PROCEDURE IF EXISTS drop_index_if_exists;
