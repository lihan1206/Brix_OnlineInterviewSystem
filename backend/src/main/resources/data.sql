-- Users (Password: 123456)
INSERT INTO app_users (username, password, email, role, phone, avatar) VALUES 
('interviewer_wang', '$2a$10$vEJWVg6GDN2g70x9y.g06uW66xak.kzhgd0OTSQKlZDfDEHhaEjKS', 'wang@test.com', 'INTERVIEWER', '13800000001', 'https://api.dicebear.com/7.x/avataaars/svg?seed=wang'),
('interviewer_li', '$2a$10$vEJWVg6GDN2g70x9y.g06uW66xak.kzhgd0OTSQKlZDfDEHhaEjKS', 'li@test.com', 'INTERVIEWER', '13800000002', 'https://api.dicebear.com/7.x/avataaars/svg?seed=li'),
('candidate_zhang', '$2a$10$vEJWVg6GDN2g70x9y.g06uW66xak.kzhgd0OTSQKlZDfDEHhaEjKS', 'zhang@test.com', 'CANDIDATE', '13900000001', 'https://api.dicebear.com/7.x/avataaars/svg?seed=zhang'),
('candidate_li', '$2a$10$vEJWVg6GDN2g70x9y.g06uW66xak.kzhgd0OTSQKlZDfDEHhaEjKS', 'lisi@test.com', 'CANDIDATE', '13900000002', 'https://api.dicebear.com/7.x/avataaars/svg?seed=lisi'),
('candidate_wang', '$2a$10$vEJWVg6GDN2g70x9y.g06uW66xak.kzhgd0OTSQKlZDfDEHhaEjKS', 'wangwu@test.com', 'CANDIDATE', '13900000003', 'https://api.dicebear.com/7.x/avataaars/svg?seed=wangwu'),
('candidate_zhao', '$2a$10$vEJWVg6GDN2g70x9y.g06uW66xak.kzhgd0OTSQKlZDfDEHhaEjKS', 'zhao@test.com', 'CANDIDATE', '13900000004', 'https://api.dicebear.com/7.x/avataaars/svg?seed=zhao');

-- Questions
INSERT INTO questions (content, type, options, answer, category, difficulty) VALUES
('Java中ArrayList和LinkedList的主要区别是什么？', 'QA', NULL, 'ArrayList基于数组，适合随机访问；LinkedList基于链表，适合频繁插入删除。', 'Java', 'EASY'),
('Vue 3的生命周期钩子有哪些？', 'QA', NULL, 'setup, onBeforeMount, onMounted, onBeforeUpdate, onUpdated, onBeforeUnmount, onUnmounted', 'Frontend', 'MEDIUM'),
('Spring Boot的核心注解是哪个？', 'CHOICE', '["@SpringBootConfiguration", "@EnableAutoConfiguration", "@ComponentScan", "@SpringBootApplication"]', '@SpringBootApplication', 'Backend', 'EASY'),
('实现一个快速排序算法', 'CODING', NULL, 'public void quickSort(int[] arr)...', 'Algorithm', 'HARD'),
('解释一下什么是死锁以及如何避免？', 'QA', NULL, '死锁是指两个或多个进程在执行过程中，因争夺资源而造成的一种互相等待的现象。避免方法包括：破坏互斥条件、破坏请求与保持条件、破坏不剥夺条件、破坏循环等待条件。', 'OS', 'MEDIUM'),
('React的Virtual DOM是如何工作的？', 'QA', NULL, '通过比较新旧虚拟DOM树的差异（Diff算法），最小化真实DOM的操作。', 'Frontend', 'MEDIUM'),
('数据库索引的优缺点是什么？', 'QA', NULL, '优点：加快查询速度；缺点：增加存储空间，降低增删改速度。', 'Database', 'EASY');

-- System Configs
INSERT INTO system_configs (config_key, config_value, description) VALUES
('interview.default.duration', '60', '默认面试时长（分钟）'),
('interview.pass.score', '60', '面试及格分数线');

-- Interviews
-- 1. Scheduled (Zhang by Wang)
INSERT INTO interviews (title, description, start_time, end_time, invite_code, type, status, interviewer_id, candidate_id, score, feedback, video_recording_url, chat_log) 
SELECT 'Java高级开发面试 - 张三', '重点考察多线程和JVM', TIMESTAMPADD(DAY, 1, NOW()), TIMESTAMPADD(HOUR, 25, NOW()), 'INVITE001', 'VIDEO', 'SCHEDULED', 
(SELECT id FROM app_users WHERE username = 'interviewer_wang'), 
(SELECT id FROM app_users WHERE username = 'candidate_zhang'), 
NULL, NULL, NULL, NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM interviews WHERE invite_code = 'INVITE001');

-- 2. Ongoing (Li by Li)
INSERT INTO interviews (title, description, start_time, end_time, invite_code, type, status, interviewer_id, candidate_id, score, feedback, video_recording_url, chat_log) 
SELECT '前端架构师面试 - 李四', '考察Vue3源码和工程化', NOW(), TIMESTAMPADD(HOUR, 1, NOW()), 'INVITE002', 'QA', 'ONGOING', 
(SELECT id FROM app_users WHERE username = 'interviewer_li'), 
(SELECT id FROM app_users WHERE username = 'candidate_li'), 
NULL, NULL, NULL, NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM interviews WHERE invite_code = 'INVITE002');

-- 3. Completed (Wang by Wang)
INSERT INTO interviews (title, description, start_time, end_time, invite_code, type, status, interviewer_id, candidate_id, score, feedback, video_recording_url, chat_log) 
SELECT '全栈工程师面试 - 王五', '综合能力评估', TIMESTAMPADD(DAY, -1, NOW()), TIMESTAMPADD(HOUR, -23, NOW()), 'INVITE003', 'CODING', 'COMPLETED', 
(SELECT id FROM app_users WHERE username = 'interviewer_wang'), 
(SELECT id FROM app_users WHERE username = 'candidate_wang'), 
85, '候选人基础扎实，编码能力强，沟通流畅。', 'http://example.com/video/rec003.mp4', '[{"sender":"interviewer","content":"你好"},{"sender":"candidate","content":"面试官好"}]'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM interviews WHERE invite_code = 'INVITE003');

-- 4. Completed (Zhao by Li) - Failed
INSERT INTO interviews (title, description, start_time, end_time, invite_code, type, status, interviewer_id, candidate_id, score, feedback, video_recording_url, chat_log) 
SELECT 'Java初级面试 - 赵六', '基础语法', TIMESTAMPADD(DAY, -2, NOW()), TIMESTAMPADD(HOUR, -47, NOW()), 'INVITE004', 'VIDEO', 'COMPLETED', 
(SELECT id FROM app_users WHERE username = 'interviewer_li'), 
(SELECT id FROM app_users WHERE username = 'candidate_zhao'), 
55, '基础薄弱，对集合框架不熟悉。', NULL, NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM interviews WHERE invite_code = 'INVITE004');

-- Interview Questions Association
INSERT INTO interview_questions (interview_id, question_id)
SELECT (SELECT id FROM interviews WHERE invite_code = 'INVITE001'), (SELECT id FROM questions WHERE content LIKE 'Java%') FROM DUAL;

INSERT INTO interview_questions (interview_id, question_id)
SELECT (SELECT id FROM interviews WHERE invite_code = 'INVITE002'), (SELECT id FROM questions WHERE content LIKE 'Vue%') FROM DUAL;