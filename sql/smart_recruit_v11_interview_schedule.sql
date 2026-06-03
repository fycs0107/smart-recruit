-- Smart Recruit schema upgrade (v11)
-- Focus: interview scheduling and notification status model

USE smart_recruit;

CREATE TABLE IF NOT EXISTS biz_interview_schedule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    application_id BIGINT NOT NULL COMMENT 'application id',
    candidate_user_id BIGINT NOT NULL COMMENT 'candidate user id',
    interviewer_user_id BIGINT NOT NULL COMMENT 'interviewer user id',
    scheduler_user_id BIGINT NOT NULL COMMENT 'HR/Admin scheduler user id',
    scheduled_time DATETIME NOT NULL COMMENT 'planned interview time',
    duration_minutes INT NOT NULL DEFAULT 60 COMMENT 'duration in minutes',
    meeting_type VARCHAR(24) NOT NULL DEFAULT 'ONLINE' COMMENT 'ONLINE/OFFLINE/PHONE',
    meeting_link VARCHAR(512) NULL COMMENT 'meeting link for online interview',
    meeting_address VARCHAR(255) NULL COMMENT 'meeting address for offline interview',
    status VARCHAR(24) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/CONFIRMED/CANCELLED/COMPLETED',
    candidate_confirm_status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/CONFIRMED/DECLINED',
    interviewer_confirm_status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/CONFIRMED/DECLINED',
    candidate_notify_status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/SENT/FAILED',
    interviewer_notify_status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/SENT/FAILED',
    candidate_notify_time DATETIME NULL COMMENT 'candidate notify timestamp',
    interviewer_notify_time DATETIME NULL COMMENT 'interviewer notify timestamp',
    candidate_confirm_time DATETIME NULL COMMENT 'candidate confirm timestamp',
    interviewer_confirm_time DATETIME NULL COMMENT 'interviewer confirm timestamp',
    cancel_reason VARCHAR(255) NULL COMMENT 'cancel reason',
    remark VARCHAR(255) NULL COMMENT 'remark',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_sched_app_status_time (application_id, status, scheduled_time),
    KEY idx_sched_candidate_status_time (candidate_user_id, status, scheduled_time),
    KEY idx_sched_interviewer_status_time (interviewer_user_id, status, scheduled_time),
    CONSTRAINT fk_sched_application FOREIGN KEY (application_id) REFERENCES biz_application(id),
    CONSTRAINT fk_sched_candidate_user FOREIGN KEY (candidate_user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_sched_interviewer_user FOREIGN KEY (interviewer_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='interview schedule and notification status';
