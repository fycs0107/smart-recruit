-- Full seed data for Smart Recruit (CP-33)
-- Usage:
--   1) Apply schema migrations first (v2 ~ v14)
--   2) source sql/seed_full_test_data.sql;

USE smart_recruit;
SET NAMES utf8mb4;

SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE biz_application_log;
TRUNCATE TABLE interview_evaluation;
TRUNCATE TABLE biz_interview_record;
TRUNCATE TABLE biz_interview_reminder_log;
TRUNCATE TABLE biz_onboarding_profile;
TRUNCATE TABLE biz_offer;
TRUNCATE TABLE biz_hc_request;
TRUNCATE TABLE biz_interview_schedule;
TRUNCATE TABLE biz_talent_pool;
TRUNCATE TABLE biz_application;
TRUNCATE TABLE job_match_record;
TRUNCATE TABLE cv_resume;
TRUNCATE TABLE job_post;
TRUNCATE TABLE hr_job_post;
TRUNCATE TABLE hr_department;
TRUNCATE TABLE sys_dict;
TRUNCATE TABLE sys_user;

SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO sys_user (id, username, password_hash, role_type, phone, email, create_time)
VALUES
(1, 'admin', '123456', 1, '13800000001', 'admin@smartrecruit.local', '2026-06-01 09:00:00'),
(2, 'hr_lead', '123456', 2, '13800000002', 'hr@smartrecruit.local', '2026-06-01 09:01:00'),
(3, 'candidate_zhang', '123456', 3, '13800000003', 'zhang@candidate.local', '2026-06-01 09:02:00'),
(4, 'candidate_li', '123456', 3, '13800000004', 'li@candidate.local', '2026-06-01 09:03:00'),
(5, 'interviewer_wang', '123456', 2, '13800000005', 'interviewer@smartrecruit.local', '2026-06-01 09:04:00');

INSERT INTO hr_department (id, parent_id, dept_name, leader_id, create_time, name, manager_user_id, sort_no, update_time)
VALUES
(1, 0, 'HQ', 1, '2026-06-01 09:10:00', 'HQ', 1, 0, '2026-06-01 09:10:00'),
(2, 1, 'Engineering', 2, '2026-06-01 09:10:00', 'Engineering', 2, 10, '2026-06-01 09:10:00'),
(3, 1, 'Product', 2, '2026-06-01 09:10:00', 'Product', 2, 20, '2026-06-01 09:10:00'),
(4, 1, 'HR', 2, '2026-06-01 09:10:00', 'HR', 2, 30, '2026-06-01 09:10:00');

INSERT INTO biz_hc_request
(id, request_no, dept_id, requester_user_id, job_title, level_name, headcount, budget_min, budget_max, urgency, reason, status, manager_approver_user_id, hrbp_approver_user_id, manager_approve_time, hrbp_approve_time, submitted_time, reject_reason, remark, create_time, update_time)
VALUES
(1, 'HC202606010900000011', 2, 2, 'Java Backend Engineer', 'P6', 2, 20000.00, 32000.00, 'HIGH',
 'Backend demand is increasing and needs immediate hiring.', 'APPROVED', 1, 2, '2026-06-01 09:20:00', '2026-06-01 09:25:00', '2026-06-01 09:15:00', '',
 'Approved baseline HC request', '2026-06-01 09:12:00', '2026-06-01 09:25:00'),
(2, 'HC202606010900000022', 3, 2, 'Product Data Analyst', 'P5', 1, 15000.00, 24000.00, 'MEDIUM',
 'Need one data analyst for conversion funnel optimization.', 'PENDING_HRBP', 1, 2, '2026-06-01 09:40:00', NULL, '2026-06-01 09:35:00', '',
 'Pending HRBP approval', '2026-06-01 09:32:00', '2026-06-01 09:40:00');

INSERT INTO hr_job_post (id, dept_id, job_title, salary_range, city, jd_text, status, create_time)
VALUES
(1, 2, 'Java Backend Engineer', '18k-30k', 'Shanghai', 'Build and optimize backend services for recruitment platform.', 1, '2026-06-01 09:20:00'),
(2, 2, 'AI Application Engineer', '20k-35k', 'Shanghai', 'Integrate resume parsing and matching AI pipelines.', 1, '2026-06-01 09:20:00'),
(3, 3, 'Recruitment Product Tech Manager', '25k-40k', 'Shanghai', 'Drive platform capability and process automation.', 1, '2026-06-01 09:20:00'),
(4, 2, 'Platform Reliability Engineer', '22k-36k', 'Shanghai', 'Own reliability, observability and incident response.', 1, '2026-06-01 09:20:00');

INSERT INTO job_post (id, title, description, required_skills, create_time, status, urgent_flag, update_time)
VALUES
(1, 'Java Backend Engineer', 'Build and optimize backend services for recruitment platform.', 'Java,Spring Boot,MyBatis-Plus,MySQL,Redis,JWT', '2026-06-01 09:21:00', 'OPEN', 1, '2026-06-01 09:21:00'),
(2, 'AI Application Engineer', 'Integrate resume parsing and matching AI pipelines.', 'Java,Spring Boot,Prompt Engineering,JSON,HTTP API', '2026-06-01 09:21:00', 'OPEN', 0, '2026-06-01 09:21:00'),
(3, 'Recruitment Product Tech Manager', 'Drive platform capability and process automation.', 'Architecture,Domain Modeling,Collaboration,Delivery', '2026-06-01 09:21:00', 'OPEN', 0, '2026-06-01 09:21:00'),
(4, 'Platform Reliability Engineer', 'Own reliability, observability and incident response.', 'Java,MySQL,Redis,Monitoring,SRE', '2026-06-01 09:21:00', 'PAUSED', 0, '2026-06-01 09:21:00');

INSERT INTO cv_resume (id, user_id, original_file_url, ai_parsed_json, core_skills, update_time)
VALUES
(1, 3, 'resume/candidate_zhang_java.pdf',
 JSON_OBJECT(
   'name','Zhang San',
   'phone','13800000003',
   'education','Bachelor',
   'recentCompany','Nebula Tech',
   'coreSkills', JSON_ARRAY('Java','Spring Boot','MySQL','Redis','JWT')
 ),
 'Java,Spring Boot,MySQL,Redis,JWT', '2026-06-01 09:30:00'),
(2, 4, 'resume/candidate_li_ai.pdf',
 JSON_OBJECT(
   'name','Li Si',
   'phone','13800000004',
   'education','Master',
   'recentCompany','Future AI',
   'coreSkills', JSON_ARRAY('Java','Prompt Engineering','NLP','MySQL','Redis')
 ),
 'Java,Prompt Engineering,NLP,MySQL,Redis', '2026-06-01 09:31:00'),
(3, 1, 'resume/admin_seed_baseline.pdf',
 JSON_OBJECT(
   'name','Admin Test',
   'phone','13800000001',
   'education','Bachelor',
   'recentCompany','Internal',
   'coreSkills', JSON_ARRAY('Java','Spring Boot','MySQL')
 ),
 'Java,Spring Boot,MySQL', '2026-06-01 09:32:00');

INSERT INTO job_match_record (id, user_id, resume_id, job_post_id, score, evaluation, ai_raw_json, create_time)
VALUES
(1, 3, 1, 1, 88, 'Backend stack fit is high and stability awareness is good.',
 JSON_OBJECT('score', 88, 'evaluation', 'Backend stack fit is high and stability awareness is good.'), '2026-06-01 09:40:00'),
(2, 4, 2, 2, 91, 'AI engineering ability fits this role very well.',
 JSON_OBJECT('score', 91, 'evaluation', 'AI engineering ability fits this role very well.'), '2026-06-01 09:41:00');

INSERT INTO biz_application
(id, resume_id, job_id, current_stage, create_time, user_id, job_post_id, status, ai_copilot_data, update_time)
VALUES
(5, 3, 1, -1, '2026-06-01 09:49:00', 1, 1, 'REJECTED', NULL, '2026-06-01 09:49:00'),
(1, 1, 1, 1, '2026-06-01 09:50:00', 3, 1, 'APPLIED', NULL, '2026-06-01 09:50:00'),
(2, 1, 2, 3, '2026-06-01 09:51:00', 3, 2, 'INTERVIEW', NULL, '2026-06-01 10:20:00'),
(3, 2, 3, 5, '2026-06-01 09:52:00', 4, 3, 'OFFERED', NULL, '2026-06-01 10:30:00'),
(4, 2, 4, -1, '2026-06-01 09:53:00', 4, 4, 'REJECTED', NULL, '2026-06-01 10:35:00');

INSERT INTO biz_application_log (id, application_id, from_status, to_status, operator_user_id, remark, create_time)
VALUES
(11, 5, NULL, 'APPLIED', 1, 'Seed admin baseline apply', '2026-06-01 09:49:00'),
(12, 5, 'APPLIED', 'REJECTED', 2, 'Seed admin baseline rejected', '2026-06-01 09:49:10'),
(1, 1, NULL, 'APPLIED', 3, 'Candidate quick apply', '2026-06-01 09:50:00'),
(2, 2, NULL, 'APPLIED', 3, 'Candidate quick apply', '2026-06-01 09:51:00'),
(3, 2, 'APPLIED', 'SCREENING', 2, 'HR screening pass', '2026-06-01 10:00:00'),
(4, 2, 'SCREENING', 'INTERVIEW', 2, 'Move to interview', '2026-06-01 10:10:00'),
(5, 3, NULL, 'APPLIED', 4, 'Candidate quick apply', '2026-06-01 09:52:00'),
(6, 3, 'APPLIED', 'SCREENING', 2, 'HR screening pass', '2026-06-01 10:00:00'),
(7, 3, 'SCREENING', 'INTERVIEW', 2, 'Move to interview', '2026-06-01 10:10:00'),
(8, 3, 'INTERVIEW', 'OFFERED', 2, 'Interview pass', '2026-06-01 10:30:00'),
(9, 4, NULL, 'APPLIED', 4, 'Candidate quick apply', '2026-06-01 09:53:00'),
(10, 4, 'APPLIED', 'REJECTED', 2, 'Not fit for current role', '2026-06-01 10:35:00');

INSERT INTO interview_evaluation
(id, application_id, interviewer_user_id, technical_score, communication_score, potential_score, risk_notes, overall_comment, ai_suggestion_json, create_time, update_time)
VALUES
(1, 2, 2, 86, 80, 83,
 'Need deeper architecture case follow-up.',
 'Strong fundamentals; recommend an extra architecture round.',
 JSON_OBJECT(
   'hiringSuggestion', 'HOLD',
   'strengths', JSON_ARRAY('Solid backend foundation'),
   'risks', JSON_ARRAY('Limited architecture case depth'),
   'nextStep', 'Arrange architecture deep-dive interview'
 ),
 '2026-06-01 10:15:00', '2026-06-01 10:15:00'),
(2, 3, 2, 90, 88, 89,
 'Risk is manageable.',
 'Overall performance is strong; proceed to offer.',
 JSON_OBJECT(
   'hiringSuggestion', 'GO',
   'strengths', JSON_ARRAY('Balanced AI and backend skills'),
   'risks', JSON_ARRAY('No major risk identified'),
   'nextStep', 'Enter offer process'
 ),
 '2026-06-01 10:25:00', '2026-06-01 10:25:00');

INSERT INTO biz_interview_record
(id, application_id, interviewer_id, ai_copilot_data, manual_score, comments, create_time)
VALUES
(1, 2, 2,
 JSON_OBJECT(
   'radar', JSON_OBJECT('skillMatch', 80, 'stabilityRisk', 40),
   'questions', JSON_ARRAY(JSON_OBJECT('question', 'Describe one high-concurrency optimization case you delivered.', 'intent', 'Validate practical depth'))
 ),
 85,
 'Candidate communication is clear and experience is credible.',
 '2026-06-01 10:12:00');

INSERT INTO biz_offer
(id, application_id, candidate_user_id, job_post_id, hr_user_id, status, offer_title, offer_content, salary_monthly, expected_onboard_date, approve_user_id, approve_time, issue_time, candidate_confirm_time, candidate_remark, remark, create_time, update_time)
VALUES
(1, 3, 4, 3, 2, 'CANDIDATE_ACCEPTED',
 'Recruitment Product Tech Manager Offer',
 'Welcome to join us and drive recruitment platform upgrades.',
 32000.00, '2026-07-15', 1, '2026-06-01 11:00:00', '2026-06-01 11:10:00', '2026-06-01 11:50:00', 'Accept and proceed onboarding',
 'Candidate accepted, onboarding unlocked',
 '2026-06-01 10:55:00', '2026-06-01 11:50:00');

INSERT INTO biz_onboarding_profile
(id, offer_id, candidate_user_id, status, real_name, phone, email, id_card_no, bank_account_name, bank_account_no, bank_name, emergency_contact_name, emergency_contact_phone, education_proof_url, identity_card_front_url, identity_card_back_url, address, submit_time, verify_user_id, verify_time, reject_reason, remark, create_time, update_time)
VALUES
(1, 1, 4, 'PENDING_SUBMISSION', '', '', '', '',
 '', '', '', '', '', '', '', '',
 '', NULL, NULL, NULL, '', 'Onboarding form unlocked',
 '2026-06-01 11:51:00', '2026-06-01 11:51:00');

INSERT INTO biz_interview_schedule
(id, application_id, candidate_user_id, interviewer_user_id, scheduler_user_id, scheduled_time, duration_minutes, meeting_type, meeting_link, meeting_address, status, candidate_confirm_status, interviewer_confirm_status, candidate_notify_status, interviewer_notify_status, candidate_notify_time, interviewer_notify_time, candidate_confirm_time, interviewer_confirm_time, cancel_reason, remark, create_time, update_time)
VALUES
(1, 2, 3, 2, 2, '2026-06-02 15:00:00', 60, 'ONLINE', 'https://meeting.local/interview/1001', '', 'CONFIRMED',
 'CONFIRMED', 'CONFIRMED', 'SENT', 'SENT', '2026-06-01 11:35:00', '2026-06-01 11:35:05', '2026-06-01 11:40:00', '2026-06-01 11:39:30', '', 'Round-1 technical interview',
 '2026-06-01 11:30:00', '2026-06-01 11:40:00'),
(2, 3, 4, 2, 2, '2026-06-03 10:30:00', 45, 'ONLINE', 'https://meeting.local/interview/1002', '', 'CANCELLED',
 'DECLINED', 'PENDING', 'SENT', 'PENDING', '2026-06-01 11:36:00', NULL, '2026-06-01 11:50:00', NULL, 'Candidate time conflict', 'Need reschedule',
 '2026-06-01 11:32:00', '2026-06-01 11:50:00');

INSERT INTO biz_interview_reminder_log
(id, schedule_id, target, reminder_type, send_status, payload_json, create_time)
VALUES
(1, 1, 'CANDIDATE', 'UPCOMING', 'SENT',
 JSON_OBJECT('applicationId', 2, 'scheduledTime', '2026-06-02 15:00:00', 'meetingType', 'ONLINE', 'status', 'CONFIRMED'),
 '2026-06-01 11:36:00'),
(2, 1, 'INTERVIEWER', 'UPCOMING', 'SENT',
 JSON_OBJECT('applicationId', 2, 'scheduledTime', '2026-06-02 15:00:00', 'meetingType', 'ONLINE', 'status', 'CONFIRMED'),
 '2026-06-01 11:36:05');

INSERT INTO biz_talent_pool
(id, candidate_user_id, resume_id, owner_user_id, source, pool_status, tags, last_contact_time, blacklist_flag, blacklist_reason, remark, create_time, update_time)
VALUES
(1, 3, 1, 2, 'APPLICATION', 'ACTIVE', 'java,backend,high-concurrency', '2026-06-01 11:20:00', 0, '', 'High-priority backend follow-up', '2026-06-01 11:20:00', '2026-06-01 11:20:00'),
(2, 4, 2, 2, 'OFFER', 'BLACKLISTED', 'ai,product-tech', '2026-06-01 11:25:00', 1, 'Candidate no-show twice in history', 'Temporarily paused', '2026-06-01 11:25:00', '2026-06-01 11:25:00');

INSERT INTO sys_dict (id, dict_type, dict_code, dict_label, sort_no, enabled, remark, create_time, update_time)
VALUES
(1, 'education_level', 'junior_college', 'Junior College', 10, 1, 'education level', '2026-06-01 09:00:00', '2026-06-01 09:00:00'),
(2, 'education_level', 'bachelor', 'Bachelor', 20, 1, 'education level', '2026-06-01 09:00:00', '2026-06-01 09:00:00'),
(3, 'education_level', 'master', 'Master', 30, 1, 'education level', '2026-06-01 09:00:00', '2026-06-01 09:00:00'),
(4, 'education_level', 'phd', 'PhD', 40, 1, 'education level', '2026-06-01 09:00:00', '2026-06-01 09:00:00'),
(5, 'job_status', 'OPEN', 'Open', 10, 1, 'job lifecycle status', '2026-06-01 09:00:00', '2026-06-01 09:00:00'),
(6, 'job_status', 'PAUSED', 'Paused', 20, 1, 'job lifecycle status', '2026-06-01 09:00:00', '2026-06-01 09:00:00'),
(7, 'job_status', 'OFFLINE', 'Offline', 30, 1, 'job lifecycle status', '2026-06-01 09:00:00', '2026-06-01 09:00:00'),
(8, 'offer_status', 'DRAFT', 'Draft', 10, 1, 'offer lifecycle status', '2026-06-01 09:00:00', '2026-06-01 09:00:00'),
(9, 'offer_status', 'PENDING_APPROVAL', 'Pending Approval', 20, 1, 'offer lifecycle status', '2026-06-01 09:00:00', '2026-06-01 09:00:00'),
(10, 'offer_status', 'APPROVED', 'Approved', 30, 1, 'offer lifecycle status', '2026-06-01 09:00:00', '2026-06-01 09:00:00'),
(11, 'offer_status', 'REJECTED', 'Rejected', 40, 1, 'offer lifecycle status', '2026-06-01 09:00:00', '2026-06-01 09:00:00'),
(12, 'offer_status', 'CANDIDATE_PENDING', 'Candidate Pending', 50, 1, 'offer lifecycle status', '2026-06-01 09:00:00', '2026-06-01 09:00:00'),
(13, 'offer_status', 'CANDIDATE_ACCEPTED', 'Candidate Accepted', 60, 1, 'offer lifecycle status', '2026-06-01 09:00:00', '2026-06-01 09:00:00'),
(14, 'offer_status', 'CANDIDATE_DECLINED', 'Candidate Declined', 70, 1, 'offer lifecycle status', '2026-06-01 09:00:00', '2026-06-01 09:00:00'),
(15, 'offer_status', 'CANCELLED', 'Cancelled', 80, 1, 'offer lifecycle status', '2026-06-01 09:00:00', '2026-06-01 09:00:00'),
(16, 'talent_pool_status', 'ACTIVE', 'Active', 10, 1, 'talent pool status', '2026-06-01 09:00:00', '2026-06-01 09:00:00'),
(17, 'talent_pool_status', 'COMMUNICATING', 'Communicating', 20, 1, 'talent pool status', '2026-06-01 09:00:00', '2026-06-01 09:00:00'),
(18, 'talent_pool_status', 'RESERVE', 'Reserve', 30, 1, 'talent pool status', '2026-06-01 09:00:00', '2026-06-01 09:00:00'),
(19, 'talent_pool_status', 'BLACKLISTED', 'Blacklisted', 40, 1, 'talent pool status', '2026-06-01 09:00:00', '2026-06-01 09:00:00');

ALTER TABLE sys_user AUTO_INCREMENT = 100;
ALTER TABLE hr_department AUTO_INCREMENT = 100;
ALTER TABLE hr_job_post AUTO_INCREMENT = 100;
ALTER TABLE job_post AUTO_INCREMENT = 100;
ALTER TABLE cv_resume AUTO_INCREMENT = 100;
ALTER TABLE job_match_record AUTO_INCREMENT = 100;
ALTER TABLE biz_application AUTO_INCREMENT = 100;
ALTER TABLE biz_application_log AUTO_INCREMENT = 100;
ALTER TABLE interview_evaluation AUTO_INCREMENT = 100;
ALTER TABLE biz_interview_record AUTO_INCREMENT = 100;
ALTER TABLE biz_offer AUTO_INCREMENT = 100;
ALTER TABLE biz_onboarding_profile AUTO_INCREMENT = 100;
ALTER TABLE biz_hc_request AUTO_INCREMENT = 100;
ALTER TABLE biz_interview_schedule AUTO_INCREMENT = 100;
ALTER TABLE biz_interview_reminder_log AUTO_INCREMENT = 100;
ALTER TABLE biz_talent_pool AUTO_INCREMENT = 100;
ALTER TABLE sys_dict AUTO_INCREMENT = 100;
