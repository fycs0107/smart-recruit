-- Smart Recruit schema upgrade (v7)
-- Focus: query indexes for list-heavy endpoints
-- Related APIs:
--   GET /sys/candidate/jobs
--   GET /sys/application/myList
--   GET /sys/application/kanban

USE smart_recruit;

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

-- Candidate job list: order by create_time/id with optional keyword filter
CALL add_index_if_missing('job_post', 'idx_job_post_create_id',
    'KEY idx_job_post_create_id (create_time, id)');

-- Candidate my application list: where user_id/status order by update_time/id
CALL add_index_if_missing('biz_application', 'idx_app_user_status_update_id',
    'KEY idx_app_user_status_update_id (user_id, status, update_time, id)');

-- HR kanban: where job_post_id(optional) order by update_time/id
CALL add_index_if_missing('biz_application', 'idx_app_job_update_id',
    'KEY idx_app_job_update_id (job_post_id, update_time, id)');

-- Match top list: where job_post_id order by score/id
CALL add_index_if_missing('job_match_record', 'idx_match_job_score_id',
    'KEY idx_match_job_score_id (job_post_id, score, id)');

-- Timeline query: where application_id order by id
CALL add_index_if_missing('biz_application_log', 'idx_app_log_app_id_id',
    'KEY idx_app_log_app_id_id (application_id, id)');

DROP PROCEDURE IF EXISTS add_index_if_missing;
