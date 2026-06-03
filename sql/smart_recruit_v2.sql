-- Smart Recruit schema upgrade (v2)
-- MySQL 8.x

CREATE TABLE IF NOT EXISTS job_post (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(128) NOT NULL COMMENT '职位名',
    description TEXT NULL COMMENT '职位描述',
    required_skills VARCHAR(1000) NULL COMMENT '所需技能,逗号分隔',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='岗位表';

CREATE TABLE IF NOT EXISTS job_match_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '发起匹配的用户ID',
    resume_id BIGINT NOT NULL COMMENT '简历ID',
    job_post_id BIGINT NOT NULL COMMENT '岗位ID',
    score INT NOT NULL COMMENT '匹配分',
    evaluation VARCHAR(255) NOT NULL COMMENT '匹配点评',
    ai_raw_json JSON NULL COMMENT 'AI原始返回',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_match_user_resume (user_id, resume_id),
    INDEX idx_match_job_score (job_post_id, score),
    CONSTRAINT fk_match_resume FOREIGN KEY (resume_id) REFERENCES cv_resume(id),
    CONSTRAINT fk_match_job FOREIGN KEY (job_post_id) REFERENCES job_post(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='简历岗位匹配记录';

-- Optional: ensure cv_resume has update_time auto update
ALTER TABLE cv_resume
    MODIFY COLUMN update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;

