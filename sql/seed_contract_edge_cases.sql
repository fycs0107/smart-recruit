-- Contract edge-case seed pack (CP-43)
-- Usage:
--   1) source sql/seed_full_test_data.sql
--   2) source sql/seed_contract_edge_cases.sql

USE smart_recruit;
SET NAMES utf8mb4;

-- cleanup (idempotent re-run)
DELETE FROM biz_onboarding_profile WHERE id = 9001 OR offer_id = 9001;
DELETE FROM biz_offer WHERE id = 9001;
DELETE FROM biz_interview_schedule WHERE id = 9001;
DELETE FROM biz_talent_pool WHERE id = 9001;
DELETE FROM biz_application_log WHERE application_id = 9001 OR id IN (9001, 9002, 9003, 9004);
DELETE FROM biz_application WHERE id = 9001;
DELETE FROM cv_resume WHERE id = 9001;
DELETE FROM sys_user WHERE id = 6;
DELETE FROM biz_hc_request WHERE id = 9001;

INSERT INTO sys_user (id, username, password_hash, role_type, phone, email, create_time)
VALUES
(6, 'candidate_contract', '123456', 3, '13800000006', 'contract@candidate.local', '2026-06-01 12:00:00');

INSERT INTO cv_resume (id, user_id, original_file_url, ai_parsed_json, core_skills, update_time)
VALUES
(9001, 6, 'resume/candidate_contract_edge.pdf',
 JSON_OBJECT(
   'name', 'Contract Edge',
   'phone', '13800000006',
   'education', 'Bachelor',
   'recentCompany', 'Edge Labs',
   'coreSkills', JSON_ARRAY('Java', 'Spring Boot', 'MySQL', 'Redis')
 ),
 'Java,Spring Boot,MySQL,Redis', '2026-06-01 12:00:30');

INSERT INTO biz_application
(id, resume_id, job_id, current_stage, create_time, user_id, job_post_id, status, ai_copilot_data, update_time)
VALUES
(9001, 9001, 2, 5, '2026-06-01 12:01:00', 6, 2, 'OFFERED', NULL, '2026-06-01 12:03:00');

INSERT INTO biz_application_log (id, application_id, from_status, to_status, operator_user_id, remark, create_time)
VALUES
(9001, 9001, NULL, 'APPLIED', 6, 'Edge seed apply', '2026-06-01 12:01:00'),
(9002, 9001, 'APPLIED', 'SCREENING', 2, 'Edge seed screening', '2026-06-01 12:01:30'),
(9003, 9001, 'SCREENING', 'INTERVIEW', 2, 'Edge seed interview', '2026-06-01 12:02:00'),
(9004, 9001, 'INTERVIEW', 'OFFERED', 2, 'Edge seed offered', '2026-06-01 12:03:00');

INSERT INTO biz_offer
(id, application_id, candidate_user_id, job_post_id, hr_user_id, status, offer_title, offer_content, salary_monthly, expected_onboard_date, approve_user_id, approve_time, issue_time, candidate_confirm_time, candidate_remark, remark, create_time, update_time)
VALUES
(9001, 9001, 6, 2, 2, 'PENDING_APPROVAL',
 'Edge Contract Offer',
 'Offer waiting admin approval for contract-code negative checks.',
 30000.00, '2026-08-01', NULL, NULL, NULL, NULL, '', 'contract edge seed',
 '2026-06-01 12:04:00', '2026-06-01 12:04:00');

INSERT INTO biz_onboarding_profile
(id, offer_id, candidate_user_id, status, real_name, phone, email, id_card_no, bank_account_name, bank_account_no, bank_name, emergency_contact_name, emergency_contact_phone, education_proof_url, identity_card_front_url, identity_card_back_url, address, submit_time, verify_user_id, verify_time, reject_reason, remark, create_time, update_time)
VALUES
(9001, 9001, 6, 'PENDING_SUBMISSION', '', '', '', '',
 '', '', '', '', '', '', '', '',
 '', NULL, NULL, NULL, '', 'Edge onboarding shell record',
 '2026-06-01 12:04:30', '2026-06-01 12:04:30');

INSERT INTO biz_hc_request
(id, request_no, dept_id, requester_user_id, job_title, level_name, headcount, budget_min, budget_max, urgency, reason, status, manager_approver_user_id, hrbp_approver_user_id, manager_approve_time, hrbp_approve_time, submitted_time, reject_reason, remark, create_time, update_time)
VALUES
(9001, 'HC202606011205009001', 2, 2, 'Contract Validation Engineer', 'P5', 1, 18000.00, 25000.00, 'MEDIUM',
 'Seed draft request for update/submit conflict-path tests.', 'DRAFT', 1, 2, NULL, NULL, NULL, '',
 'edge seed draft', '2026-06-01 12:05:00', '2026-06-01 12:05:00');

INSERT INTO biz_interview_schedule
(id, application_id, candidate_user_id, interviewer_user_id, scheduler_user_id, scheduled_time, duration_minutes, meeting_type, meeting_link, meeting_address, status, candidate_confirm_status, interviewer_confirm_status, candidate_notify_status, interviewer_notify_status, candidate_notify_time, interviewer_notify_time, candidate_confirm_time, interviewer_confirm_time, cancel_reason, remark, create_time, update_time)
VALUES
(9001, 2, 3, 5, 2, '2026-06-04 14:00:00', 60, 'ONLINE', 'https://meeting.local/interview/edge-9001', '', 'CANCELLED',
 'DECLINED', 'PENDING', 'SENT', 'PENDING', '2026-06-01 12:06:00', NULL, '2026-06-01 12:06:30', NULL, 'Edge-case cancellation baseline',
 'Edge schedule for conflict assertions', '2026-06-01 12:06:00', '2026-06-01 12:06:30');

INSERT INTO biz_talent_pool
(id, candidate_user_id, resume_id, owner_user_id, source, pool_status, tags, last_contact_time, blacklist_flag, blacklist_reason, remark, create_time, update_time)
VALUES
(9001, 6, 9001, 2, 'MANUAL', 'RESERVE', 'contract,edge,negative-test', '2026-06-01 12:07:00', 0, '', 'Edge pool baseline',
 '2026-06-01 12:07:00', '2026-06-01 12:07:00');
