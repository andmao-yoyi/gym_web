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
 ('新手健身计划入门','力炫小编','<p>合理安排训练和饮食，循序渐进...</p>'),
 ('减脂七分靠吃三分靠练','力炫小编','<p>饮食管理的重要性：控制热量摄入，保证蛋白质...</p>');
