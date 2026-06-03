-- Smart Recruit schema upgrade (v5)
-- Focus: data consistency constraints

-- One candidate can apply to one job only once.
-- If existing duplicate data exists, clean it before adding this index.
ALTER TABLE biz_application
    ADD UNIQUE KEY uk_app_user_job (user_id, job_post_id);

