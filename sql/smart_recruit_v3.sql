-- Smart Recruit schema upgrade (v3)
-- Focus: biz_application flow, application status log, hr_department tree

CREATE TABLE IF NOT EXISTS hr_department (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    parent_id BIGINT NOT NULL DEFAULT 0 COMMENT '父级部门ID, 0表示根节点',
    name VARCHAR(128) NOT NULL COMMENT '部门名称',
    manager_user_id BIGINT NULL COMMENT '负责人用户ID',
    sort_no INT NOT NULL DEFAULT 0 COMMENT '排序号',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_dept_parent_sort (parent_id, sort_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门组织树';

CREATE TABLE IF NOT EXISTS biz_application (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '候选人用户ID',
    resume_id BIGINT NOT NULL COMMENT '简历ID',
    job_post_id BIGINT NOT NULL COMMENT '岗位ID',
    status VARCHAR(32) NOT NULL COMMENT '状态: APPLIED/SCREENING/INTERVIEW/OFFERED/REJECTED',
    ai_copilot_data JSON NULL COMMENT '面试前AI辅助数据(JSON)',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_app_user (user_id),
    INDEX idx_app_job_status (job_post_id, status),
    INDEX idx_app_resume (resume_id),
    CONSTRAINT fk_app_resume FOREIGN KEY (resume_id) REFERENCES cv_resume(id),
    CONSTRAINT fk_app_job FOREIGN KEY (job_post_id) REFERENCES job_post(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投递申请主表';

CREATE TABLE IF NOT EXISTS biz_application_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    application_id BIGINT NOT NULL COMMENT '申请ID',
    from_status VARCHAR(32) NULL COMMENT '原状态',
    to_status VARCHAR(32) NOT NULL COMMENT '目标状态',
    operator_user_id BIGINT NOT NULL COMMENT '操作人',
    remark VARCHAR(255) NULL COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_app_log_app (application_id, id),
    CONSTRAINT fk_app_log_main FOREIGN KEY (application_id) REFERENCES biz_application(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投递状态流转日志';

