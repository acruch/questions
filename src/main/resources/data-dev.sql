-- 本地开发种子数据（仅 dev Profile，内存 H2，每次启动重建）
-- 目的：让管理端「问卷列表 / 记录 / 统计」一进来就有内容可调。

INSERT INTO wx_user (openid, nickname, role) VALUES ('dev-admin', '开发管理员', 'ADMIN');
INSERT INTO wx_user (openid, nickname, role) VALUES ('dev-admin2', '第二位管理员', 'ADMIN');
INSERT INTO wx_user (openid, nickname, role) VALUES ('dev-user', '普通用户A', 'USER');
INSERT INTO wx_user (openid, nickname, role) VALUES ('dev-user2', '普通用户B', 'USER');

-- 1) 已发布 + 已有答卷（管理端列表、记录、统计都有数据）
INSERT INTO questionnaire (title, description, status, questions_json, creator_id, answer_count, published_at, created_at, updated_at) VALUES (
  'DPN 家属照护负担调查',
  '对标 DPN 患者端问卷，用于评估家属照护压力与支持需求',
  'PUBLISHED',
  '[{"id":"q1","title":"患者确诊时长","type":"radio","required":true,"options":["1年以内","1-3年","3-5年","5年以上"]},{"id":"q2","title":"目前主要照护者","type":"radio","required":true,"options":["配偶","子女","父母","护工"]},{"id":"q3","title":"照护中遇到的困难（可多选）","type":"checkbox","required":false,"options":["用药管理","饮食控制","足部护理","情绪疏导"]},{"id":"q4","title":"照护负担自评分（1 轻 - 5 重）","type":"score","required":true,"options":[1,2,3,4,5]},{"id":"q5","title":"最希望获得的帮助","type":"text","required":false,"options":[]}]',
  1, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
);

-- 2) 已发布、暂无答卷（用来看空数据状态）
INSERT INTO questionnaire (title, description, status, questions_json, creator_id, answer_count, published_at, created_at, updated_at) VALUES (
  'DPN 患者血糖自我管理问卷',
  '面向患者本人，评估血糖监测与用药依从性',
  'PUBLISHED',
  '[{"id":"q1","title":"每周监测血糖次数","type":"radio","required":true,"options":["0 次","1-2 次","3-5 次","每天"]},{"id":"q2","title":"是否按时用药","type":"radio","required":true,"options":["完全按时","偶尔漏服","经常漏服"]},{"id":"q3","title":"饮食控制执行情况","type":"score","required":true,"options":[1,2,3,4,5]}]',
  1, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
);

-- 3) 草稿（尚未发布，管理端可见、用户端看不到）
INSERT INTO questionnaire (title, description, status, questions_json, creator_id, answer_count, published_at, created_at, updated_at) VALUES (
  'DPN 随访满意度调查（草稿）',
  '出院随访满意度，题目待与医务端确认后发布',
  'DRAFT',
  '[{"id":"q1","title":"随访及时性满意度","type":"score","required":true,"options":[1,2,3,4,5]},{"id":"q2","title":"随访建议","type":"text","required":false,"options":[]}]',
  1, 0, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
);

-- 问卷 1 的两份答卷（user_id=3 / 4）
INSERT INTO answer_record (questionnaire_id, user_id, openid, answers_json, cost_seconds, created_at) VALUES (
  1, 3, 'dev-user',
  '[{"questionId":"q1","type":"radio","value":"1-3年"},{"questionId":"q2","type":"radio","value":"配偶"},{"questionId":"q3","type":"checkbox","value":["用药管理","足部护理"]},{"questionId":"q4","type":"score","value":4},{"questionId":"q5","type":"text","value":"希望有护理上门指导"}]',
  92, CURRENT_TIMESTAMP
);

INSERT INTO answer_record (questionnaire_id, user_id, openid, answers_json, cost_seconds, created_at) VALUES (
  1, 4, 'dev-user2',
  '[{"questionId":"q1","type":"radio","value":"5年以上"},{"questionId":"q2","type":"radio","value":"子女"},{"questionId":"q3","type":"checkbox","value":["饮食控制"]},{"questionId":"q4","type":"score","value":5},{"questionId":"q5","type":"text","value":"希望医保能覆盖足部护理"}]',
  61, CURRENT_TIMESTAMP
);
