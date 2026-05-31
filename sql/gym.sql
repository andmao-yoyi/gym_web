-- 力炫健身馆管理系统 数据库脚本
-- MySQL 8.x

DROP DATABASE IF EXISTS gym_db;
CREATE DATABASE gym_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gym_db;

-- 管理员
CREATE TABLE admin (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password VARCHAR(128) NOT NULL,
  nickname VARCHAR(64),
  avatar VARCHAR(255),
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 用户
CREATE TABLE `user` (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password VARCHAR(128) NOT NULL,
  nickname VARCHAR(64),
  real_name VARCHAR(64),
  gender VARCHAR(8),
  phone VARCHAR(32),
  email VARCHAR(128),
  avatar VARCHAR(255),
  balance DECIMAL(12,2) DEFAULT 0,
  status INT DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 健身教练
CREATE TABLE coach (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password VARCHAR(128) NOT NULL,
  name VARCHAR(64),
  gender VARCHAR(8),
  age INT,
  phone VARCHAR(32),
  avatar VARCHAR(255),
  specialty VARCHAR(255) COMMENT '擅长领域',
  intro TEXT COMMENT '个人简介',
  level VARCHAR(32) COMMENT '级别',
  price DECIMAL(10,2) DEFAULT 0 COMMENT '课时费',
  status INT DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 在线留言
CREATE TABLE message (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  user_name VARCHAR(64),
  content TEXT,
  reply TEXT,
  reply_time DATETIME,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 评分信息
CREATE TABLE rating (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  user_name VARCHAR(64),
  target_type VARCHAR(32) COMMENT 'coach/course/product',
  target_id BIGINT,
  target_name VARCHAR(128),
  score INT,
  content TEXT,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 健身器材
CREATE TABLE equipment (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(128) NOT NULL,
  category VARCHAR(64),
  cover VARCHAR(255),
  stock INT DEFAULT 0,
  rent_price DECIMAL(10,2) DEFAULT 0 COMMENT '租借价格/天',
  description TEXT,
  status INT DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 器材租借
CREATE TABLE equipment_rental (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  user_name VARCHAR(64),
  equipment_id BIGINT,
  equipment_name VARCHAR(128),
  days INT,
  total_price DECIMAL(10,2),
  start_date DATE,
  end_date DATE,
  status VARCHAR(32) DEFAULT '待审核' COMMENT '待审核/已通过/已拒绝/已归还',
  remark TEXT,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 健身课程
CREATE TABLE course (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(128) NOT NULL,
  cover VARCHAR(255),
  coach_id BIGINT,
  coach_name VARCHAR(64),
  category VARCHAR(64),
  price DECIMAL(10,2) DEFAULT 0,
  quota INT DEFAULT 0 COMMENT '容量',
  enrolled INT DEFAULT 0 COMMENT '已报名',
  start_time DATETIME,
  end_time DATETIME,
  location VARCHAR(128),
  description TEXT,
  status INT DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 选课信息
CREATE TABLE course_selection (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  user_name VARCHAR(64),
  course_id BIGINT,
  course_name VARCHAR(128),
  coach_id BIGINT,
  coach_name VARCHAR(64),
  price DECIMAL(10,2),
  status VARCHAR(32) DEFAULT '已选课' COMMENT '已选课/已完成/已退课',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 教练预约
CREATE TABLE coach_appointment (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  user_name VARCHAR(64),
  user_phone VARCHAR(32),
  coach_id BIGINT,
  coach_name VARCHAR(64),
  appointment_time DATETIME,
  duration INT COMMENT '小时',
  total_price DECIMAL(10,2),
  remark TEXT,
  status VARCHAR(32) DEFAULT '待确认' COMMENT '待确认/已确认/已完成/已取消',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 预约取消
CREATE TABLE appointment_cancel (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  appointment_id BIGINT,
  user_id BIGINT,
  user_name VARCHAR(64),
  coach_id BIGINT,
  coach_name VARCHAR(64),
  reason TEXT,
  status VARCHAR(32) DEFAULT '待审核' COMMENT '待审核/已通过/已拒绝',
  handle_remark TEXT,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 调课申请
CREATE TABLE schedule_change (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  course_id BIGINT,
  course_name VARCHAR(128),
  coach_id BIGINT,
  coach_name VARCHAR(64),
  old_time DATETIME,
  new_time DATETIME,
  reason TEXT,
  status VARCHAR(32) DEFAULT '待审核' COMMENT '待审核/已通过/已拒绝',
  handle_remark TEXT,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 商品类型
CREATE TABLE product_type (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(64) NOT NULL,
  sort INT DEFAULT 0,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 健身商品
CREATE TABLE product (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(128) NOT NULL,
  cover VARCHAR(255),
  type_id BIGINT,
  type_name VARCHAR(64),
  price DECIMAL(10,2),
  stock INT DEFAULT 0,
  sales INT DEFAULT 0,
  description TEXT,
  status INT DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 订单
CREATE TABLE `order` (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(64) UNIQUE,
  user_id BIGINT,
  user_name VARCHAR(64),
  total_price DECIMAL(12,2),
  address VARCHAR(255),
  phone VARCHAR(32),
  receiver VARCHAR(64),
  status VARCHAR(32) DEFAULT '待付款' COMMENT '待付款/已付款/已发货/已完成/已取消',
  remark TEXT,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 订单明细
CREATE TABLE order_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT,
  order_no VARCHAR(64),
  product_id BIGINT,
  product_name VARCHAR(128),
  cover VARCHAR(255),
  price DECIMAL(10,2),
  quantity INT,
  subtotal DECIMAL(12,2)
);

-- 购物车
CREATE TABLE cart (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  product_id BIGINT,
  product_name VARCHAR(128),
  cover VARCHAR(255),
  price DECIMAL(10,2),
  quantity INT,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 健身资讯
CREATE TABLE news (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(255),
  cover VARCHAR(255),
  content LONGTEXT,
  author VARCHAR(64),
  views INT DEFAULT 0,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 初始数据
INSERT INTO admin(username, password, nickname) VALUES ('admin', 'e10adc3949ba59abbe56e057f20f883e', '超级管理员');
INSERT INTO coach(username, password, name, gender, age, phone, specialty, level, price, intro) VALUES
 ('coach01','e10adc3949ba59abbe56e057f20f883e','李铁','男',30,'13800000001','力量训练、减脂','金牌',200,'国家一级健身教练，10年经验'),
 ('coach02','e10adc3949ba59abbe56e057f20f883e','王晓','女',28,'13800000002','瑜伽、普拉提','高级',180,'瑜伽联盟认证教练');
INSERT INTO `user`(username,password,nickname,gender,phone) VALUES
 ('user01','e10adc3949ba59abbe56e057f20f883e','小明','男','13900000001'),
 ('user02','e10adc3949ba59abbe56e057f20f883e','小红','女','13900000002');
INSERT INTO product_type(name, sort) VALUES ('蛋白粉',1),('运动装备',2),('维生素',3),('健身服饰',4);
INSERT INTO equipment(name,category,rent_price,stock,description) VALUES
 ('哑铃(20kg)','力量器械',10,20,'包胶哑铃'),
 ('跑步机','有氧器械',50,5,'家用静音跑步机'),
 ('瑜伽垫','辅助器材',3,50,'加厚防滑瑜伽垫');
INSERT INTO course(name,coach_id,coach_name,category,price,quota,enrolled,start_time,end_time,location,description) VALUES
 ('搏击操',1,'李铁','有氧',80,20,5,'2026-05-10 19:00:00','2026-05-10 20:00:00','健身房A','高强度有氧燃脂'),
 ('晨间瑜伽',2,'王晓','瑜伽',60,15,3,'2026-05-11 08:00:00','2026-05-11 09:00:00','瑜伽室','适合初学者');
INSERT INTO product(name,type_id,type_name,price,stock,description) VALUES
 ('乳清蛋白粉 2kg',1,'蛋白粉',299,100,'增肌必备'),
 ('专业举重腰带',2,'运动装备',199,50,'牛皮材质'),
 ('复合维生素',3,'维生素',89,200,'每日一粒');
INSERT INTO news(title,author,content) VALUES
 ('新手健身计划入门','力炫小编','<p>合理安排训练和饮食...</p>'),
 ('减脂七分靠吃三分靠练','力炫小编','<p>饮食管理的重要性...</p>');
