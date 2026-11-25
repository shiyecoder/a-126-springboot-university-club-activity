-- ============================================================
-- 广科大社团活动管理系统 - 数据库初始化脚本
-- 数据库名: club_management
-- ============================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS club_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE club_management;

-- ============================================================
-- 1. 角色表
-- ============================================================
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    description VARCHAR(200) COMMENT '角色描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ============================================================
-- 2. 用户表
-- ============================================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码(SHA-256加密)',
    name VARCHAR(50) COMMENT '姓名',
    student_no VARCHAR(20) COMMENT '学号',
    gender TINYINT DEFAULT 1 COMMENT '性别(0女 1男)',
    grade VARCHAR(20) COMMENT '年级',
    major VARCHAR(50) COMMENT '专业',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(200) COMMENT '头像路径',
    status TINYINT DEFAULT 1 COMMENT '状态(0禁用 1启用)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除(0否 1是)'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================================
-- 3. 用户角色关联表
-- ============================================================
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ============================================================
-- 4. 菜单表
-- ============================================================
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '菜单ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID(0表示顶级)',
    menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    path VARCHAR(200) COMMENT '路由路径',
    component VARCHAR(200) COMMENT '组件路径',
    icon VARCHAR(50) COMMENT '菜单图标',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    menu_type TINYINT DEFAULT 1 COMMENT '菜单类型(0目录 1菜单)',
    hidden TINYINT DEFAULT 0 COMMENT '是否隐藏(0显示 1隐藏)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- ============================================================
-- 5. 角色菜单关联表
-- ============================================================
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    UNIQUE KEY uk_role_menu (role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- ============================================================
-- 6. 操作日志表
-- ============================================================
DROP TABLE IF EXISTS sys_log;
CREATE TABLE sys_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    username VARCHAR(50) COMMENT '操作人用户名',
    operator_name VARCHAR(50) COMMENT '操作人姓名',
    operation_type VARCHAR(20) COMMENT '操作类型',
    content VARCHAR(500) COMMENT '操作内容',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ============================================================
-- 7. 社团表
-- ============================================================
DROP TABLE IF EXISTS club;
CREATE TABLE club (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '社团ID',
    club_name VARCHAR(100) NOT NULL COMMENT '社团名称',
    club_type VARCHAR(20) NOT NULL COMMENT '社团类型(学术类/文体类/公益类/科技类/其他)',
    leader_id BIGINT COMMENT '负责人ID',
    advisor VARCHAR(50) COMMENT '指导老师',
    description TEXT COMMENT '社团简介',
    logo VARCHAR(200) COMMENT '社团Logo',
    member_count INT DEFAULT 0 COMMENT '成员数量',
    found_date DATE COMMENT '成立时间',
    status TINYINT DEFAULT 1 COMMENT '状态(0停用 1正常)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除(0否 1是)'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社团表';

-- ============================================================
-- 8. 社团成员表
-- ============================================================
DROP TABLE IF EXISTS club_member;
CREATE TABLE club_member (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    club_id BIGINT NOT NULL COMMENT '社团ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    member_role VARCHAR(20) DEFAULT '普通成员' COMMENT '成员角色(社长/副社长/部长/普通成员)',
    join_time DATETIME COMMENT '加入时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_club_user (club_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社团成员表';

-- ============================================================
-- 9. 活动类型表
-- ============================================================
DROP TABLE IF EXISTS activity_type;
CREATE TABLE activity_type (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '类型ID',
    type_name VARCHAR(50) NOT NULL COMMENT '类型名称',
    description VARCHAR(200) COMMENT '类型描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动类型表';

-- ============================================================
-- 10. 活动表
-- ============================================================
DROP TABLE IF EXISTS activity;
CREATE TABLE activity (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '活动ID',
    activity_name VARCHAR(200) NOT NULL COMMENT '活动名称',
    theme VARCHAR(200) COMMENT '活动主题',
    type_id BIGINT COMMENT '活动类型ID',
    club_id BIGINT NOT NULL COMMENT '所属社团ID',
    applicant_id BIGINT COMMENT '申请人ID',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    location VARCHAR(200) COMMENT '活动地点',
    max_participants INT DEFAULT 0 COMMENT '参与人数上限',
    description TEXT COMMENT '活动描述',
    cover_image VARCHAR(200) COMMENT '活动封面图',
    attachment VARCHAR(200) COMMENT '附件材料路径',
    status TINYINT DEFAULT 0 COMMENT '状态(0草稿 1待审批 2已通过 3已驳回 4进行中 5已完成 6已取消)',
    approval_comment VARCHAR(500) COMMENT '审批意见',
    approver_id BIGINT COMMENT '审批人ID',
    approval_time DATETIME COMMENT '审批时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除(0否 1是)'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动表';

-- ============================================================
-- 11. 活动报名表
-- ============================================================
DROP TABLE IF EXISTS activity_registration;
CREATE TABLE activity_registration (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '报名ID',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    status TINYINT DEFAULT 0 COMMENT '状态(0待审核 1已通过 2已拒绝 3已取消)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_activity_user (activity_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动报名表';

-- ============================================================
-- 12. 活动签到表
-- ============================================================
DROP TABLE IF EXISTS activity_checkin;
CREATE TABLE activity_checkin (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '签到ID',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    status TINYINT DEFAULT 0 COMMENT '签到状态(0未签到 1已签到)',
    checkin_time DATETIME COMMENT '签到时间',
    checkin_start_time DATETIME COMMENT '签到开始时间',
    checkin_end_time DATETIME COMMENT '签到结束时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_checkin_activity_user (activity_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动签到表';

-- ============================================================
-- 13. 公告表
-- ============================================================
DROP TABLE IF EXISTS announcement;
CREATE TABLE announcement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '公告ID',
    title VARCHAR(200) NOT NULL COMMENT '公告标题',
    content TEXT COMMENT '公告内容',
    cover_image VARCHAR(200) COMMENT '封面图片',
    publisher_id BIGINT COMMENT '发布人ID',
    status TINYINT DEFAULT 1 COMMENT '状态(0下架 1上架)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '是否删除(0否 1是)'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- ============================================================
-- 初始化数据
-- ============================================================

-- 密码统一为123456，SHA-256加密后: 8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92

-- 角色数据
INSERT INTO sys_role (id, role_name, role_code, description, create_time) VALUES
(1, '系统管理员', 'ADMIN', '系统最高权限管理员', '2025-09-01 08:30:00'),
(2, '社团管理中心老师', 'TEACHER', '负责审批社团活动，监督社团运营', '2025-09-01 08:30:00'),
(3, '社团负责人', 'CLUB_LEADER', '管理本社团信息，发起活动申请', '2025-09-01 08:30:00'),
(4, '学生', 'STUDENT', '浏览社团活动信息，报名参加活动', '2025-09-01 08:30:00');

-- 用户数据（密码均为123456）
INSERT INTO sys_user (id, username, password, name, student_no, gender, grade, major, phone, email, status, create_time) VALUES
(1, 'admin', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '管理员', NULL, 1, NULL, NULL, '13800000001', 'admin@gkd.edu.cn', 1, '2025-09-01 09:00:00'),
(2, 'teacher1', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '王建国', NULL, 1, NULL, NULL, '13800000002', 'wjg@gkd.edu.cn', 1, '2025-09-02 10:15:00'),
(3, 'teacher2', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '李美华', NULL, 0, NULL, NULL, '13800000003', 'lmh@gkd.edu.cn', 1, '2025-09-03 14:20:00'),
(4, 'clubleader1', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '张三', '2022001001', 1, '2022级', '计算机科学与技术', '13800000004', 'zs@gkd.edu.cn', 1, '2025-09-05 08:45:00'),
(5, 'clubleader2', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '李四', '2022001002', 1, '2022级', '软件工程', '13800000005', 'ls@gkd.edu.cn', 1, '2025-09-06 09:30:00'),
(6, 'clubleader3', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '王五', '2022002001', 0, '2022级', '电子信息工程', '13800000006', 'ww@gkd.edu.cn', 1, '2025-09-07 10:00:00'),
(7, 'student1', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '赵六', '2023001001', 1, '2023级', '计算机科学与技术', '13800000007', 'zl@gkd.edu.cn', 1, '2025-09-10 14:00:00'),
(8, 'student2', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '孙七', '2023001002', 0, '2023级', '软件工程', '13800000008', 'sq@gkd.edu.cn', 1, '2025-09-11 15:30:00'),
(9, 'student3', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '周八', '2023002001', 1, '2023级', '数据科学与大数据技术', '13800000009', 'zb@gkd.edu.cn', 1, '2025-09-12 09:15:00'),
(10, 'student4', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '吴九', '2023002002', 0, '2023级', '人工智能', '13800000010', 'wj@gkd.edu.cn', 1, '2025-09-13 11:45:00'),
(11, 'student5', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '郑十', '2023003001', 1, '2023级', '电子信息工程', '13800000011', 'zs10@gkd.edu.cn', 1, '2025-09-14 08:20:00'),
(12, 'student6', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '陈小明', '2024001001', 1, '2024级', '计算机科学与技术', '13800000012', 'cxm@gkd.edu.cn', 1, '2025-09-15 10:30:00'),
(13, 'student7', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '林小红', '2024001002', 0, '2024级', '软件工程', '13800000013', 'lxh@gkd.edu.cn', 1, '2025-09-16 13:00:00'),
(14, 'student8', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '黄小华', '2024002001', 1, '2024级', '数据科学与大数据技术', '13800000014', 'hxh@gkd.edu.cn', 1, '2025-09-18 09:40:00'),
(15, 'student9', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '刘小丽', '2024002002', 0, '2024级', '人工智能', '13800000015', 'lxl@gkd.edu.cn', 1, '2025-09-20 16:20:00'),
(16, 'student10', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '杨大伟', '2024003001', 1, '2024级', '电子信息工程', '13800000016', 'ydw@gkd.edu.cn', 1, '2025-09-22 11:10:00');

-- 用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1), (2, 2), (3, 2), (4, 3), (5, 3), (6, 3),
(7, 4), (8, 4), (9, 4), (10, 4), (11, 4), (12, 4),
(13, 4), (14, 4), (15, 4), (16, 4);

-- 菜单数据
INSERT INTO sys_menu (id, parent_id, menu_name, path, component, icon, sort_order, menu_type, hidden) VALUES
-- 首页
(1, 0, '系统首页', '/dashboard', 'Dashboard', 'House', 1, 1, 0),
-- 系统管理目录
(2, 0, '系统管理', '/system', NULL, 'Setting', 2, 0, 0),
(3, 2, '用户管理', '/user', 'system/UserManage', 'User', 1, 1, 0),
(4, 2, '角色管理', '/role', 'system/RoleManage', 'UserFilled', 2, 1, 0),
(5, 2, '菜单管理', '/menu', 'system/MenuManage', 'Menu', 3, 1, 0),
(6, 2, '操作日志', '/log', 'system/LogManage', 'Document', 4, 1, 0),
(27, 2, '学生管理', '/student', 'system/StudentManage', 'School', 5, 1, 0),
-- 社团管理目录
(7, 0, '社团管理', '/club', NULL, 'OfficeBuilding', 3, 0, 0),
(8, 7, '社团列表', '/club', 'club/ClubManage', 'List', 1, 1, 0),
(9, 7, '社团成员', '/club-member', 'club/ClubMemberManage', 'Coordinate', 2, 1, 0),
-- 活动管理目录
(10, 0, '活动管理', '/activity', NULL, 'Calendar', 4, 0, 0),
(11, 10, '活动类型', '/activity-type', 'activity/ActivityTypeManage', 'Collection', 1, 1, 0),
(12, 10, '活动申请', '/activity-apply', 'activity/ActivityApply', 'EditPen', 2, 1, 0),
(13, 10, '活动审批', '/activity-approve', 'activity/ActivityApprove', 'Stamp', 3, 1, 0),
(14, 10, '活动列表', '/activity', 'activity/ActivityManage', 'Tickets', 4, 1, 0),
(15, 10, '可报名活动', '/activity-available', 'activity/ActivityAvailable', 'Star', 5, 1, 0),
(16, 10, '我的报名', '/my-activities', 'activity/MyActivities', 'Finished', 6, 1, 0),
(17, 10, '报名管理', '/registration', 'activity/RegistrationManage', 'Checked', 7, 1, 0),
-- 签到管理目录
(18, 0, '签到管理', '/checkin', NULL, 'CircleCheck', 5, 0, 0),
(19, 18, '签到管理', '/checkin', 'checkin/CheckinManage', 'Select', 1, 1, 0),
(20, 18, '我的签到', '/my-checkin', 'checkin/MyCheckin', 'Check', 2, 1, 0),
-- 数据分析
(21, 0, '数据分析', '/analysis', NULL, 'TrendCharts', 6, 0, 0),
(22, 21, '数据分析', '/data-analysis', 'analysis/DataAnalysis', 'DataAnalysis', 1, 1, 0),
-- 公告管理
(23, 0, '公告管理', '/announcement', NULL, 'Bell', 7, 0, 0),
(24, 23, '公告管理', '/announcement', 'announcement/AnnouncementManage', 'Notebook', 1, 1, 0),
(25, 23, '公告列表', '/announcement-list', 'announcement/AnnouncementList', 'Reading', 2, 1, 0),
-- 个人中心
(26, 0, '个人中心', '/profile', 'Profile', 'Avatar', 8, 1, 0);

-- 角色菜单关联 - 管理员拥有所有菜单
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,9),(1,10),(1,11),(1,12),(1,13),(1,14),(1,15),(1,16),(1,17),(1,18),(1,19),(1,20),(1,21),(1,22),(1,23),(1,24),(1,25),(1,26),(1,27);

-- 老师菜单
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2,1),(2,2),(2,6),(2,7),(2,8),(2,10),(2,13),(2,14),(2,18),(2,19),(2,21),(2,22),(2,23),(2,24),(2,25),(2,26),(2,27);

-- 社团负责人菜单
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(3,1),(3,7),(3,8),(3,9),(3,10),(3,12),(3,14),(3,17),(3,18),(3,19),(3,23),(3,25),(3,26);

-- 学生菜单
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(4,1),(4,7),(4,8),(4,10),(4,15),(4,16),(4,18),(4,20),(4,23),(4,25),(4,26);

-- 社团数据
INSERT INTO club (id, club_name, club_type, leader_id, advisor, description, member_count, found_date, status, create_time) VALUES
(1, '计算机协会', '学术类', 4, '张教授', '致力于推广计算机技术知识，组织编程竞赛、技术分享和实践项目，培养学生的编程能力和创新思维。', 35, '2020-03-15', 1, '2025-09-05 10:00:00'),
(2, '篮球社', '文体类', 5, '李教练', '广科大篮球爱好者的家园，定期组织篮球训练、友谊赛和校际联赛，增强体质、促进友谊。', 42, '2019-09-10', 1, '2025-09-06 11:00:00'),
(3, '青年志愿者协会', '公益类', 6, '王老师', '传递爱心，服务社会。组织社区服务、环保活动、支教等公益志愿活动，弘扬志愿服务精神。', 56, '2018-05-20', 1, '2025-09-07 14:00:00'),
(4, '机器人创新社', '科技类', 4, '陈教授', '专注于机器人设计与开发，组织机器人竞赛和创新实践，培养学生动手能力和团队协作精神。', 28, '2021-03-01', 1, '2025-09-08 09:30:00'),
(5, '文学社', '文体类', 5, '刘教授', '热爱文学创作和阅读的学生社团，定期举办读书会、征文比赛、文学沙龙等活动。', 30, '2019-10-15', 1, '2025-09-10 15:00:00'),
(6, '环保社', '公益类', 6, '赵老师', '关注环境保护，组织环保宣传、绿化植树、垃圾分类等活动，提升学生环保意识。', 22, '2022-03-12', 1, '2025-09-12 10:30:00');

-- 社团成员数据
INSERT INTO club_member (club_id, user_id, member_role, join_time, create_time) VALUES
(1, 4, '社长', '2025-09-05 10:00:00', '2025-09-05 10:00:00'),
(1, 7, '副社长', '2025-09-15 14:00:00', '2025-09-15 14:00:00'),
(1, 9, '部长', '2025-09-16 10:30:00', '2025-09-16 10:30:00'),
(1, 12, '普通成员', '2025-09-18 15:00:00', '2025-09-18 15:00:00'),
(1, 14, '普通成员', '2025-09-20 09:00:00', '2025-09-20 09:00:00'),
(2, 5, '社长', '2025-09-06 11:00:00', '2025-09-06 11:00:00'),
(2, 8, '副社长', '2025-09-17 16:00:00', '2025-09-17 16:00:00'),
(2, 11, '普通成员', '2025-09-19 10:00:00', '2025-09-19 10:00:00'),
(2, 13, '普通成员', '2025-09-21 14:30:00', '2025-09-21 14:30:00'),
(2, 16, '普通成员', '2025-09-23 11:00:00', '2025-09-23 11:00:00'),
(3, 6, '社长', '2025-09-07 14:00:00', '2025-09-07 14:00:00'),
(3, 7, '普通成员', '2025-09-20 09:30:00', '2025-09-20 09:30:00'),
(3, 10, '副社长', '2025-09-18 11:00:00', '2025-09-18 11:00:00'),
(3, 15, '普通成员', '2025-09-22 15:00:00', '2025-09-22 15:00:00'),
(4, 4, '社长', '2025-09-08 09:30:00', '2025-09-08 09:30:00'),
(4, 9, '普通成员', '2025-09-19 10:00:00', '2025-09-19 10:00:00'),
(4, 12, '普通成员', '2025-09-21 11:30:00', '2025-09-21 11:30:00'),
(5, 5, '社长', '2025-09-10 15:00:00', '2025-09-10 15:00:00'),
(5, 8, '普通成员', '2025-09-22 10:00:00', '2025-09-22 10:00:00'),
(5, 13, '普通成员', '2025-09-24 14:00:00', '2025-09-24 14:00:00'),
(6, 6, '社长', '2025-09-12 10:30:00', '2025-09-12 10:30:00'),
(6, 10, '普通成员', '2025-09-23 09:00:00', '2025-09-23 09:00:00'),
(6, 15, '普通成员', '2025-09-25 11:00:00', '2025-09-25 11:00:00');

-- 活动类型数据
INSERT INTO activity_type (id, type_name, description, create_time) VALUES
(1, '学术讲座', '学术知识分享和专题讲座', '2025-09-05 10:00:00'),
(2, '竞赛比赛', '各类竞赛、比赛活动', '2025-09-05 10:00:00'),
(3, '文艺演出', '文艺汇演、才艺展示等', '2025-09-06 11:00:00'),
(4, '体育运动', '体育锻炼、运动比赛', '2025-09-06 11:00:00'),
(5, '志愿服务', '公益志愿活动', '2025-09-07 14:00:00'),
(6, '社交联谊', '社团交流、联谊活动', '2025-09-08 09:00:00'),
(7, '培训工作坊', '技能培训、动手实践', '2025-09-09 10:30:00'),
(8, '户外拓展', '户外运动、团队拓展', '2025-09-10 15:00:00');

-- 活动数据
INSERT INTO activity (id, activity_name, theme, type_id, club_id, applicant_id, start_time, end_time, location, max_participants, description, status, approval_comment, approver_id, approval_time, create_time) VALUES
(1, 'Python编程入门讲座', '编程技术普及', 1, 1, 4, '2025-10-15 14:00:00', '2025-10-15 16:30:00', '教学楼A301', 80, '面向全校学生的Python编程入门讲座，从零基础开始，讲解Python语言基础、数据类型、控制结构等核心内容。', 5, '活动方案完善，同意举办', 2, '2025-10-08 10:00:00', '2025-10-05 09:00:00'),
(2, '新生杯篮球赛', '新生篮球对抗赛', 4, 2, 5, '2025-10-20 09:00:00', '2025-10-22 17:00:00', '体育馆', 60, '面向2024级新生的篮球赛事，以院系为单位组队参赛，促进新生之间的交流与团队合作。', 5, '赛事安排合理，批准举办', 2, '2025-10-12 14:30:00', '2025-10-08 11:00:00'),
(3, '社区义教活动', '关爱社区儿童', 5, 3, 6, '2025-10-25 08:30:00', '2025-10-25 12:00:00', '幸福社区活动中心', 30, '前往幸福社区进行义教活动，为社区儿童提供课业辅导和趣味课程。', 5, '公益活动值得支持，批准', 3, '2025-10-18 09:00:00', '2025-10-12 10:00:00'),
(4, '机器人设计大赛', '创新机器人设计', 2, 4, 4, '2025-11-05 09:00:00', '2025-11-06 17:00:00', '实验楼B201', 40, '校级机器人设计大赛，参赛队伍设计并制作功能型机器人，评比创新性、实用性和技术水平。', 4, '比赛方案详细，同意举办', 2, '2025-10-25 11:00:00', '2025-10-18 14:00:00'),
(5, '秋季读书分享会', '阅读经典名著', 6, 5, 5, '2025-11-10 19:00:00', '2025-11-10 21:00:00', '图书馆报告厅', 50, '以"阅读经典"为主题，邀请同学们分享自己喜爱的书籍，交流阅读心得体会。', 2, '同意举办', 3, '2025-11-02 10:00:00', '2025-10-25 16:00:00'),
(6, '校园环保宣传周', '绿色校园行动', 5, 6, 6, '2025-11-15 08:00:00', '2025-11-21 18:00:00', '校园各主要区域', 100, '为期一周的校园环保宣传活动，包括环保知识展览、垃圾分类实践、绿色出行倡议等。', 2, '环保主题好，批准举办', 2, '2025-11-05 14:00:00', '2025-10-28 09:30:00'),
(7, 'Web开发实战工作坊', '全栈开发入门', 7, 1, 4, '2025-11-20 14:00:00', '2025-11-20 17:30:00', '计算机实验室C501', 40, '面向有一定编程基础的同学，实践HTML/CSS/JavaScript前端开发和后端接口开发。', 1, NULL, NULL, NULL, '2025-11-05 10:00:00'),
(8, '冬季长跑挑战赛', '强身健体跑出风采', 4, 2, 5, '2025-12-01 07:00:00', '2025-12-01 10:00:00', '田径场', 120, '校园冬季长跑挑战赛，设5km和10km两个组别，鼓励学生积极参与体育锻炼。', 1, NULL, NULL, NULL, '2025-11-10 15:00:00'),
(9, '敬老院慰问活动', '关爱老人送温暖', 5, 3, 6, '2025-12-10 09:00:00', '2025-12-10 12:00:00', '阳光敬老院', 25, '前往阳光敬老院探望老人，表演文艺节目、陪老人聊天、打扫卫生，传递温暖。', 0, NULL, NULL, NULL, '2025-11-15 11:00:00'),
(10, 'ACM算法竞赛选拔', 'ACM校内选拔赛', 2, 1, 4, '2025-12-15 09:00:00', '2025-12-15 14:00:00', '教学楼A501', 50, '校级ACM算法竞赛选拔赛，选拔优秀选手代表学校参加省赛和国赛。', 3, '请补充详细的评分标准和获奖方案', 2, '2025-12-01 16:00:00', '2025-11-20 09:00:00'),
(11, '元旦文艺晚会', '欢庆元旦迎新年', 3, 5, 5, '2025-12-31 19:00:00', '2025-12-31 22:00:00', '大礼堂', 300, '广科大2026年元旦文艺晚会，汇集全校各社团精彩节目，共同迎接新年。', 2, '节目丰富，批准举办', 3, '2025-12-15 10:00:00', '2025-12-01 14:00:00'),
(12, '智能小车竞速赛', '智能控制挑战', 2, 4, 4, '2026-01-10 14:00:00', '2026-01-10 17:00:00', '实验楼B101', 30, '智能小车竞速赛，参赛队伍需自行搭建智能小车并编程实现自动循线行驶。', 2, '同意', 2, '2025-12-28 15:00:00', '2025-12-18 10:00:00'),
(13, '春季植树活动', '绿化校园添新绿', 5, 6, 6, '2026-03-12 08:30:00', '2026-03-12 12:00:00', '校园东侧绿化带', 50, '在植树节当天组织全校师生参与校园植树活动，美化校园环境。', 5, '批准举办', 3, '2026-03-05 09:00:00', '2026-02-20 10:00:00'),
(14, '人工智能前沿讲座', 'AI技术发展趋势', 1, 1, 4, '2026-03-20 14:00:00', '2026-03-20 16:00:00', '教学楼A302', 100, '邀请业内专家讲解人工智能最新发展趋势，涵盖大模型、计算机视觉、自然语言处理等方向。', 4, '讲座主题好，批准', 2, '2026-03-10 11:00:00', '2026-03-01 09:30:00'),
(15, '春季篮球联赛', '院系篮球对抗赛', 4, 2, 5, '2026-03-25 14:00:00', '2026-04-10 17:00:00', '体育馆', 80, '2026年春季院系篮球联赛，采用循环赛制，各院系组队参赛。', 4, '赛制合理，批准', 2, '2026-03-18 10:00:00', '2026-03-08 14:00:00');

-- 活动报名数据
INSERT INTO activity_registration (activity_id, user_id, status, create_time) VALUES
(1, 7, 1, '2025-10-09 10:00:00'), (1, 8, 1, '2025-10-09 11:30:00'), (1, 9, 1, '2025-10-10 09:00:00'),
(1, 10, 1, '2025-10-10 14:00:00'), (1, 12, 1, '2025-10-11 10:00:00'), (1, 13, 1, '2025-10-11 15:00:00'),
(1, 14, 1, '2025-10-12 09:30:00'),
(2, 7, 1, '2025-10-13 10:00:00'), (2, 9, 1, '2025-10-13 11:00:00'), (2, 11, 1, '2025-10-14 09:00:00'),
(2, 12, 1, '2025-10-14 14:30:00'), (2, 14, 1, '2025-10-15 10:00:00'), (2, 16, 1, '2025-10-15 16:00:00'),
(3, 7, 1, '2025-10-19 09:00:00'), (3, 8, 1, '2025-10-19 14:00:00'), (3, 10, 1, '2025-10-20 10:30:00'),
(3, 15, 1, '2025-10-20 15:00:00'),
(4, 9, 1, '2025-10-26 10:00:00'), (4, 12, 1, '2025-10-27 11:00:00'), (4, 14, 1, '2025-10-28 09:00:00'),
(5, 8, 0, '2025-11-03 10:00:00'), (5, 10, 0, '2025-11-03 14:00:00'), (5, 13, 0, '2025-11-04 09:30:00'),
(6, 7, 0, '2025-11-06 10:00:00'), (6, 10, 0, '2025-11-06 15:00:00'), (6, 15, 0, '2025-11-07 09:00:00'),
(6, 16, 0, '2025-11-07 14:00:00'),
(14, 7, 1, '2026-03-11 10:00:00'), (14, 9, 1, '2026-03-12 09:30:00'), (14, 12, 1, '2026-03-12 14:00:00'),
(14, 14, 1, '2026-03-13 10:00:00'),
(15, 8, 1, '2026-03-19 10:00:00'), (15, 11, 1, '2026-03-19 14:00:00'), (15, 13, 1, '2026-03-20 09:00:00'),
(15, 16, 1, '2026-03-20 14:00:00');

-- 活动签到数据
INSERT INTO activity_checkin (activity_id, user_id, status, checkin_time, create_time) VALUES
(1, 7, 1, '2025-10-15 13:55:00', '2025-10-15 13:55:00'),
(1, 8, 1, '2025-10-15 13:58:00', '2025-10-15 13:58:00'),
(1, 9, 1, '2025-10-15 14:02:00', '2025-10-15 14:02:00'),
(1, 10, 1, '2025-10-15 14:05:00', '2025-10-15 14:05:00'),
(1, 12, 1, '2025-10-15 14:01:00', '2025-10-15 14:01:00'),
(1, 13, 0, NULL, '2025-10-15 14:00:00'),
(1, 14, 1, '2025-10-15 14:10:00', '2025-10-15 14:10:00'),
(2, 7, 1, '2025-10-20 08:50:00', '2025-10-20 08:50:00'),
(2, 9, 1, '2025-10-20 08:55:00', '2025-10-20 08:55:00'),
(2, 11, 1, '2025-10-20 09:00:00', '2025-10-20 09:00:00'),
(2, 12, 1, '2025-10-20 08:58:00', '2025-10-20 08:58:00'),
(2, 14, 0, NULL, '2025-10-20 09:00:00'),
(2, 16, 1, '2025-10-20 09:05:00', '2025-10-20 09:05:00'),
(3, 7, 1, '2025-10-25 08:25:00', '2025-10-25 08:25:00'),
(3, 8, 1, '2025-10-25 08:28:00', '2025-10-25 08:28:00'),
(3, 10, 1, '2025-10-25 08:30:00', '2025-10-25 08:30:00'),
(3, 15, 0, NULL, '2025-10-25 08:30:00'),
(4, 9, 1, '2025-11-05 08:55:00', '2025-11-05 08:55:00'),
(4, 12, 1, '2025-11-05 08:58:00', '2025-11-05 08:58:00'),
(4, 14, 1, '2025-11-05 09:02:00', '2025-11-05 09:02:00'),
(13, 7, 1, '2026-03-12 08:25:00', '2026-03-12 08:25:00'),
(13, 10, 1, '2026-03-12 08:28:00', '2026-03-12 08:28:00'),
(13, 15, 1, '2026-03-12 08:30:00', '2026-03-12 08:30:00'),
(14, 7, 1, '2026-03-20 13:55:00', '2026-03-20 13:55:00'),
(14, 9, 1, '2026-03-20 13:58:00', '2026-03-20 13:58:00'),
(14, 12, 1, '2026-03-20 14:01:00', '2026-03-20 14:01:00'),
(14, 14, 0, NULL, '2026-03-20 14:00:00');

-- 公告数据
INSERT INTO announcement (id, title, content, publisher_id, status, create_time) VALUES
(1, '关于2025-2026学年社团注册的通知', '<p>各社团负责人：</p><p>2025-2026学年社团注册工作即将开始，请各社团负责人于9月30日前完成社团信息更新和成员登记工作。</p><p>具体要求如下：</p><ol><li>更新社团基本信息（负责人、指导老师等）</li><li>提交新学年工作计划</li><li>完成社团成员名单登记</li></ol><p>逾期未完成注册的社团将暂停活动资格。</p>', 1, 1, '2025-09-05 09:00:00'),
(2, '第十届社团文化节即将开幕', '<p>广科大第十届社团文化节将于2025年10月20日至11月20日隆重举行！</p><p>本届社团文化节以"青春绽放·社彩纷呈"为主题，届时将有：</p><ul><li>社团风采展示</li><li>社团嘉年华</li><li>优秀社团评选</li><li>社团联合汇演</li></ul><p>欢迎全校师生积极参与！</p>', 2, 1, '2025-10-10 10:00:00'),
(3, '关于加强社团活动安全管理的通知', '<p>各社团：</p><p>为确保社团活动安全有序进行，现就加强社团活动安全管理事项通知如下：</p><ol><li>所有社团活动须提前申报并获得审批</li><li>户外活动须购买活动保险，制定安全预案</li><li>活动期间须安排安全负责人</li><li>活动结束后及时提交总结报告</li></ol><p>请各社团严格遵守相关规定。</p>', 1, 1, '2025-10-20 14:00:00'),
(4, '2025年社团活动经费申请指南', '<p>各社团负责人：</p><p>2025年度社团活动经费申请通道已开放，请按照以下流程申请：</p><ol><li>填写《社团活动经费申请表》</li><li>提交活动策划方案和预算明细</li><li>经社团管理中心审核通过后拨付</li></ol><p>申请截止日期：2025年11月30日</p>', 3, 1, '2025-11-01 09:30:00'),
(5, '关于开展社团年度考核的通知', '<p>各社团：</p><p>为促进社团健康发展，学校将于12月开展社团年度考核工作。考核内容包括：</p><ul><li>社团组织建设情况</li><li>活动开展质量与数量</li><li>会员满意度</li><li>社会影响力</li></ul><p>考核结果将作为下一年度经费划拨和评优的重要依据。</p>', 2, 1, '2025-11-20 10:00:00'),
(6, '寒假社团活动安排须知', '<p>各社团：</p><p>寒假即将来临，如需在假期开展社团活动，请注意：</p><ol><li>须提前一周向社团管理中心报备</li><li>活动需安排指导老师全程参与</li><li>注意冬季活动安全，做好防寒保暖</li></ol><p>祝大家寒假愉快！</p>', 1, 1, '2025-12-25 15:00:00');

-- 操作日志数据
INSERT INTO sys_log (username, operator_name, operation_type, content, ip_address, create_time) VALUES
('admin', '管理员', '登录', '用户登录系统', '192.168.1.100', '2025-09-01 09:00:00'),
('admin', '管理员', '新增', '新增角色：社团管理中心老师', '192.168.1.100', '2025-09-01 09:05:00'),
('admin', '管理员', '新增', '新增用户：teacher1', '192.168.1.100', '2025-09-02 10:15:00'),
('teacher1', '王建国', '登录', '用户登录系统', '192.168.1.101', '2025-10-08 09:30:00'),
('teacher1', '王建国', '审批', '审批通过活动：Python编程入门讲座', '192.168.1.101', '2025-10-08 10:00:00'),
('clubleader1', '张三', '登录', '用户登录系统', '192.168.1.102', '2025-10-05 08:45:00'),
('clubleader1', '张三', '新增', '发起活动申请：Python编程入门讲座', '192.168.1.102', '2025-10-05 09:00:00'),
('student1', '赵六', '登录', '用户登录系统', '192.168.1.103', '2025-10-09 09:50:00'),
('student1', '赵六', '新增', '报名参加活动：Python编程入门讲座', '192.168.1.103', '2025-10-09 10:00:00'),
('admin', '管理员', '修改', '修改社团信息：计算机协会', '192.168.1.100', '2025-10-15 14:30:00'),
('teacher2', '李美华', '登录', '用户登录系统', '192.168.1.104', '2025-10-18 08:50:00'),
('teacher2', '李美华', '审批', '审批通过活动：社区义教活动', '192.168.1.104', '2025-10-18 09:00:00'),
('clubleader2', '李四', '新增', '发起活动申请：新生杯篮球赛', '192.168.1.105', '2025-10-08 11:00:00'),
('admin', '管理员', '导出', '导出学生信息列表', '192.168.1.100', '2025-11-01 10:00:00'),
('student3', '周八', '登录', '用户登录系统', '192.168.1.106', '2025-11-05 08:50:00');
