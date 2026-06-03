-- Seed data for hr_department

INSERT INTO hr_department (id, parent_id, dept_name, leader_id, name, manager_user_id, sort_no)
VALUES
(1, 0, 'Head Office', NULL, 'Head Office', NULL, 1),
(2, 1, 'HR Center', NULL, 'HR Center', NULL, 1),
(3, 1, 'Technology Center', NULL, 'Technology Center', NULL, 2),
(4, 2, 'Recruitment Team', NULL, 'Recruitment Team', NULL, 1),
(5, 3, 'Backend Team', NULL, 'Backend Team', NULL, 1)
ON DUPLICATE KEY UPDATE
parent_id = VALUES(parent_id),
dept_name = VALUES(dept_name),
leader_id = VALUES(leader_id),
name = VALUES(name),
manager_user_id = VALUES(manager_user_id),
sort_no = VALUES(sort_no);
