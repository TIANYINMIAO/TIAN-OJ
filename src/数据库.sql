-- =====================================
-- OJ系统数据库设计 - 支持RBAC权限管理
-- =====================================

-- 设置字符集
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 删除已存在的表（如果存在）
DROP TABLE IF EXISTS operation_logs;
DROP TABLE IF EXISTS login_logs;
DROP TABLE IF EXISTS comments;
DROP TABLE IF EXISTS forum_posts;
DROP TABLE IF EXISTS submissions;
DROP TABLE IF EXISTS answers;
DROP TABLE IF EXISTS problems;
DROP TABLE IF EXISTS role_menus;
DROP TABLE IF EXISTS role_permissions;
DROP TABLE IF EXISTS admin_roles;
DROP TABLE IF EXISTS user_roles;
DROP TABLE IF EXISTS menus;
DROP TABLE IF EXISTS permissions;
DROP TABLE IF EXISTS roles;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS admins;

-- -------------------------------------
-- 1. 核心用户表
-- -------------------------------------

-- 管理员表
CREATE TABLE admins (
    admin_id      INT PRIMARY KEY AUTO_INCREMENT COMMENT '管理员主键',
    admin_code    VARCHAR(20) NOT NULL UNIQUE COMMENT '管理员工号',
    username      VARCHAR(50) NOT NULL UNIQUE COMMENT '登录用户名',
    password      VARCHAR(255) NOT NULL COMMENT 'bcrypt 加密密码',
    email         VARCHAR(100) UNIQUE COMMENT '邮箱',
    name          VARCHAR(50) COMMENT '真实姓名',
    avatar        VARCHAR(255) COMMENT '头像 URL',
    phone         VARCHAR(20) COMMENT '手机号',
    department    VARCHAR(100) COMMENT '部门',
    position      VARCHAR(50) COMMENT '职位',
    status        TINYINT(1) DEFAULT 1 COMMENT '状态：1启用，0禁用',
    last_login_time TIMESTAMP NULL COMMENT '最后登录时间',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_admin_code (admin_code),
    INDEX idx_username (username),
    INDEX idx_status (status)
) COMMENT='管理员信息表';

-- 普通用户表
CREATE TABLE users (
    user_id       INT PRIMARY KEY AUTO_INCREMENT COMMENT '用户主键',
    student_id    VARCHAR(20) NOT NULL UNIQUE COMMENT '学号',
    username      VARCHAR(50) NOT NULL UNIQUE COMMENT '登录用户名',
    password      VARCHAR(255) NOT NULL COMMENT 'bcrypt 加密密码',
    email         VARCHAR(100) UNIQUE COMMENT '邮箱',
    name          VARCHAR(50) COMMENT '真实姓名',
    avatar        VARCHAR(255) COMMENT '头像 URL',
    class_name    VARCHAR(50) COMMENT '班级',
    phone         VARCHAR(20) COMMENT '手机号',
    major         VARCHAR(100) COMMENT '专业',
    grade         VARCHAR(10) COMMENT '年级',
    status        TINYINT(1) DEFAULT 1 COMMENT '状态：1启用，0禁用',
    quiz_status   ENUM('not_started','in_progress','completed') DEFAULT 'not_started' COMMENT '答题状态',
    quiz_duration INT DEFAULT 0 COMMENT '答题用时（分钟）',
    total_score   INT DEFAULT 0 COMMENT '总积分',
    last_login_time TIMESTAMP NULL COMMENT '最后登录时间',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_student_id (student_id),
    INDEX idx_username (username),
    INDEX idx_class_name (class_name),
    INDEX idx_status (status)
) COMMENT='普通用户信息表';

-- -------------------------------------
-- 2. RBAC权限系统表
-- -------------------------------------

-- 角色表
CREATE TABLE roles (
    role_id     INT PRIMARY KEY AUTO_INCREMENT COMMENT '角色主键',
    role_code   VARCHAR(50) NOT NULL UNIQUE COMMENT '角色标识码',
    role_name   VARCHAR(100) NOT NULL COMMENT '角色名称',
    description TEXT COMMENT '角色描述',
    status      TINYINT(1) DEFAULT 1 COMMENT '状态：1启用，0禁用',
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_role_code (role_code)
) COMMENT='角色表';

-- 权限表
CREATE TABLE permissions (
    permission_id   INT PRIMARY KEY AUTO_INCREMENT COMMENT '权限主键',
    permission_code VARCHAR(100) NOT NULL UNIQUE COMMENT '权限标识码',
    permission_name VARCHAR(100) NOT NULL COMMENT '权限名称',
    resource        VARCHAR(100) COMMENT '资源标识',
    action          VARCHAR(50) COMMENT '操作类型',
    description     TEXT COMMENT '权限描述',
    status          TINYINT(1) DEFAULT 1 COMMENT '状态：1启用，0禁用',
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_permission_code (permission_code),
    INDEX idx_resource_action (resource, action)
) COMMENT='权限表';

-- 菜单表
CREATE TABLE menus (
    menu_id     INT PRIMARY KEY AUTO_INCREMENT COMMENT '菜单主键',
    parent_id   INT DEFAULT 0 COMMENT '父级菜单ID，0为顶级',
    menu_name   VARCHAR(100) NOT NULL COMMENT '菜单名称',
    menu_code   VARCHAR(100) COMMENT '菜单标识码',
    path        VARCHAR(200) COMMENT '前端路由路径',
    component   VARCHAR(200) COMMENT '组件路径',
    icon        VARCHAR(100) COMMENT '菜单图标',
    sort_order  INT DEFAULT 0 COMMENT '排序号',
    menu_type   TINYINT NOT NULL DEFAULT 1 COMMENT '类型：0目录，1菜单，2按钮',
    visible     TINYINT(1) DEFAULT 1 COMMENT '是否可见：1可见，0隐藏',
    status      TINYINT(1) DEFAULT 1 COMMENT '状态：1启用，0禁用',
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_parent_id (parent_id),
    INDEX idx_menu_code (menu_code)
) COMMENT='菜单表';

-- 管理员角色关联表
CREATE TABLE admin_roles (
    admin_id   INT NOT NULL COMMENT '管理员ID',
    role_id    INT NOT NULL COMMENT '角色ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (admin_id, role_id),
    FOREIGN KEY (admin_id) REFERENCES admins(admin_id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(role_id) ON DELETE CASCADE
) COMMENT='管理员角色关联表';

-- 用户角色关联表
CREATE TABLE user_roles (
    user_id    INT NOT NULL COMMENT '用户ID',
    role_id    INT NOT NULL COMMENT '角色ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(role_id) ON DELETE CASCADE
) COMMENT='用户角色关联表';

-- 角色权限关联表
CREATE TABLE role_permissions (
    role_id       INT NOT NULL COMMENT '角色ID',
    permission_id INT NOT NULL COMMENT '权限ID',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES roles(role_id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES permissions(permission_id) ON DELETE CASCADE
) COMMENT='角色权限关联表';

-- 角色菜单关联表
CREATE TABLE role_menus (
    role_id    INT NOT NULL COMMENT '角色ID',
    menu_id    INT NOT NULL COMMENT '菜单ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (role_id, menu_id),
    FOREIGN KEY (role_id) REFERENCES roles(role_id) ON DELETE CASCADE,
    FOREIGN KEY (menu_id) REFERENCES menus(menu_id) ON DELETE CASCADE
) COMMENT='角色菜单关联表';

-- -------------------------------------
-- 3. 业务功能表
-- -------------------------------------

-- 题目表
CREATE TABLE problems (
    problem_id         INT PRIMARY KEY AUTO_INCREMENT COMMENT '题目主键',
    title              VARCHAR(200) NOT NULL COMMENT '题目标题',
    description        TEXT NOT NULL COMMENT '题目描述',
    input_description  TEXT COMMENT '输入说明',
    output_description TEXT COMMENT '输出说明',
    sample_input       TEXT COMMENT '示例输入',
    sample_output      TEXT COMMENT '示例输出',
    difficulty         ENUM('简单','中等','困难') NOT NULL COMMENT '难度',
    time_limit         INT NOT NULL COMMENT '时间限制（ms）',
    memory_limit       INT NOT NULL COMMENT '内存限制（KB）',
    status             TINYINT(1) DEFAULT 1 COMMENT '状态：1启用，0禁用',
    created_by_admin   INT COMMENT '创建者管理员ID',
    created_at         TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by_admin) REFERENCES admins(admin_id),
    INDEX idx_difficulty (difficulty),
    INDEX idx_status (status),
    INDEX idx_created_by (created_by_admin)
) COMMENT='算法题目表';

-- 标准答案表
CREATE TABLE answers (
    answer_id        INT PRIMARY KEY AUTO_INCREMENT COMMENT '答案主键',
    problem_id       INT UNIQUE NOT NULL COMMENT '题目ID，1:1关系',
    solution_code    TEXT NOT NULL COMMENT '参考代码',
    explanation      TEXT COMMENT '解题思路',
    time_complexity  VARCHAR(50) COMMENT '时间复杂度',
    space_complexity VARCHAR(50) COMMENT '空间复杂度',
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (problem_id) REFERENCES problems(problem_id) ON DELETE CASCADE
) COMMENT='标准答案及复杂度';

-- 用户提交记录表
CREATE TABLE submissions (
    submission_id   INT PRIMARY KEY AUTO_INCREMENT COMMENT '提交主键',
    problem_id      INT NOT NULL COMMENT '题目ID',
    user_id         INT NOT NULL COMMENT '用户ID',
    code            TEXT NOT NULL COMMENT '提交代码',
    language        VARCHAR(20) NOT NULL COMMENT '编程语言',
    status          ENUM('PENDING','ACCEPTED','WRONG_ANSWER','TIME_LIMIT_EXCEEDED','MEMORY_LIMIT_EXCEEDED','RUNTIME_ERROR','COMPILE_ERROR') DEFAULT 'PENDING' COMMENT '判题状态',
    score           INT DEFAULT 0 COMMENT '得分',
    execution_time  INT COMMENT '执行时间（ms）',
    memory_usage    INT COMMENT '内存使用（KB）',
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (problem_id) REFERENCES problems(problem_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    INDEX idx_user_problem (user_id, problem_id),
    INDEX idx_status (status)
) COMMENT='用户提交记录表';

-- 论坛帖子表
CREATE TABLE forum_posts (
    post_id     INT PRIMARY KEY AUTO_INCREMENT COMMENT '帖子主键',
    title       VARCHAR(200) NOT NULL COMMENT '帖子标题',
    content     TEXT NOT NULL COMMENT '帖子内容',
    user_id     INT COMMENT '发布用户ID',
    admin_id    INT COMMENT '发布管理员ID',
    view_count  INT DEFAULT 0 COMMENT '浏览量',
    reply_count INT DEFAULT 0 COMMENT '回复数',
    status      TINYINT(1) DEFAULT 1 COMMENT '状态：1正常，0隐藏',
    is_top      TINYINT(1) DEFAULT 0 COMMENT '是否置顶',
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (admin_id) REFERENCES admins(admin_id),
    INDEX idx_user_id (user_id),
    INDEX idx_admin_id (admin_id),
    INDEX idx_status (status)
) COMMENT='讨论区帖子';

-- 评论表
CREATE TABLE comments (
    comment_id        INT PRIMARY KEY AUTO_INCREMENT COMMENT '评论主键',
    content           TEXT NOT NULL COMMENT '评论内容',
    post_id           INT NOT NULL COMMENT '所属帖子ID',
    user_id           INT COMMENT '评论用户ID',
    admin_id          INT COMMENT '评论管理员ID',
    parent_comment_id INT COMMENT '父评论ID（回复功能）',
    status            TINYINT(1) DEFAULT 1 COMMENT '状态：1正常，0隐藏',
    created_at        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (post_id) REFERENCES forum_posts(post_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (admin_id) REFERENCES admins(admin_id),
    FOREIGN KEY (parent_comment_id) REFERENCES comments(comment_id),
    INDEX idx_post_id (post_id),
    INDEX idx_user_id (user_id),
    INDEX idx_admin_id (admin_id)
) COMMENT='帖子评论表';

-- -------------------------------------
-- 4. 系统日志表
-- -------------------------------------

-- 操作日志表
CREATE TABLE operation_logs (
    log_id        INT PRIMARY KEY AUTO_INCREMENT COMMENT '日志主键',
    user_id       INT COMMENT '操作用户ID',
    admin_id      INT COMMENT '操作管理员ID',
    operation     VARCHAR(100) NOT NULL COMMENT '操作类型',
    method        VARCHAR(10) COMMENT 'HTTP方法',
    url           VARCHAR(500) COMMENT '请求URL',
    ip_address    VARCHAR(50) COMMENT 'IP地址',
    user_agent    TEXT COMMENT '用户代理',
    request_data  TEXT COMMENT '请求参数',
    response_data TEXT COMMENT '响应数据',
    status        TINYINT COMMENT '操作状态：1成功，0失败',
    error_msg     TEXT COMMENT '错误信息',
    execution_time INT COMMENT '执行时间（ms）',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (admin_id) REFERENCES admins(admin_id),
    INDEX idx_user_id (user_id),
    INDEX idx_admin_id (admin_id),
    INDEX idx_operation (operation),
    INDEX idx_created_at (created_at)
) COMMENT='操作日志表';

-- 登录日志表
CREATE TABLE login_logs (
    log_id     INT PRIMARY KEY AUTO_INCREMENT COMMENT '日志主键',
    user_id    INT COMMENT '用户ID',
    admin_id   INT COMMENT '管理员ID',
    username   VARCHAR(50) COMMENT '登录用户名',
    user_type  ENUM('USER', 'ADMIN') COMMENT '用户类型',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    user_agent TEXT COMMENT '用户代理',
    status     TINYINT COMMENT '登录状态：1成功，0失败',
    error_msg  VARCHAR(500) COMMENT '失败原因',
    login_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (admin_id) REFERENCES admins(admin_id),
    INDEX idx_user_id (user_id),
    INDEX idx_admin_id (admin_id),
    INDEX idx_username (username),
    INDEX idx_login_time (login_time)
) COMMENT='登录日志表';

-- -------------------------------------
-- 5. 初始化基础数据
-- -------------------------------------

-- 插入默认角色
INSERT INTO roles (role_code, role_name, description) VALUES
('SUPER_ADMIN', '超级管理员', '系统最高权限管理员，拥有所有权限'),
('ADMIN', '普通管理员', '普通管理员，拥有基础管理权限'),
('TEACHER', '教师', '教师角色，可以创建和管理题目'),
('STUDENT', '学生', '学生角色，可以做题和参与讨论'),
('GUEST', '访客', '访客角色，只能查看公开内容');

-- 插入默认权限
INSERT INTO permissions (permission_code, permission_name, resource, action, description) VALUES
-- 用户管理权限
('USER_READ', '查看用户', 'USER', 'READ', '查看用户信息和列表'),
('USER_CREATE', '创建用户', 'USER', 'CREATE', '创建新用户账户'),
('USER_UPDATE', '更新用户', 'USER', 'UPDATE', '更新用户信息'),
('USER_DELETE', '删除用户', 'USER', 'DELETE', '删除用户账户'),
('USER_RESET_PASSWORD', '重置密码', 'USER', 'UPDATE', '重置用户密码'),
-- 管理员管理权限
('ADMIN_READ', '查看管理员', 'ADMIN', 'READ', '查看管理员信息和列表'),
('ADMIN_CREATE', '创建管理员', 'ADMIN', 'CREATE', '创建新管理员账户'),
('ADMIN_UPDATE', '更新管理员', 'ADMIN', 'UPDATE', '更新管理员信息'),
('ADMIN_DELETE', '删除管理员', 'ADMIN', 'DELETE', '删除管理员账户'),
-- 角色管理权限
('ROLE_READ', '查看角色', 'ROLE', 'READ', '查看角色信息和列表'),
('ROLE_CREATE', '创建角色', 'ROLE', 'CREATE', '创建新角色'),
('ROLE_UPDATE', '更新角色', 'ROLE', 'UPDATE', '更新角色信息'),
('ROLE_DELETE', '删除角色', 'ROLE', 'DELETE', '删除角色'),
-- 权限管理权限
('PERMISSION_READ', '查看权限', 'PERMISSION', 'READ', '查看权限信息和列表'),
('PERMISSION_CREATE', '创建权限', 'PERMISSION', 'CREATE', '创建新权限'),
('PERMISSION_UPDATE', '更新权限', 'PERMISSION', 'UPDATE', '更新权限信息'),
('PERMISSION_DELETE', '删除权限', 'PERMISSION', 'DELETE', '删除权限'),
-- 题目管理权限
('PROBLEM_READ', '查看题目', 'PROBLEM', 'READ', '查看题目信息和列表'),
('PROBLEM_CREATE', '创建题目', 'PROBLEM', 'CREATE', '创建新题目'),
('PROBLEM_UPDATE', '更新题目', 'PROBLEM', 'UPDATE', '更新题目信息'),
('PROBLEM_DELETE', '删除题目', 'PROBLEM', 'DELETE', '删除题目'),
-- 提交记录权限
('SUBMISSION_READ', '查看提交', 'SUBMISSION', 'READ', '查看提交记录'),
('SUBMISSION_CREATE', '提交代码', 'SUBMISSION', 'CREATE', '提交代码解答'),
('SUBMISSION_READ_ALL', '查看所有提交', 'SUBMISSION', 'READ', '查看所有用户的提交记录'),
-- 论坛权限
('FORUM_READ', '查看论坛', 'FORUM', 'READ', '查看论坛帖子和评论'),
('FORUM_CREATE', '发布帖子', 'FORUM', 'CREATE', '发布新帖子'),
('FORUM_UPDATE', '编辑帖子', 'FORUM', 'UPDATE', '编辑自己的帖子'),
('FORUM_DELETE', '删除帖子', 'FORUM', 'DELETE', '删除帖子'),
('FORUM_MANAGE', '管理论坛', 'FORUM', 'MANAGE', '管理所有论坛内容'),
-- 系统管理权限
('SYSTEM_LOG', '系统日志', 'SYSTEM', 'READ', '查看系统操作日志'),
('SYSTEM_CONFIG', '系统配置', 'SYSTEM', 'UPDATE', '修改系统配置'),
('SYSTEM_MONITOR', '系统监控', 'SYSTEM', 'READ', '查看系统运行状态');

-- 插入默认菜单
INSERT INTO menus (menu_name, menu_code, path, component, icon, sort_order, menu_type, parent_id) VALUES
-- 一级菜单
('系统管理', 'system', '/system', 'Layout', 'system', 1, 0, 0),
('用户管理', 'user-management', '/system/user', 'system/user/index', 'user', 1, 1, 1),
('管理员管理', 'admin-management', '/system/admin', 'system/admin/index', 'admin', 2, 1, 1),
('角色管理', 'role-management', '/system/role', 'system/role/index', 'role', 3, 1, 1),
('权限管理', 'permission-management', '/system/permission', 'system/permission/index', 'permission', 4, 1, 1),
('题目管理', 'problem', '/problem', 'Layout', 'problem', 2, 0, 0),
('题目列表', 'problem-list', '/problem/list', 'problem/list/index', 'list', 1, 1, 6),
('创建题目', 'problem-create', '/problem/create', 'problem/create/index', 'create', 2, 1, 6),
('提交管理', 'submission', '/submission', 'Layout', 'submission', 3, 0, 0),
('提交记录', 'submission-list', '/submission/list', 'submission/list/index', 'list', 1, 1, 9),
('论坛管理', 'forum', '/forum', 'Layout', 'forum', 4, 0, 0),
('帖子管理', 'post-management', '/forum/post', 'forum/post/index', 'post', 1, 1, 11),
('评论管理', 'comment-management', '/forum/comment', 'forum/comment/index', 'comment', 2, 1, 11),
('系统监控', 'monitor', '/monitor', 'Layout', 'monitor', 5, 0, 0),
('操作日志', 'operation-log', '/monitor/operation', 'monitor/operation/index', 'log', 1, 1, 14),
('登录日志', 'login-log', '/monitor/login', 'monitor/login/index', 'login', 2, 1, 14);

-- 为超级管理员分配所有权限
INSERT INTO role_permissions (role_id, permission_id)
SELECT 1, permission_id FROM permissions;

-- 为普通管理员分配基础权限
INSERT INTO role_permissions (role_id, permission_id)
SELECT 2, permission_id FROM permissions 
WHERE permission_code IN (
    'USER_READ', 'USER_UPDATE', 'PROBLEM_READ', 'PROBLEM_CREATE', 'PROBLEM_UPDATE', 
    'SUBMISSION_READ', 'SUBMISSION_READ_ALL', 'FORUM_READ', 'FORUM_CREATE', 'FORUM_UPDATE', 'FORUM_MANAGE'
);

-- 为教师分配相关权限
INSERT INTO role_permissions (role_id, permission_id)
SELECT 3, permission_id FROM permissions 
WHERE permission_code IN (
    'PROBLEM_READ', 'PROBLEM_CREATE', 'PROBLEM_UPDATE', 'SUBMISSION_READ', 'SUBMISSION_READ_ALL',
    'FORUM_READ', 'FORUM_CREATE', 'FORUM_UPDATE'
);

-- 为学生分配基础权限
INSERT INTO role_permissions (role_id, permission_id)
SELECT 4, permission_id FROM permissions 
WHERE permission_code IN (
    'PROBLEM_READ', 'SUBMISSION_CREATE', 'SUBMISSION_READ', 'FORUM_READ', 'FORUM_CREATE', 'FORUM_UPDATE'
);

-- 为超级管理员分配所有菜单
INSERT INTO role_menus (role_id, menu_id)
SELECT 1, menu_id FROM menus;

-- 为普通管理员分配部分菜单
INSERT INTO role_menus (role_id, menu_id)
SELECT 2, menu_id FROM menus 
WHERE menu_id IN (1, 2, 6, 7, 8, 9, 10, 11, 12, 13);

-- -------------------------------------
-- 6. 插入测试数据
-- -------------------------------------

-- 插入测试管理员数据（密码都是：admin123）
INSERT INTO admins (admin_code, username, password, name, email, phone, department, position, status) VALUES
('ADMIN001', 'superadmin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', '超级管理员', 'superadmin@oj.com', '13800000001', '技术部', '系统架构师', 1),
('ADMIN002', 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', '普通管理员', 'admin@oj.com', '13800000002', '技术部', '系统管理员', 1),
('TEACHER001', 'teacher1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', '张教授', 'teacher1@oj.com', '13800000003', '计算机学院', '教授', 1),
('TEACHER002', 'teacher2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', '李老师', 'teacher2@oj.com', '13800000004', '计算机学院', '副教授', 1);

-- 插入测试用户数据（密码都是：123456）
INSERT INTO users (student_id, username, password, name, email, phone, class_name, major, grade, status, total_score) VALUES
('2021001', 'student001', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', '王小明', 'student001@oj.com', '13900000001', '计算机2021-1班', '计算机科学与技术', '2021', 1, 850),
('2021002', 'student002', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', '李小红', 'student002@oj.com', '13900000002', '计算机2021-1班', '计算机科学与技术', '2021', 1, 720),
('2021003', 'student003', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', '张小强', 'student003@oj.com', '13900000003', '计算机2021-2班', '计算机科学与技术', '2021', 1, 690),
('2022001', 'student004', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', '刘小美', 'student004@oj.com', '13900000004', '软件2022-1班', '软件工程', '2022', 1, 580),
('2022002', 'student005', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', '陈小华', 'student005@oj.com', '13900000005', '软件2022-1班', '软件工程', '2022', 1, 520),
('2023001', 'student006', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', '赵小龙', 'student006@oj.com', '13900000006', '计算机2023-1班', '计算机科学与技术', '2023', 1, 320),
('2023002', 'student007', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', '孙小丽', 'student007@oj.com', '13900000007', '计算机2023-1班', '计算机科学与技术', '2023', 1, 280),
('2023003', 'student008', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', '周小刚', 'student008@oj.com', '13900000008', '软件2023-1班', '软件工程', '2023', 1, 150);

-- 分配管理员角色
INSERT INTO admin_roles (admin_id, role_id) VALUES
(1, 1), -- 超级管理员
(2, 2), -- 普通管理员
(3, 3), -- 教师
(4, 3); -- 教师

-- 分配用户角色
INSERT INTO user_roles (user_id, role_id) VALUES
(1, 4), (2, 4), (3, 4), (4, 4), (5, 4), (6, 4), (7, 4), (8, 4); -- 所有用户都是学生角色

-- 插入测试题目数据
INSERT INTO problems (title, description, input_description, output_description, sample_input, sample_output, difficulty, time_limit, memory_limit, created_by_admin) VALUES
('两数之和', 
'给定一个整数数组 nums 和一个整数目标值 target，请你在该数组中找出和为目标值 target 的那两个整数，并返回它们的数组下标。\n\n你可以假设每种输入只会对应一个答案。但是，数组中同一个元素在答案里不能重复出现。\n\n你可以按任意顺序返回答案。', 
'第一行包含一个整数 n，表示数组长度。\n第二行包含 n 个整数，表示数组 nums。\n第三行包含一个整数 target。', 
'输出两个整数，表示两个数的下标（从0开始）。', 
'4\n2 7 11 15\n9', 
'0 1', 
'简单', 1000, 65536, 3),

('反转链表', 
'给你单链表的头节点 head ，请你反转链表，并返回反转后的链表。', 
'第一行包含一个整数 n，表示链表长度。\n第二行包含 n 个整数，表示链表的值。', 
'输出反转后的链表值。', 
'5\n1 2 3 4 5', 
'5 4 3 2 1', 
'简单', 1000, 65536, 3),

('最长回文子串', 
'给你一个字符串 s，找到 s 中最长的回文子串。', 
'一行字符串 s。', 
'输出最长的回文子串。', 
'babad', 
'bab', 
'中等', 2000, 65536, 3),

('合并两个有序数组', 
'给你两个按非递减顺序排列的整数数组 nums1 和 nums2，另有两个整数 m 和 n ，分别表示 nums1 和 nums2 中的元素数目。\n\n请你合并 nums2 到 nums1 中，使合并后的数组同样按非递减顺序排列。', 
'第一行包含两个整数 m 和 n。\n第二行包含 m 个整数，表示 nums1。\n第三行包含 n 个整数，表示 nums2。', 
'输出合并后的数组。', 
'3 3\n1 2 3\n2 5 6', 
'1 2 2 3 5 6', 
'简单', 1000, 65536, 4),

('二叉树的最大深度', 
'给定一个二叉树，找出其最大深度。\n\n二叉树的深度为根节点到最远叶子节点的最长路径上的节点数。', 
'第一行包含一个整数 n，表示节点数。\n接下来 n 行，每行包含三个整数：节点值、左子节点索引、右子节点索引（-1表示空）。', 
'输出二叉树的最大深度。', 
'4\n3 1 2\n9 -1 -1\n20 3 4\n15 -1 -1\n7 -1 -1', 
'3', 
'简单', 1000, 65536, 4);

-- 插入标准答案
INSERT INTO answers (problem_id, solution_code, explanation, time_complexity, space_complexity) VALUES
(1, 
'class Solution {\n    public int[] twoSum(int[] nums, int target) {\n        Map<Integer, Integer> map = new HashMap<>();\n        for (int i = 0; i < nums.length; i++) {\n            int complement = target - nums[i];\n            if (map.containsKey(complement)) {\n                return new int[] { map.get(complement), i };\n            }\n            map.put(nums[i], i);\n        }\n        return new int[0];\n    }\n}', 
'使用哈希表存储数组值和索引的映射，遍历数组时查找目标值与当前值的差是否存在于哈希表中。', 
'O(n)', 'O(n)'),

(2, 
'class ListNode {\n    int val;\n    ListNode next;\n    ListNode() {}\n    ListNode(int val) { this.val = val; }\n    ListNode(int val, ListNode next) { this.val = val; this.next = next; }\n}\n\nclass Solution {\n    public ListNode reverseList(ListNode head) {\n        ListNode prev = null;\n        ListNode curr = head;\n        while (curr != null) {\n            ListNode next = curr.next;\n            curr.next = prev;\n            prev = curr;\n            curr = next;\n        }\n        return prev;\n    }\n}', 
'使用三个指针prev、curr、next，迭代地反转每个节点的指向。', 
'O(n)', 'O(1)'),

(3, 
'class Solution {\n    public String longestPalindrome(String s) {\n        if (s == null || s.length() < 1) return "";\n        int start = 0, end = 0;\n        for (int i = 0; i < s.length(); i++) {\n            int len1 = expandAroundCenter(s, i, i);\n            int len2 = expandAroundCenter(s, i, i + 1);\n            int len = Math.max(len1, len2);\n            if (len > end - start) {\n                start = i - (len - 1) / 2;\n                end = i + len / 2;\n            }\n        }\n        return s.substring(start, end + 1);\n    }\n    \n    private int expandAroundCenter(String s, int left, int right) {\n        while (left >= 0 && right < s.length() && s.charAt(left) == s.charAt(right)) {\n            left--;\n            right++;\n        }\n        return right - left - 1;\n    }\n}', 
'中心扩展算法，以每个字符为中心向两边扩展寻找回文串。', 
'O(n²)', 'O(1)');

-- 插入用户提交记录
INSERT INTO submissions (problem_id, user_id, code, language, status, score, execution_time, memory_usage) VALUES
(1, 1, 'public int[] twoSum(int[] nums, int target) { ... }', 'Java', 'ACCEPTED', 100, 15, 1024),
(1, 2, 'def two_sum(nums, target): ...', 'Python', 'ACCEPTED', 100, 25, 2048),
(1, 3, 'vector<int> twoSum(vector<int>& nums, int target) { ... }', 'C++', 'WRONG_ANSWER', 0, 10, 512),
(2, 1, 'ListNode* reverseList(ListNode* head) { ... }', 'C++', 'ACCEPTED', 100, 8, 768),
(2, 4, 'def reverse_list(head): ...', 'Python', 'TIME_LIMIT_EXCEEDED', 0, 2000, 4096),
(3, 1, 'string longestPalindrome(string s) { ... }', 'C++', 'ACCEPTED', 100, 45, 2048),
(3, 5, 'public String longestPalindrome(String s) { ... }', 'Java', 'ACCEPTED', 100, 52, 3072),
(4, 6, 'def merge(nums1, m, nums2, n): ...', 'Python', 'ACCEPTED', 100, 18, 1536),
(5, 7, 'int maxDepth(TreeNode* root) { ... }', 'C++', 'ACCEPTED', 100, 12, 1024);

-- 插入论坛帖子
INSERT INTO forum_posts (title, content, user_id, admin_id, view_count, reply_count) VALUES
('欢迎来到OJ系统！', '欢迎大家使用我们的在线判题系统，有任何问题都可以在这里讨论。', NULL, 1, 156, 8),
('关于两数之和题目的讨论', '这道题有多种解法，大家可以分享一下自己的思路。', 1, NULL, 89, 12),
('算法学习心得分享', '最近在学习动态规划，想和大家分享一些心得体会。', 2, NULL, 67, 5),
('链表题目总结', '整理了一些常见的链表题目和解题技巧，希望对大家有帮助。', 3, NULL, 45, 3),
('系统使用指南', '为新用户整理的系统使用指南，包含提交代码、查看结果等操作说明。', NULL, 2, 234, 15);

-- 插入评论
INSERT INTO comments (content, post_id, user_id, admin_id, parent_comment_id) VALUES
('感谢管理员，系统很好用！', 1, 1, NULL, NULL),
('界面很清爽，体验不错。', 1, 2, NULL, NULL),
('希望能增加更多题目。', 1, 3, NULL, 1),
('我们会持续更新题库的。', 1, NULL, 1, 3),
('哈希表的方法确实很巧妙。', 2, 4, NULL, NULL),
('还可以用双指针的方法。', 2, 5, NULL, NULL),
('动态规划确实是个难点。', 3, 6, NULL, NULL),
('可以多做一些经典题目。', 3, 7, NULL, 7),
('链表题目确实需要多练习。', 4, 8, NULL, NULL),
('谢谢分享，很有用！', 5, 1, NULL, NULL);

-- 插入一些登录日志
INSERT INTO login_logs (admin_id, username, user_type, ip_address, status, login_time) VALUES
(1, 'superadmin', 'ADMIN', '192.168.1.100', 1, '2024-01-15 08:30:00'),
(2, 'admin', 'ADMIN', '192.168.1.101', 1, '2024-01-15 09:15:00');

INSERT INTO login_logs (user_id, username, user_type, ip_address, status, login_time) VALUES
(1, 'student001', 'USER', '192.168.1.201', 1, '2024-01-15 10:20:00'),
(2, 'student002', 'USER', '192.168.1.202', 1, '2024-01-15 10:25:00'),
(3, 'student003', 'USER', '192.168.1.203', 0, '2024-01-15 10:30:00');

-- 插入一些操作日志
INSERT INTO operation_logs (admin_id, operation, method, url, ip_address, status, execution_time) VALUES
(1, '创建题目', 'POST', '/api/problems', '192.168.1.100', 1, 156),
(1, '更新用户信息', 'PUT', '/api/users/1', '192.168.1.100', 1, 89),
(2, '删除帖子', 'DELETE', '/api/forum/posts/10', '192.168.1.101', 1, 45);

INSERT INTO operation_logs (user_id, operation, method, url, ip_address, status, execution_time) VALUES
(1, '提交代码', 'POST', '/api/submissions', '192.168.1.201', 1, 234),
(2, '发布帖子', 'POST', '/api/forum/posts', '192.168.1.202', 1, 178),
(3, '查看题目', 'GET', '/api/problems/1', '192.168.1.203', 1, 23);

SET FOREIGN_KEY_CHECKS = 1;

-- 查询验证数据
SELECT '=== 管理员信息 ===' as info;
SELECT admin_id, admin_code, username, name, department, position FROM admins;

SELECT '=== 用户信息 ===' as info;
SELECT user_id, student_id, username, name, class_name, major, grade, total_score FROM users;

SELECT '=== 角色权限分配 ===' as info;
SELECT r.role_name, COUNT(rp.permission_id) as permission_count 
FROM roles r 
LEFT JOIN role_permissions rp ON r.role_id = rp.role_id 
GROUP BY r.role_id, r.role_name;

SELECT '=== 题目统计 ===' as info;
SELECT difficulty, COUNT(*) as count FROM problems GROUP BY difficulty;

SELECT '=== 提交统计 ===' as info;
SELECT status, COUNT(*) as count FROM submissions GROUP BY status;