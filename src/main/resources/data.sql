-- ========================================
-- Seed data for smart_shop
-- ========================================

-- 角色
INSERT INTO t_role (id, role) VALUES (1, 'ROLE_admin');
INSERT INTO t_role (id, role) VALUES (2, 'ROLE_normal');

-- 用户
INSERT INTO t_user (id, username, account, password, active) VALUES (1, '管理员', 'admin', '{noop}123456', 1);
INSERT INTO t_user (id, username, account, password, active) VALUES (2, 'Bob', 'bob', '{noop}123456', 1);
INSERT INTO t_user (id, username, account, password, active) VALUES (3, '小东', '1446795355', '{noop}xdy181526', 1);

-- 用户-角色关联
INSERT INTO t_user_role (user_id, role_id) VALUES (1, 1);
INSERT INTO t_user_role (user_id, role_id) VALUES (2, 2);
INSERT INTO t_user_role (user_id, role_id) VALUES (3, 1);

-- 分类
INSERT INTO category (id, name, descp) VALUES (1, '数码电子', '各类数码电子产品');
INSERT INTO category (id, name, descp) VALUES (2, '图书教材', '专业技术书籍与教材');
INSERT INTO category (id, name, descp) VALUES (3, '生活居家', '日常生活家居用品');

-- 商品
INSERT INTO product (id, name, photo_url, price, descp, release_date, cat_id) VALUES (1, '高性能轻薄本', '/img/laptop.jpg', 5999.00, '轻薄便携，性能强劲的笔记本电脑', NOW(), 1);
INSERT INTO product (id, name, photo_url, price, descp, release_date, cat_id) VALUES (2, 'Spring Boot实战', '/img/springboot.jpg', 69.00, '深入浅出Spring Boot框架实战指南', NOW(), 2);
INSERT INTO product (id, name, photo_url, price, descp, release_date, cat_id) VALUES (3, 'MyBatis底层原理', '/img/mybatis.jpg', 59.00, '全面剖析MyBatis底层原理与实现', NOW(), 2);
INSERT INTO product (id, name, photo_url, price, descp, release_date, cat_id) VALUES (4, '纯棉亲肤毛巾', '/img/towel.jpg', 29.90, '100%纯棉亲肤柔软舒适毛巾', NOW(), 3);
INSERT INTO product (id, name, photo_url, price, descp, release_date, cat_id) VALUES (5, '无线降噪耳机', '/img/headphone.jpg', 499.00, '高品质主动降噪无线蓝牙耳机', NOW(), 1);
