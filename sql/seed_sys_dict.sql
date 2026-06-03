-- Seed data for sys_dict

INSERT INTO sys_dict (dict_type, dict_code, dict_label, sort_no, enabled, remark)
VALUES
('education_level', 'junior_college', 'Junior College', 10, 1, 'education level'),
('education_level', 'bachelor', 'Bachelor', 20, 1, 'education level'),
('education_level', 'master', 'Master', 30, 1, 'education level'),
('education_level', 'phd', 'PhD', 40, 1, 'education level'),
('job_status', 'OPEN', 'Open', 10, 1, 'job lifecycle status'),
('job_status', 'PAUSED', 'Paused', 20, 1, 'job lifecycle status'),
('job_status', 'OFFLINE', 'Offline', 30, 1, 'job lifecycle status'),
('offer_status', 'DRAFT', 'Draft', 10, 1, 'offer lifecycle status'),
('offer_status', 'PENDING_APPROVAL', 'Pending Approval', 20, 1, 'offer lifecycle status'),
('offer_status', 'APPROVED', 'Approved', 30, 1, 'offer lifecycle status'),
('offer_status', 'REJECTED', 'Rejected', 40, 1, 'offer lifecycle status'),
('offer_status', 'CANDIDATE_PENDING', 'Candidate Pending', 50, 1, 'offer lifecycle status'),
('offer_status', 'CANDIDATE_ACCEPTED', 'Candidate Accepted', 60, 1, 'offer lifecycle status'),
('offer_status', 'CANDIDATE_DECLINED', 'Candidate Declined', 70, 1, 'offer lifecycle status'),
('offer_status', 'CANCELLED', 'Cancelled', 80, 1, 'offer lifecycle status'),
('talent_pool_status', 'ACTIVE', 'Active', 10, 1, 'talent pool status'),
('talent_pool_status', 'COMMUNICATING', 'Communicating', 20, 1, 'talent pool status'),
('talent_pool_status', 'RESERVE', 'Reserve', 30, 1, 'talent pool status'),
('talent_pool_status', 'BLACKLISTED', 'Blacklisted', 40, 1, 'talent pool status')
ON DUPLICATE KEY UPDATE
    dict_label = VALUES(dict_label),
    sort_no = VALUES(sort_no),
    enabled = VALUES(enabled),
    remark = VALUES(remark);
