-- Smart Recruit schema upgrade (v10)
-- Focus: talent pool and blacklist base flow

USE smart_recruit;

CREATE TABLE IF NOT EXISTS biz_talent_pool (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    candidate_user_id BIGINT NOT NULL COMMENT 'candidate user id',
    resume_id BIGINT NULL COMMENT 'latest resume id',
    owner_user_id BIGINT NULL COMMENT 'owner HR user id',
    source VARCHAR(32) NOT NULL DEFAULT 'MANUAL' COMMENT 'MANUAL/APPLICATION/OFFER/IMPORT',
    pool_status VARCHAR(24) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE/COMMUNICATING/RESERVE/BLACKLISTED',
    tags VARCHAR(255) NULL COMMENT 'comma separated tags',
    last_contact_time DATETIME NULL COMMENT 'last contact time',
    blacklist_flag TINYINT NOT NULL DEFAULT 0 COMMENT '0-normal,1-blacklist',
    blacklist_reason VARCHAR(255) NULL COMMENT 'reason when blacklisted',
    remark VARCHAR(255) NULL COMMENT 'remark',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_talent_candidate (candidate_user_id),
    KEY idx_pool_status_owner (pool_status, owner_user_id, id),
    KEY idx_pool_blacklist (blacklist_flag, pool_status, id),
    KEY idx_pool_resume (resume_id),
    CONSTRAINT fk_pool_candidate_user FOREIGN KEY (candidate_user_id) REFERENCES sys_user (id),
    CONSTRAINT fk_pool_resume FOREIGN KEY (resume_id) REFERENCES cv_resume (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='talent pool and blacklist';
