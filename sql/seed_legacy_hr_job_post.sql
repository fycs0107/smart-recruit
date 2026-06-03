-- Seed data for legacy hr_job_post to satisfy existing FK biz_application.job_id.

INSERT INTO hr_job_post (id, dept_id, job_title, salary_range, city, jd_text, status)
VALUES
(1, 4, 'Java后端开发工程师', '15k-25k', 'Shanghai', '负责招聘系统后端服务设计开发，优化高并发接口，保障稳定性。', 1),
(2, 4, 'AI应用开发工程师', '18k-30k', 'Shanghai', '负责简历解析与人岗匹配相关AI能力接入，优化Prompt与结果评估逻辑。', 1),
(3, 4, '招聘产品技术经理', '20k-35k', 'Shanghai', '负责招聘业务流程系统建设，推动人岗匹配、面试评估闭环落地。', 1)
ON DUPLICATE KEY UPDATE
dept_id = VALUES(dept_id),
job_title = VALUES(job_title),
salary_range = VALUES(salary_range),
city = VALUES(city),
jd_text = VALUES(jd_text),
status = VALUES(status);
