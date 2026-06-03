-- Smart Recruit schema upgrade (v6)
-- Compatibility migration for the existing local database schema.
-- Existing DB already has hr_job_post, biz_application, biz_interview_record, hr_department.

USE smart_recruit;

CREATE TABLE IF NOT EXISTS job_post (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(128) NOT NULL COMMENT '职位名',
    description TEXT NULL COMMENT '职位描述',
    required_skills VARCHAR(1000) NULL COMMENT '所需技能,逗号分隔',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='岗位表';

INSERT INTO job_post (id, title, description, required_skills, create_time)
SELECT id,
       job_title,
       CONCAT('城市: ', city, '\n薪资: ', salary_range, '\n\n', jd_text),
       '',
       COALESCE(create_time, CURRENT_TIMESTAMP)
FROM hr_job_post
ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    description = VALUES(description),
    create_time = VALUES(create_time);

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

CALL add_column_if_missing('hr_department', 'name', 'VARCHAR(128) NULL COMMENT ''部门名称(兼容新代码)''');
CALL add_column_if_missing('hr_department', 'manager_user_id', 'BIGINT NULL COMMENT ''负责人用户ID(兼容新代码)''');
CALL add_column_if_missing('hr_department', 'sort_no', 'INT NOT NULL DEFAULT 0 COMMENT ''排序号(兼容新代码)''');
CALL add_column_if_missing('hr_department', 'update_time', 'DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT ''更新时间(兼容新代码)''');

UPDATE hr_department
SET name = COALESCE(name, dept_name),
    manager_user_id = COALESCE(manager_user_id, leader_id)
WHERE name IS NULL OR manager_user_id IS NULL;

CALL add_column_if_missing('biz_application', 'user_id', 'BIGINT NULL COMMENT ''候选人用户ID(兼容新代码)''');
CALL add_column_if_missing('biz_application', 'job_post_id', 'BIGINT NULL COMMENT ''岗位ID(兼容新代码)''');
CALL add_column_if_missing('biz_application', 'status', 'VARCHAR(32) NULL COMMENT ''状态(兼容新代码)''');
CALL add_column_if_missing('biz_application', 'ai_copilot_data', 'JSON NULL COMMENT ''AI辅助面试数据(兼容新代码)''');
CALL add_column_if_missing('biz_application', 'update_time', 'DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT ''更新时间(兼容新代码)''');

UPDATE biz_application a
JOIN cv_resume r ON r.id = a.resume_id
SET a.user_id = COALESCE(a.user_id, r.user_id),
    a.job_post_id = COALESCE(a.job_post_id, a.job_id),
    a.status = COALESCE(
        a.status,
        CASE a.current_stage
            WHEN 1 THEN 'APPLIED'
            WHEN 2 THEN 'SCREENING'
            WHEN 3 THEN 'INTERVIEW'
            WHEN 4 THEN 'INTERVIEW'
            WHEN 5 THEN 'OFFERED'
            WHEN 6 THEN 'OFFERED'
            WHEN -1 THEN 'REJECTED'
            ELSE 'APPLIED'
        END
    );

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

CALL add_index_if_missing('biz_application', 'uk_app_user_job', 'UNIQUE KEY uk_app_user_job (user_id, job_post_id)');
CALL add_index_if_missing('biz_application', 'idx_app_job_status', 'KEY idx_app_job_status (job_post_id, status)');
CALL add_index_if_missing('hr_department', 'idx_dept_parent_sort', 'KEY idx_dept_parent_sort (parent_id, sort_no)');

DROP PROCEDURE IF EXISTS add_column_if_missing;
DROP PROCEDURE IF EXISTS add_index_if_missing;
