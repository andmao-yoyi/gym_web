DROP TABLE IF EXISTS admin;
CREATE TABLE admin (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password VARCHAR(128) NOT NULL,
  nickname VARCHAR(64),
  avatar VARCHAR(255),
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS `user`;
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
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS coach;
CREATE TABLE coach (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password VARCHAR(128) NOT NULL,
  name VARCHAR(64),
  gender VARCHAR(8),
  age INT,
  phone VARCHAR(32),
  avatar VARCHAR(255),
  specialty VARCHAR(255),
  intro VARCHAR(2000),
  level VARCHAR(32),
  price DECIMAL(10,2) DEFAULT 0,
  status INT DEFAULT 1,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS message;
CREATE TABLE message (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  user_name VARCHAR(64),
  content VARCHAR(2000),
  reply VARCHAR(2000),
  reply_time TIMESTAMP,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS rating;
CREATE TABLE rating (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  user_name VARCHAR(64),
  target_type VARCHAR(32),
  target_id BIGINT,
  target_name VARCHAR(128),
  score INT,
  content VARCHAR(2000),
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS equipment;
CREATE TABLE equipment (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(128) NOT NULL,
  category VARCHAR(64),
  cover VARCHAR(255),
  stock INT DEFAULT 0,
  rent_price DECIMAL(10,2) DEFAULT 0,
  description VARCHAR(2000),
  status INT DEFAULT 1,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS equipment_rental;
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
  status VARCHAR(32) DEFAULT '待审核',
  remark VARCHAR(1000),
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS course;
CREATE TABLE course (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(128) NOT NULL,
  cover VARCHAR(255),
  coach_id BIGINT,
  coach_name VARCHAR(64),
  category VARCHAR(64),
  price DECIMAL(10,2) DEFAULT 0,
  quota INT DEFAULT 0,
  enrolled INT DEFAULT 0,
  start_time TIMESTAMP,
  end_time TIMESTAMP,
  location VARCHAR(128),
  description VARCHAR(2000),
  status INT DEFAULT 1,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS course_selection;
CREATE TABLE course_selection (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  user_name VARCHAR(64),
  course_id BIGINT,
  course_name VARCHAR(128),
  coach_id BIGINT,
  coach_name VARCHAR(64),
  price DECIMAL(10,2),
  status VARCHAR(32) DEFAULT '已选课',
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS coach_appointment;
CREATE TABLE coach_appointment (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  user_name VARCHAR(64),
  user_phone VARCHAR(32),
  coach_id BIGINT,
  coach_name VARCHAR(64),
  appointment_time TIMESTAMP,
  duration INT,
  total_price DECIMAL(10,2),
  remark VARCHAR(1000),
  status VARCHAR(32) DEFAULT '待确认',
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS appointment_cancel;
CREATE TABLE appointment_cancel (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  appointment_id BIGINT,
  user_id BIGINT,
  user_name VARCHAR(64),
  coach_id BIGINT,
  coach_name VARCHAR(64),
  reason VARCHAR(1000),
  status VARCHAR(32) DEFAULT '待审核',
  handle_remark VARCHAR(1000),
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS schedule_change;
CREATE TABLE schedule_change (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  course_id BIGINT,
  course_name VARCHAR(128),
  coach_id BIGINT,
  coach_name VARCHAR(64),
  old_time TIMESTAMP,
  new_time TIMESTAMP,
  reason VARCHAR(1000),
  status VARCHAR(32) DEFAULT '待审核',
  handle_remark VARCHAR(1000),
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS product_type;
CREATE TABLE product_type (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(64) NOT NULL,
  sort INT DEFAULT 0,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS product;
CREATE TABLE product (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(128) NOT NULL,
  cover VARCHAR(255),
  type_id BIGINT,
  type_name VARCHAR(64),
  price DECIMAL(10,2),
  stock INT DEFAULT 0,
  sales INT DEFAULT 0,
  description VARCHAR(2000),
  status INT DEFAULT 1,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS `order`;
CREATE TABLE `order` (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(64) UNIQUE,
  user_id BIGINT,
  user_name VARCHAR(64),
  total_price DECIMAL(12,2),
  address VARCHAR(255),
  phone VARCHAR(32),
  receiver VARCHAR(64),
  status VARCHAR(32) DEFAULT '待付款',
  remark VARCHAR(1000),
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS order_item;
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

DROP TABLE IF EXISTS cart;
CREATE TABLE cart (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  product_id BIGINT,
  product_name VARCHAR(128),
  cover VARCHAR(255),
  price DECIMAL(10,2),
  quantity INT,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS news;
CREATE TABLE news (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(255),
  cover VARCHAR(255),
  content CLOB,
  author VARCHAR(64),
  views INT DEFAULT 0,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
