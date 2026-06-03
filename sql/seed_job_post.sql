-- Seed data for job_post

INSERT INTO job_post (title, description, required_skills)
VALUES
('Java后端开发工程师', '负责招聘系统后端服务设计开发，优化高并发接口，保障稳定性。', 'Java,Spring Boot,MyBatis-Plus,MySQL,Redis,JWT'),
('AI应用开发工程师', '负责简历解析与人岗匹配相关AI能力接入，优化Prompt与结果评估逻辑。', 'Java,Spring Boot,Prompt Engineering,JSON,HTTP API'),
('招聘产品技术经理', '负责招聘业务流程系统建设，推动人岗匹配、面试评估闭环落地。', '架构设计,招聘系统,数据建模,跨团队协作');
