-- Smart Recruit schema upgrade (v13)
-- Focus: onboarding profile after candidate accepts offer

USE smart_recruit;

CREATE TABLE IF NOT EXISTS biz_onboarding_profile (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    offer_id BIGINT NOT NULL COMMENT 'offer id',
    candidate_user_id BIGINT NOT NULL COMMENT 'candidate user id',
    status VARCHAR(24) NOT NULL DEFAULT 'PENDING_SUBMISSION' COMMENT 'PENDING_SUBMISSION/SUBMITTED/VERIFIED/REJECTED',
    real_name VARCHAR(64) NULL COMMENT 'real name',
    phone VARCHAR(32) NULL COMMENT 'phone',
    email VARCHAR(128) NULL COMMENT 'email',
    id_card_no VARCHAR(64) NULL COMMENT 'id card number',
    bank_account_name VARCHAR(64) NULL COMMENT 'bank account name',
    bank_account_no VARCHAR(64) NULL COMMENT 'bank account number',
    bank_name VARCHAR(128) NULL COMMENT 'bank name',
    emergency_contact_name VARCHAR(64) NULL COMMENT 'emergency contact name',
    emergency_contact_phone VARCHAR(32) NULL COMMENT 'emergency contact phone',
    education_proof_url VARCHAR(255) NULL COMMENT 'education proof image/file url',
    identity_card_front_url VARCHAR(255) NULL COMMENT 'id card front image url',
    identity_card_back_url VARCHAR(255) NULL COMMENT 'id card back image url',
    address VARCHAR(255) NULL COMMENT 'address',
    submit_time DATETIME NULL COMMENT 'candidate submit time',
    verify_user_id BIGINT NULL COMMENT 'verifier user id',
    verify_time DATETIME NULL COMMENT 'verify/reject time',
    reject_reason VARCHAR(255) NULL COMMENT 'reject reason',
    remark VARCHAR(255) NULL COMMENT 'remark',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_onboard_offer (offer_id),
    KEY idx_onboard_candidate_status (candidate_user_id, status, id),
    KEY idx_onboard_status_verify (status, verify_user_id, id),
    CONSTRAINT fk_onboard_offer FOREIGN KEY (offer_id) REFERENCES biz_offer(id),
    CONSTRAINT fk_onboard_candidate FOREIGN KEY (candidate_user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='candidate onboarding profile';
