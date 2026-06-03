-- Smart Recruit schema upgrade (v14)
-- Focus: interview reminder log and schedule advanced capabilities

USE smart_recruit;

CREATE TABLE IF NOT EXISTS biz_interview_reminder_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    schedule_id BIGINT NOT NULL COMMENT 'interview schedule id',
    target VARCHAR(16) NOT NULL COMMENT 'CANDIDATE/INTERVIEWER',
    reminder_type VARCHAR(24) NOT NULL COMMENT 'UPCOMING/PENDING_CONFIRM',
    send_status VARCHAR(16) NOT NULL DEFAULT 'SENT' COMMENT 'SENT/FAILED',
    payload_json JSON NULL COMMENT 'reminder payload json',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_reminder_schedule_time (schedule_id, create_time),
    KEY idx_reminder_target_type (target, reminder_type, id),
    CONSTRAINT fk_reminder_schedule FOREIGN KEY (schedule_id) REFERENCES biz_interview_schedule(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='interview reminder logs';
