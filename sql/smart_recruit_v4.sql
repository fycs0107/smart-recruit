-- Smart Recruit schema upgrade (v4)
-- Focus: interview evaluation and dashboard statistics support

CREATE TABLE IF NOT EXISTS interview_evaluation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    application_id BIGINT NOT NULL COMMENT '投递申请ID',
    interviewer_user_id BIGINT NOT NULL COMMENT '面试官用户ID',
    technical_score INT NOT NULL COMMENT '技术能力分 0-100',
    communication_score INT NOT NULL COMMENT '沟通表达分 0-100',
    potential_score INT NOT NULL COMMENT '成长潜力分 0-100',
    risk_notes VARCHAR(500) NULL COMMENT '风险点',
    overall_comment VARCHAR(1000) NULL COMMENT '总评',
    ai_suggestion_json JSON NULL COMMENT 'AI根据面试打分生成的建议',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_eval_application (application_id),
    INDEX idx_eval_interviewer (interviewer_user_id),
    CONSTRAINT fk_eval_application FOREIGN KEY (application_id) REFERENCES biz_application(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='面试官评价表';

