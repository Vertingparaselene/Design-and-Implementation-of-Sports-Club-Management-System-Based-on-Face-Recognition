-- ============================================
-- 运动俱乐部管理系统 - 示例数据
-- 使用方法: 启动Spring Boot后执行此脚本
-- ============================================
USE sports_club;

-- 清空已有数据（按外键依赖顺序）
SET FOREIGN_KEY_CHECKS = 0;
DELETE FROM sys_operation_log;
DELETE FROM check_in_record;
DELETE FROM activity_registration;
DELETE FROM face_info;
DELETE FROM sports_activity;
DELETE FROM club_member;
DELETE FROM sports_venue;
DELETE FROM sys_user;
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================
-- 1. 系统用户 (密码均为 admin123, bcrypt加密)
-- ============================================
INSERT INTO sys_user (username, password, real_name, phone, email, role, status) VALUES
('admin',       '$2b$10$/zu.i6HrFmAb6.UKcvuTpOW46/O6z14.QMjGrEJCVkVPUZ1hQKuua', '系统管理员', '13800000001', 'admin@sportsclub.com',    'ADMIN', 1),
('zhangsan',    '$2b$10$/zu.i6HrFmAb6.UKcvuTpOW46/O6z14.QMjGrEJCVkVPUZ1hQKuua', '张三',       '13800000002', 'zhangsan@example.com',    'COACH', 1),
('lisi',        '$2b$10$/zu.i6HrFmAb6.UKcvuTpOW46/O6z14.QMjGrEJCVkVPUZ1hQKuua', '李四',       '13800000003', 'lisi@example.com',        'COACH', 1),
('wangwu',      '$2b$10$/zu.i6HrFmAb6.UKcvuTpOW46/O6z14.QMjGrEJCVkVPUZ1hQKuua', '王五',       '13800000004', 'wangwu@example.com',      'COACH', 1),
('zhaoliu',     '$2b$10$/zu.i6HrFmAb6.UKcvuTpOW46/O6z14.QMjGrEJCVkVPUZ1hQKuua', '赵六',       '13800000005', 'zhaoliu@example.com',     'COACH', 1),
('sunqi',       '$2b$10$/zu.i6HrFmAb6.UKcvuTpOW46/O6z14.QMjGrEJCVkVPUZ1hQKuua', '孙七',       '13800000006', 'sunqi@example.com',       'USER',  1),
('zhouba',      '$2b$10$/zu.i6HrFmAb6.UKcvuTpOW46/O6z14.QMjGrEJCVkVPUZ1hQKuua', '周八',       '13800000007', 'zhouba@example.com',      'USER',  1),
('wujiu',       '$2b$10$/zu.i6HrFmAb6.UKcvuTpOW46/O6z14.QMjGrEJCVkVPUZ1hQKuua', '吴九',       '13800000008', 'wujiu@example.com',       'USER',  1),
('zhengshi',    '$2b$10$/zu.i6HrFmAb6.UKcvuTpOW46/O6z14.QMjGrEJCVkVPUZ1hQKuua', '郑十',       '13800000009', 'zhengshi@example.com',    'USER',  1),
('liuyi',       '$2b$10$/zu.i6HrFmAb6.UKcvuTpOW46/O6z14.QMjGrEJCVkVPUZ1hQKuua', '刘毅',       '13900000001', 'liuyi@example.com',       'USER',  1),
('chenjing',    '$2b$10$/zu.i6HrFmAb6.UKcvuTpOW46/O6z14.QMjGrEJCVkVPUZ1hQKuua', '陈静',       '13900000002', 'chenjing@example.com',    'USER',  1),
('huangli',     '$2b$10$/zu.i6HrFmAb6.UKcvuTpOW46/O6z14.QMjGrEJCVkVPUZ1hQKuua', '黄丽',       '13900000003', 'huangli@example.com',     'USER',  1),
('linfeng',     '$2b$10$/zu.i6HrFmAb6.UKcvuTpOW46/O6z14.QMjGrEJCVkVPUZ1hQKuua', '林枫',       '13900000004', 'linfeng@example.com',     'USER',  1),
('heyu',        '$2b$10$/zu.i6HrFmAb6.UKcvuTpOW46/O6z14.QMjGrEJCVkVPUZ1hQKuua', '何雨',       '13900000005', 'heyu@example.com',        'USER',  1),
('maxin',       '$2b$10$/zu.i6HrFmAb6.UKcvuTpOW46/O6z14.QMjGrEJCVkVPUZ1hQKuua', '马欣',       '13900000006', 'maxin@example.com',       'USER',  1),
('luoqiang',    '$2b$10$/zu.i6HrFmAb6.UKcvuTpOW46/O6z14.QMjGrEJCVkVPUZ1hQKuua', '罗强',       '13900000007', 'luoqiang@example.com',    'USER',  1),
('xulei',       '$2b$10$/zu.i6HrFmAb6.UKcvuTpOW46/O6z14.QMjGrEJCVkVPUZ1hQKuua', '许磊',       '13900000008', 'xulei@example.com',       'USER',  1),
('gaoyuan',     '$2b$10$/zu.i6HrFmAb6.UKcvuTpOW46/O6z14.QMjGrEJCVkVPUZ1hQKuua', '高远',       '13900000009', 'gaoyuan@example.com',     'USER',  1),
('tangjie',     '$2b$10$/zu.i6HrFmAb6.UKcvuTpOW46/O6z14.QMjGrEJCVkVPUZ1hQKuua', '唐洁',       '13900000010', 'tangjie@example.com',     'USER',  1),
('hanbing',     '$2b$10$/zu.i6HrFmAb6.UKcvuTpOW46/O6z14.QMjGrEJCVkVPUZ1hQKuua', '韩冰',       '13900000011', 'hanbing@example.com',     'USER',  1);

-- ============================================
-- 2. 俱乐部会员
-- ============================================
INSERT INTO club_member (user_id, member_no, gender, birthday, membership_type, start_date, end_date, face_registered, emergency_contact, emergency_phone, remark) VALUES
(6,  'M20240101001', '男', '1995-03-15', 'YEARLY',   '2025-01-01', '2026-01-01', 1, '孙父', '13800000101', '篮球爱好者，每周训练3次'),
(7,  'M20240102002', '男', '1992-07-22', 'YEARLY',   '2025-02-01', '2026-02-01', 1, '周母', '13800000102', '游泳健将，参加过市级比赛'),
(8,  'M20240103003', '女', '1998-11-08', 'MONTHLY',  '2025-03-01', '2025-04-01', 0, '吴父', '13800000103', '瑜伽初学者'),
(9,  'M20240104004', '男', '1990-01-30', 'LIFETIME', '2025-01-15', '2099-12-31', 1, '郑妻', '13800000104', '俱乐部创始会员，终身VIP'),
(10, 'M20240105005', '男', '1997-05-18', 'QUARTERLY','2025-04-01', '2025-07-01', 0, '刘母', '13800000105', '羽毛球中级'),
(11, 'M20240106006', '女', '1994-09-25', 'YEARLY',   '2025-01-01', '2026-01-01', 1, '陈父', '13800000106', '网球爱好者'),
(12, 'M20240107007', '女', '1996-12-12', 'MONTHLY',  '2025-05-01', '2025-06-01', 0, '黄母', '13800000107', '健身房新会员'),
(13, 'M20240108008', '男', '1993-04-05', 'YEARLY',   '2025-03-01', '2026-03-01', 1, '林妻', '13800000108', '足球爱好者，组织业余联赛'),
(14, 'M20240109009', '女', '1999-08-20', 'QUARTERLY','2025-04-15', '2025-07-15', 0, '何父', '13800000109', '舞蹈/瑜伽双修'),
(15, 'M20240110010', '女', '1991-02-14', 'YEARLY',   '2025-02-01', '2026-02-01', 1, '马母', '13800000110', '游泳+健身综合训练'),
(16, 'M20240111011', '男', '1988-06-30', 'LIFETIME', '2025-01-01', '2099-12-31', 1, '罗妻', '13800000111', '篮球教练级会员'),
(17, 'M20240112012', '男', '2000-10-01', 'MONTHLY',  '2025-05-01', '2025-06-01', 0, '许父', '13800000112', '大学生优惠'),
(18, 'M20240113013', '男', '1989-12-25', 'YEARLY',   '2025-03-15', '2026-03-15', 0, '高母', '13800000113', '跑步爱好者，备战马拉松'),
(19, 'M20240114014', '女', '1996-07-07', 'YEARLY',   '2025-01-01', '2026-01-01', 1, '唐父', '13800000114', '羽毛球进阶训练中'),
(20, 'M20240115015', '女', '1987-11-11', 'QUARTERLY','2025-04-01', '2025-07-01', 0, '韩母', '13800000115', '瑜伽教练级，可兼职授课');

-- ============================================
-- 3. 运动场馆
-- ============================================
INSERT INTO sports_venue (name, sport_type, capacity, location, open_time, close_time, status, description) VALUES
('A区-室内篮球馆',   'BASKETBALL', 60,  'A栋1层', '06:00:00', '22:00:00', 1, '标准全场，配电子记分牌，实木地板'),
('B区-恒温游泳馆',   'SWIMMING',   40,  'B栋1层', '06:30:00', '21:30:00', 1, '50米标准泳道，恒温28°C，配更衣室和淋浴'),
('C区-网球场',       'TENNIS',     20,  '室外C区', '07:00:00', '21:00:00', 1, '2片标准硬地球场，配灯光'),
('D区-羽毛球场',     'BADMINTON',  32,  'A栋2层', '06:00:00', '22:00:00', 1, '6片标准场地，PVC塑胶地面'),
('E区-综合健身房',   'GYM',        80,  'A栋B1层','06:00:00', '23:00:00', 1, '器械区+自由力量区+有氧区，配淋浴'),
('F区-瑜伽/舞蹈室',  'YOGA',       25,  'B栋2层', '07:00:00', '21:00:00', 1, '木地板，配瑜伽垫/瑜伽砖/音响'),
('G区-户外足球场',   'FOOTBALL',   30,  '室外G区', '06:00:00', '20:00:00', 1, '7人制人工草坪，配灯光和更衣室'),
('H区-田径跑道',     'OTHER',     100,  '室外环绕', '00:00:00', '23:59:59', 1, '400米标准塑胶跑道，环绕俱乐部主建筑');

-- ============================================
-- 4. 运动活动/课程
-- ============================================
INSERT INTO sports_activity (name, venue_id, coach_id, sport_type, max_participants, current_participants, start_time, end_time, registration_deadline, status, description) VALUES
-- 篮球活动
('篮球基础训练课',        1, 2, 'BASKETBALL',  20, 15, '2025-05-18 09:00:00', '2025-05-18 11:00:00', '2025-05-17 18:00:00', 'UPCOMING', '适合初学者，教授运球、投篮基本动作'),
('周六篮球对抗赛',        1, 2, 'BASKETBALL',  30, 28, '2025-05-20 14:00:00', '2025-05-20 17:00:00', '2025-05-20 12:00:00', 'UPCOMING', '分组对抗赛，5v5全场，裁判执法'),
-- 游泳活动
('游泳初级班',            2, 3, 'SWIMMING',    15, 12, '2025-05-18 10:00:00', '2025-05-18 11:30:00', '2025-05-17 20:00:00', 'UPCOMING', '蛙泳入门教学，教练一对一指导'),
('自由泳进阶训练',        2, 3, 'SWIMMING',    10,  8, '2025-05-19 14:00:00', '2025-05-19 15:30:00', '2025-05-19 12:00:00', 'UPCOMING', '针对有蛙泳基础的学员，学习自由泳'),
-- 网球活动
('网球体验课',            3, 4, 'TENNIS',      12, 10, '2025-05-18 15:00:00', '2025-05-18 17:00:00', '2025-05-17 18:00:00', 'UPCOMING', '零基础体验，提供球拍租赁'),
-- 羽毛球活动
('周二羽毛球友谊赛',      4, 4, 'BADMINTON',   24, 20, '2025-05-19 19:00:00', '2025-05-19 21:00:00', '2025-05-19 17:00:00', 'UPCOMING', '双打轮换制，不限水平'),
('周末羽毛球训练营',      4, 4, 'BADMINTON',   16, 13, '2025-05-21 09:00:00', '2025-05-21 12:00:00', '2025-05-20 18:00:00', 'UPCOMING', '握拍/步伐/杀球技术精讲'),
-- 健身活动
('HIIT燃脂训练',          5, 5, 'GYM',         25, 22, '2025-05-18 07:00:00', '2025-05-18 08:00:00', '2025-05-17 22:00:00', 'UPCOMING', '高强度间歇训练，教练带课'),
('力量训练入门',          5, 5, 'GYM',         20, 18, '2025-05-19 18:00:00', '2025-05-19 19:30:00', '2025-05-19 16:00:00', 'UPCOMING', '三大项教学：深蹲/卧推/硬拉'),
-- 瑜伽活动
('哈他瑜伽早课',          6, 5, 'YOGA',        20, 16, '2025-05-18 06:30:00', '2025-05-18 07:30:00', '2025-05-17 22:00:00', 'UPCOMING', '传统哈他瑜伽，适合所有水平'),
('阴瑜伽放松课',          6, 5, 'YOGA',        20, 19, '2025-05-19 19:00:00', '2025-05-19 20:00:00', '2025-05-19 17:00:00', 'UPCOMING', '深度拉伸，缓解肌肉疲劳'),
-- 足球活动
('足球战术训练',          7, 2, 'FOOTBALL',    22, 17, '2025-05-18 16:00:00', '2025-05-18 18:00:00', '2025-05-18 14:00:00', 'UPCOMING', '阵型演练+定位球战术'),
('周末足球联赛',          7, 2, 'FOOTBALL',    26, 26, '2025-05-21 14:00:00', '2025-05-21 17:00:00', '2025-05-20 18:00:00', 'UPCOMING', '7v7俱乐部内部联赛第3轮'),

-- 已结束的活动（用于历史数据展示）
('上周篮球技巧赛',        1, 2, 'BASKETBALL',  20, 18, '2025-05-10 14:00:00', '2025-05-10 17:00:00', '2025-05-10 12:00:00', 'FINISHED', '三分球大赛+技巧挑战赛'),
('五一瑜伽集训',          6, 5, 'YOGA',        15, 15, '2025-05-01 08:00:00', '2025-05-01 17:00:00', '2025-04-30 20:00:00', 'FINISHED', '全天瑜伽集训：哈他+流+冥想'),
('游泳友谊赛',            2, 3, 'SWIMMING',    20, 16, '2025-05-11 09:00:00', '2025-05-11 12:00:00', '2025-05-10 18:00:00', 'FINISHED', '100米自由泳/蛙泳友谊赛'),

-- 已取消的活动
('户外晨跑团',            8, 5, 'OTHER',       50, 35, '2025-05-15 06:00:00', '2025-05-15 07:30:00', '2025-05-14 20:00:00', 'CANCELLED', '因暴雨预警取消');

-- ============================================
-- 5. 活动报名记录
-- ============================================
INSERT INTO activity_registration (activity_id, member_id, status) VALUES
(1, 1, 'REGISTERED'), (1, 4, 'REGISTERED'), (1, 8, 'REGISTERED'),
(2, 1, 'REGISTERED'), (2, 8, 'REGISTERED'), (2, 11, 'REGISTERED'), (2, 13, 'REGISTERED'),
(3, 3, 'REGISTERED'), (3, 10, 'REGISTERED'),
(4, 2, 'REGISTERED'), (4, 15, 'REGISTERED'),
(5, 5, 'REGISTERED'), (5, 14, 'REGISTERED'),
(6, 5, 'REGISTERED'), (6, 11, 'REGISTERED'), (6, 14, 'REGISTERED'),
(9, 3, 'REGISTERED'), (9, 7, 'REGISTERED'), (9, 12, 'REGISTERED'),
(10, 6, 'REGISTERED'), (10, 9, 'REGISTERED'), (10, 15, 'REGISTERED'),
(11, 2, 'REGISTERED'), (11, 4, 'REGISTERED'),
(12, 1, 'REGISTERED'), (12, 2, 'REGISTERED'), (12, 4, 'REGISTERED'), (12, 8, 'REGISTERED'),
(14, 1, 'ATTENDED'), (14, 4, 'ATTENDED'), (14, 8, 'ATTENDED'), (14, 11, 'ATTENDED'),
(15, 6, 'ATTENDED'), (15, 9, 'ATTENDED'), (15, 14, 'ATTENDED'), (15, 15, 'ATTENDED'),
(16, 2, 'ATTENDED'), (16, 3, 'ATTENDED'), (16, 10, 'ATTENDED');

-- ============================================
-- 6. 签到记录
-- ============================================
INSERT INTO check_in_record (member_id, activity_id, venue_id, check_in_time, check_type, face_score) VALUES
-- 今天的签到记录
(1, NULL, 5, '2025-05-16 07:15:00', 'FACE', 0.9823),
(4, NULL, 5, '2025-05-16 07:22:00', 'FACE', 0.9756),
(8, NULL, 1, '2025-05-16 09:05:00', 'FACE', 0.9912),
(2, NULL, 2, '2025-05-16 10:00:00', 'FACE', 0.9645),
(6, NULL, 6, '2025-05-16 06:35:00', 'FACE', 0.9887),
(9, NULL, 5, '2025-05-16 12:10:00', 'MANUAL', NULL),
(11, NULL, 3, '2025-05-16 15:30:00', 'FACE', 0.9701),
(13, NULL, 1, '2025-05-16 16:45:00', 'FACE', 0.9834),
(15, NULL, 2, '2025-05-16 17:00:00', 'FACE', 0.9678),
(3, NULL, 5, '2025-05-16 18:30:00', 'MANUAL', NULL),

-- 昨天的签到记录
(1, NULL, 5, '2025-05-15 07:10:00', 'FACE', 0.9850),
(4, NULL, 1, '2025-05-15 09:00:00', 'FACE', 0.9723),
(2, NULL, 2, '2025-05-15 10:30:00', 'FACE', 0.9689),
(8, NULL, 1, '2025-05-15 14:00:00', 'FACE', 0.9901),
(6, NULL, 6, '2025-05-15 06:40:00', 'FACE', 0.9812),
(14, NULL, 6, '2025-05-15 19:15:00', 'FACE', 0.9745),
(11, NULL, 3, '2025-05-15 15:00:00', 'FACE', 0.9766),
(7, NULL, 5, '2025-05-15 08:00:00', 'MANUAL', NULL),
(12, NULL, 5, '2025-05-15 11:30:00', 'MANUAL', NULL),

-- 活动签到记录
(1, 14, 1, '2025-05-10 13:55:00', 'FACE', 0.9890),
(4, 14, 1, '2025-05-10 13:58:00', 'FACE', 0.9760),
(8, 14, 1, '2025-05-10 14:02:00', 'FACE', 0.9915),
(11, 14, 1, '2025-05-10 14:05:00', 'FACE', 0.9820),
(6, 15, 6, '2025-05-01 07:55:00', 'FACE', 0.9780),
(9, 15, 6, '2025-05-01 07:58:00', 'FACE', 0.9850),
(14, 15, 6, '2025-05-01 08:00:00', 'FACE', 0.9730),
(15, 15, 6, '2025-05-01 08:05:00', 'FACE', 0.9800),
(2, 16, 2, '2025-05-11 08:55:00', 'FACE', 0.9710),
(3, 16, 2, '2025-05-11 09:00:00', 'FACE', 0.9640),
(10, 16, 2, '2025-05-11 09:02:00', 'FACE', 0.9770);

-- ============================================
-- 7. 人脸信息（模拟数据）
-- ============================================
INSERT INTO face_info (member_id, face_id, face_encoding, image_url, quality_score, status) VALUES
(1,  'face_1_a1b2c3d4',  '{"encoding": "simulated_face_encoding_data_1"}',  '/uploads/faces/member_1.jpg',  0.95, 1),
(2,  'face_2_e5f6g7h8',  '{"encoding": "simulated_face_encoding_data_2"}',  '/uploads/faces/member_2.jpg',  0.91, 1),
(4,  'face_4_i9j0k1l2',  '{"encoding": "simulated_face_encoding_data_4"}',  '/uploads/faces/member_4.jpg',  0.97, 1),
(6,  'face_6_m3n4o5p6',  '{"encoding": "simulated_face_encoding_data_6"}',  '/uploads/faces/member_6.jpg',  0.93, 1),
(8,  'face_8_q7r8s9t0',  '{"encoding": "simulated_face_encoding_data_8"}',  '/uploads/faces/member_8.jpg',  0.96, 1),
(10, 'face_10_u1v2w3x4', '{"encoding": "simulated_face_encoding_data_10"}', '/uploads/faces/member_10.jpg', 0.92, 1),
(11, 'face_11_y5z6a7b8', '{"encoding": "simulated_face_encoding_data_11"}', '/uploads/faces/member_11.jpg', 0.94, 1),
(14, 'face_14_c9d0e1f2', '{"encoding": "simulated_face_encoding_data_14"}', '/uploads/faces/member_14.jpg', 0.90, 1);

-- ============================================
-- 8. 操作日志
-- ============================================
INSERT INTO sys_operation_log (user_id, username, module, operation, description, ip_address) VALUES
(1, 'admin', '会员管理', '新增会员', '添加会员孙七', '192.168.1.100'),
(1, 'admin', '会员管理', '新增会员', '添加会员周八', '192.168.1.100'),
(1, 'admin', '会员管理', '新增会员', '添加会员吴九', '192.168.1.100'),
(1, 'admin', '会员管理', '新增会员', '添加会员郑十', '192.168.1.100'),
(1, 'admin', '场馆管理', '新增场馆', '添加B区-恒温游泳馆', '192.168.1.100'),
(1, 'admin', '活动管理', '新增活动', '发布篮球基础训练课', '192.168.1.100'),
(2, 'zhangsan', '人脸注册', '人脸注册', '为会员孙七注册人脸信息', '192.168.1.101'),
(2, 'zhangsan', '人脸注册', '人脸注册', '为会员周八注册人脸信息', '192.168.1.101'),
(3, 'lisi', '签到管理', '查看签到', '查看今日签到记录', '192.168.1.102');
