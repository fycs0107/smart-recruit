-- Smart Recruit schema upgrade (v12)
-- Focus: HC request and multi-level approval flow

USE smart_recruit;

CREATE TABLE IF NOT EXISTS biz_hc_request (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    request_no VARCHAR(64) NOT NULL COMMENT 'request number',
    dept_id BIGINT NULL COMMENT 'department id',
    requester_user_id BIGINT NOT NULL COMMENT 'requester user id',
    job_title VARCHAR(128) NOT NULL COMMENT 'requested job title',
    level_name VARCHAR(64) NULL COMMENT 'expected level',
    headcount INT NOT NULL DEFAULT 1 COMMENT 'required headcount',
    budget_min DECIMAL(10,2) NULL COMMENT 'budget min salary',
    budget_max DECIMAL(10,2) NULL COMMENT 'budget max salary',
    urgency VARCHAR(16) NOT NULL DEFAULT 'MEDIUM' COMMENT 'LOW/MEDIUM/HIGH',
    reason TEXT NULL COMMENT 'business reason',
    status VARCHAR(24) NOT NULL DEFAULT 'DRAFT' COMMENT 'DRAFT/PENDING_MANAGER/PENDING_HRBP/APPROVED/REJECTED/CANCELLED',
    manager_approver_user_id BIGINT NOT NULL COMMENT 'manager approver user id',
    hrbp_approver_user_id BIGINT NOT NULL COMMENT 'hrbp approver user id',
    manager_approve_time DATETIME NULL COMMENT 'manager approval time',
    hrbp_approve_time DATETIME NULL COMMENT 'hrbp approval time',
    submitted_time DATETIME NULL COMMENT 'submit time',
    reject_reason VARCHAR(255) NULL COMMENT 'reject reason',
    remark VARCHAR(255) NULL COMMENT 'remark',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_hc_request_no (request_no),
    KEY idx_hc_status_dept (status, dept_id, id),
    KEY idx_hc_requester_status (requester_user_id, status, id),
    KEY idx_hc_approver_status (manager_approver_user_id, hrbp_approver_user_id, status),
    CONSTRAINT fk_hc_requester FOREIGN KEY (requester_user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_hc_manager_approver FOREIGN KEY (manager_approver_user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_hc_hrbp_approver FOREIGN KEY (hrbp_approver_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='HC request and multi-level approval flow';
