`INSERT INTO USERS (id, name, email, password, phone, gender,role)
VALUES (10,'Marina','marishka@admin.com','$2a$12$gLa0rTM984TjxpsBRE6lqusVfq/LqIZWXYILGQKQuT9Vzn3KJMcty','758249-09','F','ADMIN');
        (20,'Lilia Krasula','lilly@gmail.com','$2a$12$AORp6zABD8oyEARd22qQh.SIGOvnhgpBDyfIs4sLE8SiSimnYdDQi', '346378-989-00','F','USER'),
        (30,'Eleonora Belan','elya@gmail.com','$2a$12$D49r.Z6Qwa3QLggH19x8..fL9LvSM4FT9d6Im97vGSue/Jzl7PMne', '456-980-23','F','USER'),
        (40,'Tanya Vakulenko', 'tanyush@gmail.com', '$2a$12$1CaFw0EBKzyYp3otaYhRIui.PzimZrcrvOthOLiwTzrEu7RE1A3mW', '345-890-90','F','USER'),
         (444,'Olga','olya@gmail.com', '$2a$12$xOjKNx19M8B19c2XP5m9o.OJcRDieElyhfr4Tb7VPHXdLpVkNsKY2','234-890-00','F','USER'),
         (567,'Tamta','tamta@gmail.com', '$2a$12$lhILedf860XEBhsfi7P7C.ixYjoqVL.t0bZfdkXlhfob2kpXigjC.','234-890-00','F','USER'),
          (678,'Olena','olena@gmail.com', '$2a$12$SDo7frS0WoM7RrBl.ol7C.jv2txAv1nOZma2Shgb.n5RdRt6sqsn.','123-5678-00','F','USER')
        ;

INSERT INTO ADMIN (id, whats_app)
VALUES (10,'1290-897-200');

INSERT INTO CLIENT(id, notes)
VALUES (444, 'ua'), (567, 'ge'), (678,'ua');

INSERT INTO MASSAGE(id, name, duration, price)
VALUES (10,'full body classic', 60, 110), (20, 'full body relax', 60, 110), (30, ' full body sports', 60, 140),
        (40, 'face classic', 40, 75), (50, 'feet', 40, 100);

INSERT INTO MASTER(id)
VALUES (20),(30),(40);

INSERT INTO MASTER_MASSAGE(master_id, massage_id)
VALUES (20,20),(20,40),(30,10),(30,20),(30,40),(40,10),(40,40),(30,50),(40,50);

INSERT INTO SALON(id, name, city, street, number, open_time, closed_time)
VALUES (10,'magic touch', 'Batumi', 'Baku', 38, '10:00', '22:00'),
        (20,'magic touch','Batumi','redzheba nidzharadze', 20, '10:00', '22:00');

INSERT INTO SALON_MASTER(salon_id,master_id)
VALUES (10,20),(10,30),(10,40),(20,20),(20,30),(20,40);

INSERT INTO CABINET(id, number, bed_size, salon_id)
VALUES (100,1,'higher',20), (200,2,'lower',20),(30,01,'higher',10),(400,2,'lower',10),(500,3,'higher',10);