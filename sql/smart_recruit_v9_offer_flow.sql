-- Smart Recruit schema upgrade (v9)
-- Focus: Offer approval + issuance + candidate confirmation flow

USE smart_recruit;

CREATE TABLE IF NOT EXISTS biz_offer (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    application_id BIGINT NOT NULL COMMENT 'biz_application.id',
    candidate_user_id BIGINT NOT NULL COMMENT 'candidate sys_user.id',
    job_post_id BIGINT NOT NULL COMMENT 'job_post.id',
    hr_user_id BIGINT NOT NULL COMMENT 'creator (HR/Admin)',
    status VARCHAR(32) NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT/PENDING_APPROVAL/APPROVED/REJECTED/CANDIDATE_PENDING/CANDIDATE_ACCEPTED/CANDIDATE_DECLINED/CANCELLED',
    offer_title VARCHAR(128) NOT NULL DEFAULT '' COMMENT 'offer title',
    offer_content TEXT NULL COMMENT 'offer content',
    salary_monthly DECIMAL(10,2) NULL COMMENT 'monthly salary',
    expected_onboard_date DATE NULL COMMENT 'expected onboard date',
    approve_user_id BIGINT NULL COMMENT 'approver user id',
    approve_time DATETIME NULL COMMENT 'approval time',
    issue_time DATETIME NULL COMMENT 'issue time to candidate',
    candidate_confirm_time DATETIME NULL COMMENT 'candidate confirm time',
    candidate_remark VARCHAR(255) NULL COMMENT 'candidate confirm remark',
    remark VARCHAR(255) NULL COMMENT 'business remark',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_offer_application (application_id),
    KEY idx_offer_candidate_status (candidate_user_id, status, id),
    KEY idx_offer_status_ctime (status, create_time, id),
    KEY idx_offer_job_status (job_post_id, status, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='offer flow table';
