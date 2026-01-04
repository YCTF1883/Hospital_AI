-- 智能医院管理系统数据库初始化脚本

-- 使用数据库
USE hospital_ai_db;

-- 清空现有数据
DELETE FROM sys_user WHERE id > 1;  -- 保留admin用户
DELETE FROM sys_department WHERE id > 2;  -- 清除重复数据
DELETE FROM sys_doctor;
DELETE FROM biz_appointment;
DELETE FROM biz_medical_record;
DELETE FROM sys_notice;
DELETE FROM biz_message WHERE id > 0;  -- 清空消息表

-- 插入正确的科室数据
INSERT INTO `sys_department` (`id`, `dept_name`, `description`, `location`) VALUES
(1, '内科', '负责内脏器官疾病诊治', '门诊楼2楼'),
(2, '外科', '负责手术及创伤治疗', '门诊楼3楼'),
(3, '儿科', '负责儿童疾病诊治', '门诊楼1楼'),
(4, '妇产科', '负责妇科及产科疾病诊治', '住院楼2楼'),
(5, '眼科', '负责眼部疾病诊治', '门诊楼4楼'),
(6, '口腔科', '负责口腔疾病诊治', '门诊楼5楼');

-- 插入医生数据
INSERT INTO `sys_doctor` (`id`, `dept_id`, `name`, `title`, `specialty`, `fee`) VALUES
(1, 1, '张医生', '主任医师', '擅长心血管疾病诊治', 50.00),
(2, 2, '李医生', '副主任医师', '擅长骨折微创手术', 40.00),
(3, 3, '王医生', '主治医师', '擅长儿童呼吸道疾病', 35.00),
(4, 4, '赵医生', '主任医师', '擅长妇科炎症治疗', 60.00),
(5, 5, '陈医生', '副主任医师', '擅长近视手术', 80.00);

-- 插入患者用户
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `role`, `phone`, `gender`) VALUES
('patient1', '123456', '张三', 'PATIENT', '13800138001', 1),
('patient2', '123456', '李四', 'PATIENT', '13800138002', 0),
('doctor1', '123456', '张医生', 'DOCTOR', '13800138003', 1),
('doctor2', '123456', '李医生', 'DOCTOR', '13800138004', 1);

-- 插入公告数据
INSERT INTO `sys_notice` (`title`, `content`, `author_id`, `is_top`, `create_time`) VALUES
('春节放假通知', '根据国家法定节假日安排，医院春节放假时间为2026年2月10日至2月17日，2月18日正常上班。放假期间急诊24小时开放。', 1, 1, NOW()),
('新设备投入使用', '医院新引进的核磁共振设备已安装调试完毕，即日起正式投入使用，有需要的患者可提前预约。', 1, 0, DATE_SUB(NOW(), INTERVAL 1 DAY)),
('健康讲座通知', '本周六上午9点在医院一楼会议室举办糖尿病防治健康讲座，欢迎广大患者及家属参加。', 1, 0, DATE_SUB(NOW(), INTERVAL 2 DAY));

-- 插入预约记录示例
INSERT INTO `biz_appointment` (`patient_id`, `doctor_id`, `appt_time`, `symptoms`, `status`) VALUES
(2, 1, '2026-01-10 09:00:00', '胸闷气短', 0),
(3, 2, '2026-01-10 10:00:00', '腿部骨折', 0);

-- 插入病历记录示例
INSERT INTO `biz_medical_record` (`patient_id`, `doctor_name`, `diagnosis`, `suggestion`, `create_time`) VALUES
(2, '张医生', '轻微感冒', '多喝热水，注意休息，早晚记得加衣服。', DATE_SUB(NOW(), INTERVAL 3 DAY)),
(2, '李医生', '急性胃炎', '饮食清淡，忌辛辣生冷食物，按时服用奥美拉唑。', DATE_SUB(NOW(), INTERVAL 1 DAY));

-- 创建患者与医生消息表
CREATE TABLE IF NOT EXISTS `biz_message` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `sender_id` bigint NOT NULL COMMENT '发送者ID（用户ID）',
  `sender_type` varchar(10) NOT NULL COMMENT '发送者类型：PATIENT, DOCTOR',
  `receiver_id` bigint NOT NULL COMMENT '接收者ID（用户ID）',
  `receiver_type` varchar(10) NOT NULL COMMENT '接收者类型：PATIENT, DOCTOR',
  `content` text NOT NULL COMMENT '消息内容',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `is_read` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否已读',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='患者与医生消息表';

-- 插入测试消息数据
INSERT INTO `biz_message` (`sender_id`, `sender_type`, `receiver_id`, `receiver_type`, `content`, `create_time`, `is_read`) VALUES
(2, 'PATIENT', 3, 'DOCTOR', '医生您好，我最近总是感到头晕，这是什么情况？', NOW(), 0),
(3, 'DOCTOR', 2, 'PATIENT', '您好，头晕可能有很多原因，比如贫血、低血压等。您还有其他症状吗？', DATE_ADD(NOW(), INTERVAL 5 MINUTE), 1),
(2, 'PATIENT', 3, 'DOCTOR', '我还感到有些乏力，有时候会心慌。', DATE_ADD(NOW(), INTERVAL 10 MINUTE), 0);

-- 显示关键表的数据确认
SELECT '用户表数据' as '表信息';
SELECT id, username, real_name, role FROM sys_user ORDER BY id;

SELECT '科室表数据' as '表信息';
SELECT id, dept_name, description FROM sys_department ORDER BY id;

SELECT '医生表数据' as '表信息';
SELECT id, name, title, dept_id FROM sys_doctor ORDER BY id;

SELECT '公告表数据' as '表信息';
SELECT id, title, create_time FROM sys_notice ORDER BY create_time DESC;

SELECT '消息表数据' as '表信息';
SELECT id, sender_id, sender_type, receiver_id, receiver_type, content, create_time FROM biz_message ORDER BY create_time DESC;