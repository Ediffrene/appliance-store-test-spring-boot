-- MANUFACTURER
INSERT INTO manufacturer (name) VALUES
('Samsung'),
('Dell'),
('HP'),
('Apple'),
('Lenovo'),
('Acer'),
('AMD');

-- CLIENT
INSERT INTO client (name, email, password, card) VALUES
('client','client@gmail.com','$2a$10$5OBOA6jMxqUdHjUlD6OD9eGfKo7IBBrES0m2gjhjft6ulQ.EAarqe','5326432153264321'),
('Mercury','mercury@gmail.com','$2a$10$UgL7yRD1QupSTPaEAHOCZuLxndZiHkbemiiTDDnDYFE7JpnMpTz7m','5326111153261111'),
('Venus','venus@gmail.com','$2a$10$UbLsL6lb7A.b231GFxa1munqajt5vtC4Hru5JkH2eimouVGl00bDW','5326222253262222'),
('Earth','earth@gmail.com','$2a$10$nfmfi5lN2GWzgxhdOr1TG.23Ojy0gyu8uEaZLTXyy2Vx7U5E1AGAK','5326333353263333'),
('Mars','IamGod@gmail.com','$2a$10$lBpR4.Vkl8JWMgFoVVQnMuGQkcwmu5krMVhEgwUNEcvJQTmKbpNWe','5326444453264444'),
('Jupiter','jupiter@gmail.com','$2a$10$XRhHC3r5fO8TGLEKS4p7suwt5LP844XUkMPsLW50LILtlWTmGpgs2','5326555553265555'),
('Saturn','saturn@gmail.com','$2a$10$.fYpW7nQR342nQkON1PULOjy9EpBmX0PlTx41MeWFOfvUeHeyf58K','5326666653266666'),
('Uranus','uranus@gmail.com','$2a$10$RzdjxPHf9/F1zNjy4ZV6punF9N4lut6WNch6KGI8fPwCOBG3X/SI2','5326777753267777'),
('Neptune','neptune@gmail.com','$2a$10$HUQWwMXS0GiaEUTTdf3y4eXiXNvikefrXTMTUDpRBhsJQEkCt.VRy','5326888853268888');

-- EMPLOYEE
INSERT INTO employee (name, email, password, department) VALUES
('admin','admin@gmail.com','$2a$10$UW7yR2dw72c/GuIGy4PQau3PzB1uv7N2HP9iy/xHpjxhkKNnJ6BkW','admin'),
('employee','employee@gmail.com','$2a$10$xxkOHdMx0W/nD6wGkxaueuYbCSk5i.0sQF/3/nc4mIInrW96M8fJW','sales'),
('Phobos','phobos@gmail.com','$2a$10$UgL7yRD1QupSTPaEAHOCZuLxndZiHkbemiiTDDnDYFE7JpnMpTz7m','sales'),
('Moon','moon@gmail.com','$2a$10$UbLsL6lb7A.b231GFxa1munqajt5vtC4Hru5JkH2eimouVGl00bDW','sales'),
('Deimos','deimos@gmail.com','$2a$10$nfmfi5lN2GWzgxhdOr1TG.23Ojy0gyu8uEaZLTXyy2Vx7U5E1AGAK','security'),
('Europa','europa@gmail.com','$2a$10$lBpR4.Vkl8JWMgFoVVQnMuGQkcwmu5krMVhEgwUNEcvJQTmKbpNWe','security');

-- APPLIANCE
INSERT INTO appliance (name, category, model, manufacturer_id, power_type, characteristic, description, power, price) VALUES
('Claw', 'BIG', '-----',1,'ACCUMULATOR','-------','-----',600, 1.01),
('Bane', 'SMALL', '-----',3,'AC110','--------','-----',2200, 2.01),
('Ecu', 'SMALL', '-----',2,'ACCUMULATOR','--------','-----',800, 3.01),
('Kang Dae', 'BIG', '-----',4,'AC220','--------','-----',3600, 4.01),
('Gust', 'BIG', '-----',5,'ACCUMULATOR','--------','-----',650, 5.01),
('Ancile', 'SMALL', '-----',6,'AC220','--------','-----',230, 6.01),
('Halo', 'BIG', '-----',7,'ACCUMULATOR','--------','-----',300, 7.01);